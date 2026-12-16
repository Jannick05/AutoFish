package dk.nydt.mecraftplus.core.stats;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import net.labymod.api.Constants;
import net.labymod.api.Laby;
import net.labymod.api.util.logging.Logging;

/**
 * Alt, der er fanget: pr. genstand, i den aktuelle session og i alt (all time).
 * All time gemmes i en fil ved siden af LabyMods øvrige indstillinger.
 */
public final class CatchStats {
  /** Almindelig fangst ("Fangst: Cod") eller særlig fangst ("SÆRLIG FANGST"). */
  public enum Kind {
    NORMAL, SPECIAL
  }

  /** Tallene for én genstand. */
  public static final class Entry {
    /** Antal gange den er fanget. */
    public int times;
    /** Antal stk. i alt (32x Wheat tæller 32). */
    public long items;
    public long xp;

    public Entry copy() {
      Entry copy = new Entry();
      copy.times = this.times;
      copy.items = this.items;
      copy.xp = this.xp;
      return copy;
    }
  }

  /** Alle tal for ét tidsrum. */
  public static final class Totals {
    public Map<String, Entry> normal = new TreeMap<>();
    public Map<String, Entry> special = new TreeMap<>();
    /** Fangster pr. dag ("2026-12-15" -> antal). Bruges kun i all time. */
    public Map<String, Integer> daily = new TreeMap<>();
    /** Flest fangster i én session. */
    public int bestSession;
    /** Flest fangster i timen (målt efter mindst 5 minutter). */
    public double bestPerHour;

    public Map<String, Entry> of(Kind kind) {
      return kind == Kind.NORMAL ? this.normal : this.special;
    }

    public int times(Kind kind) {
      int sum = 0;
      for (Entry entry : of(kind).values()) sum += entry.times;
      return sum;
    }

    public long xp() {
      long sum = 0L;
      for (Kind kind : Kind.values()) {
        for (Entry entry : of(kind).values()) sum += entry.xp;
      }
      return sum;
    }

    private Totals copy() {
      Totals copy = new Totals();
      for (Kind kind : Kind.values()) {
        for (Map.Entry<String, Entry> entry : of(kind).entrySet()) {
          copy.of(kind).put(entry.getKey(), entry.getValue().copy());
        }
      }
      copy.daily = new TreeMap<>(this.daily);
      copy.bestSession = this.bestSession;
      copy.bestPerHour = this.bestPerHour;
      return copy;
    }

    private void add(Kind kind, String name, int items, int xp) {
      Entry entry = of(kind).computeIfAbsent(name, key -> new Entry());
      entry.times++;
      entry.items += items;
      entry.xp += xp;
    }

    private void addXp(Kind kind, String name, int xp) {
      Entry entry = of(kind).get(name);
      if (entry != null) entry.xp += xp;
    }
  }

  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  private static final Logging LOGGER = Logging.create(CatchStats.class);
  private static final String FILE_NAME = "mecraftplus-stats.json";

  private static Totals session = new Totals();
  private static Totals allTime = new Totals();
  private static final AtomicBoolean saveScheduled = new AtomicBoolean();

  private CatchStats() {}

  /** Henter all time fra filen. Kaldes, når addonet starter. */
  public static synchronized void load() {
    Path file = file();
    if (!Files.isRegularFile(file)) return;
    try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
      Totals loaded = GSON.fromJson(reader, Totals.class);
      if (loaded != null) {
        if (loaded.normal == null) loaded.normal = new TreeMap<>();
        if (loaded.special == null) loaded.special = new TreeMap<>();
        if (loaded.daily == null) loaded.daily = new TreeMap<>();
        allTime = loaded;
      }
    } catch (IOException | RuntimeException e) {
      LOGGER.warn("[MeCraft+] Kunne ikke læse statistikken: " + e);
    }
  }

  /** En ny session begynder: sessionens tal nulstilles, all time bliver. */
  public static synchronized void resetSession() {
    session = new Totals();
  }

  /** En fangst. */
  public static synchronized void record(Kind kind, String name, int items, int xp) {
    session.add(kind, name, items, xp);
    allTime.add(kind, name, items, xp);
    allTime.daily.merge(java.time.LocalDate.now().toString(), 1, Integer::sum);
    int sessionCatches = session.times(Kind.NORMAL) + session.times(Kind.SPECIAL);
    if (sessionCatches > allTime.bestSession) allTime.bestSession = sessionCatches;
    long millis = dk.nydt.mecraftplus.core.autofish.AutoFishStats.sessionMillis();
    if (millis >= 300_000L) {
      double perHour = sessionCatches * 3_600_000.0 / millis;
      if (perHour > allTime.bestPerHour) allTime.bestPerHour = perHour;
    }
    scheduleSave();
  }

  /** Giver en genstand XP bagefter (særlige fangster skriver XP i en separat linje). */
  public static synchronized void addXp(Kind kind, String name, int xp) {
    session.addXp(kind, name, xp);
    allTime.addXp(kind, name, xp);
    scheduleSave();
  }

  public static synchronized Totals session() {
    return session.copy();
  }

  public static synchronized Totals allTime() {
    return allTime.copy();
  }

  private static Path file() {
    return Constants.Files.CONFIGS.resolve(FILE_NAME);
  }

  /** Gemmer lidt efter sidste fangst, så filen ikke skrives for hver eneste linje. */
  private static void scheduleSave() {
    if (!saveScheduled.compareAndSet(false, true)) return;
    Laby.labyAPI().taskExecutor().getScheduledPool().schedule(() -> {
      saveScheduled.set(false);
      save();
    }, 1500L, TimeUnit.MILLISECONDS);
  }

  private static void save() {
    Totals snapshot = allTime();
    Path file = file();
    Path temp = file.resolveSibling(FILE_NAME + ".tmp");
    try {
      Files.createDirectories(file.getParent());
      try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
        GSON.toJson(snapshot, writer);
      }
      Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException | RuntimeException e) {
      LOGGER.warn("[MeCraft+] Kunne ikke gemme statistikken: " + e);
    }
  }
}
