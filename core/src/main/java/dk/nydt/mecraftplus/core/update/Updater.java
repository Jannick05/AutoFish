package dk.nydt.mecraftplus.core.update;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.Notifier;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import net.labymod.api.Constants;
import net.labymod.api.Laby;
import net.labymod.api.util.logging.Logging;

/**
 * Henter den nyeste version fra GitHub Releases, mens spillet kører, og lægger den på plads,
 * når spillet lukker (jar'en er låst, så længe spillet kører). Ny version er aktiv ved næste start.
 */
public final class Updater {
  private static final Logging LOGGER = Logging.create(Updater.class);
  private static final String REPO = "Jannick05/AutoFish";
  private static final String LATEST = "https://api.github.com/repos/" + REPO + "/releases/latest";
  private static final String DOWNLOAD_PREFIX = "https://github.com/" + REPO + "/releases/download/";
  private static final String JAR_ASSET = "mecraftplus-release.jar";
  private static final String HASH_ASSET = "mecraftplus-release.jar.sha256";
  private static final long MAX_JAR_BYTES = 40L * 1024L * 1024L;

  private static boolean hookInstalled = false;

  private Updater() {}

  /** Kaldes, når addonet starter. */
  public static void start() {
    installShutdownHook();
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null || !addon.configuration().autoUpdate().get()) return;
    Laby.labyAPI().taskExecutor().getScheduledPool().execute(() -> check(true));
  }

  private static Path dir() {
    return Constants.Files.LABYMOD_DIRECTORY.resolve("mecraftplus-update").toAbsolutePath().normalize();
  }

  private static Path pendingJar() {
    return dir().resolve("pending.jar");
  }

  private static Path pendingStamp() {
    return dir().resolve("pending.stamp");
  }

  /** Tidsstemplet fra den installerede jar (0, hvis det mangler, fx i et udviklingsmiljø). */
  static long localStamp() {
    try (InputStream in = Updater.class.getResourceAsStream("/mecraftplus-build.txt")) {
      if (in == null) return 0L;
      return Long.parseLong(new String(in.readAllBytes(), StandardCharsets.UTF_8).trim());
    } catch (IOException | NumberFormatException e) {
      return 0L;
    }
  }

  private static long readPendingStamp() {
    try {
      if (!Files.isRegularFile(pendingJar()) || !Files.isRegularFile(pendingStamp())) return 0L;
      return Long.parseLong(Files.readString(pendingStamp()).trim());
    } catch (IOException | NumberFormatException e) {
      return 0L;
    }
  }

  /** Den jar, der kører nu (hvad den end hedder, og hvor den end ligger). Ellers addons-mappens standardfil, hvis den findes. */
  private static Path installedJar() {
    try {
      java.net.URL location = Updater.class.getProtectionDomain().getCodeSource().getLocation();
      String text = location.toString();
      if (text.startsWith("jar:")) text = text.substring(4);
      int bang = text.indexOf("!/");
      if (bang >= 0) text = text.substring(0, bang);
      Path path = Path.of(URI.create(text));
      if (Files.isRegularFile(path) && path.getFileName().toString().toLowerCase().endsWith(".jar")) return path;
    } catch (Exception ignored) {
      // falder tilbage nedenfor
    }
    Path fallback = Constants.Files.ADDONS.resolve(JAR_ASSET);
    return Files.isRegularFile(fallback) ? fallback : null;
  }

  /** Tjekker GitHub og henter en nyere version. Ved afslutning vises ingen besked (spillet lukker). */
  private static void check(boolean announceResult) {
    long local = localStamp();
    long pending = readPendingStamp();
    // En allerede hentet version beholdes, men der ledes stadig efter en endnu nyere.
    boolean waiting = pending > local;
    if (!waiting) deletePending();
    long newest = Math.max(local, pending);
    try {

      HttpClient client = HttpClient.newBuilder()
          .followRedirects(HttpClient.Redirect.NORMAL)
          .connectTimeout(Duration.ofSeconds(8))
          .build();
      JsonObject release = JsonParser.parseString(getText(client, LATEST)).getAsJsonObject();
      String tag = release.get("tag_name").getAsString();
      long remote = tag.startsWith("build-") ? Long.parseLong(tag.substring("build-".length())) : 0L;
      if (remote <= newest) {
        if (waiting && announceResult) announce();
        return;
      }

      String jarUrl = null;
      String hashUrl = null;
      JsonArray assets = release.getAsJsonArray("assets");
      for (JsonElement element : assets) {
        JsonObject asset = element.getAsJsonObject();
        String name = asset.get("name").getAsString();
        String url = asset.get("browser_download_url").getAsString();
        if (name.equals(JAR_ASSET)) jarUrl = url;
        if (name.equals(HASH_ASSET)) hashUrl = url;
      }
      if (jarUrl == null || hashUrl == null) return;
      // Kun filer fra dette repos egne releases.
      if (!jarUrl.startsWith(DOWNLOAD_PREFIX) || !hashUrl.startsWith(DOWNLOAD_PREFIX)) return;

      String expected = getText(client, hashUrl).trim().split("\\s+")[0].toLowerCase();
      Files.createDirectories(dir());
      Path part = dir().resolve("download.part");
      HttpRequest request = HttpRequest.newBuilder(URI.create(jarUrl)).timeout(Duration.ofSeconds(60)).build();
      HttpResponse<Path> response = client.send(request, HttpResponse.BodyHandlers.ofFile(part));
      if (response.statusCode() != 200) {
        Files.deleteIfExists(part);
        return;
      }
      if (Files.size(part) > MAX_JAR_BYTES || !sha256(part).equals(expected) || !looksLikeZip(part)) {
        Files.deleteIfExists(part);
        LOGGER.warn("[MeCraft+] Den hentede opdatering blev afvist (forkert kontrolsum).");
        return;
      }
      Files.move(part, pendingJar(), StandardCopyOption.REPLACE_EXISTING);
      Files.writeString(pendingStamp(), Long.toString(remote));
      if (announceResult) announce();
    } catch (IOException | RuntimeException | InterruptedException e) {
      LOGGER.warn("[MeCraft+] Kunne ikke tjekke efter opdatering: " + e);
      if (waiting && announceResult) announce();
    }
  }

  private static String getText(HttpClient client, String url) throws IOException, InterruptedException {
    HttpRequest request = HttpRequest.newBuilder(URI.create(url))
        .timeout(Duration.ofSeconds(15))
        .header("Accept", "application/vnd.github+json")
        .header("User-Agent", "MeCraftPlus-Updater")
        .build();
    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() != 200) throw new IOException("HTTP " + response.statusCode());
    return response.body();
  }

  private static String sha256(Path file) throws IOException {
    try (InputStream in = Files.newInputStream(file)) {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] buffer = new byte[8192];
      int read;
      while ((read = in.read(buffer)) > 0) digest.update(buffer, 0, read);
      return HexFormat.of().formatHex(digest.digest());
    } catch (java.security.NoSuchAlgorithmException e) {
      throw new IOException(e);
    }
  }

  private static boolean looksLikeZip(Path file) throws IOException {
    try (InputStream in = Files.newInputStream(file)) {
      return in.read() == 'P' && in.read() == 'K';
    }
  }

  private static void deletePending() {
    try {
      Files.deleteIfExists(pendingJar());
      Files.deleteIfExists(pendingStamp());
    } catch (IOException ignored) {
      // intet
    }
  }

  private static void announce() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon != null && !addon.configuration().messages().showUpdateReady()) return;
    Laby.labyAPI().minecraft().executeNextTick(() -> Notifier.show(Icons.autoFish(),
        "En ny version af MeCraft+ er hentet. Den bliver aktiv, når du har genstartet spillet.", 8000L));
  }

  private static synchronized void installShutdownHook() {
    if (hookInstalled) return;
    hookInstalled = true;
    Runtime.getRuntime().addShutdownHook(new Thread(Updater::onExit, "MeCraftPlus-Updater"));
  }

  /** Når spillet lukker: tjekker for en nyere version og henter den (højst et halvt minut), og lægger så en hentet version på plads. */
  private static void onExit() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon != null && addon.configuration().autoUpdate().get()) {
      Thread check = new Thread(() -> check(false), "MeCraftPlus-ExitCheck");
      check.setDaemon(true);
      check.start();
      try {
        check.join(30_000L);
      } catch (InterruptedException ignored) {
        Thread.currentThread().interrupt();
      }
    }
    applyPending();
  }

  /** Starter et lille script, der lægger den hentede jar på plads, når filen er fri. */
  private static void applyPending() {
    try {
      long pending = readPendingStamp();
      if (pending <= localStamp()) return;
      Path target = installedJar();
      if (target == null) return;
      target = target.toAbsolutePath().normalize();
      Path source = pendingJar();
      boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
      Path script = dir().resolve(windows ? "apply.bat" : "apply.sh");
      String body;
      if (windows) {
        body = "@echo off\r\nset n=0\r\n:retry\r\nmove /Y \"" + source + "\" \"" + target + "\" >nul 2>&1\r\n"
            + "if not errorlevel 1 goto done\r\nset /a n+=1\r\nif %n% GEQ 40 goto done\r\n"
            + "ping -n 3 127.0.0.1 >nul\r\ngoto retry\r\n:done\r\ndel \"" + pendingStamp() + "\" >nul 2>&1\r\n";
      } else {
        body = "#!/bin/sh\nn=0\nwhile [ $n -lt 40 ]; do\n  mv -f '" + source + "' '" + target + "' 2>/dev/null && break\n"
            + "  n=$((n+1)); sleep 3\ndone\nrm -f '" + pendingStamp() + "'\n";
      }
      Files.writeString(script, body);
      ProcessBuilder builder;
      if (windows) {
        // Et lille VBScript starter scriptet uden synligt vindue.
        Path vbs = dir().resolve("launch.vbs");
        Files.writeString(vbs, "CreateObject(\"WScript.Shell\").Run \"\"\"" + script + "\"\"\", 0, False\r\n");
        builder = new ProcessBuilder("wscript.exe", "//B", "//Nologo", vbs.toString());
      } else {
        builder = new ProcessBuilder("sh", script.toString());
      }
      builder.directory(dir().toFile());
      builder.start();
    } catch (IOException | RuntimeException ignored) {
      // Lykkes det ikke, ligger den hentede fil klar og prøves igen ved næste lukning.
    }
  }
}
