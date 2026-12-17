package dk.nydt.mecraftplus.core.poi;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.labymod.api.Constants;
import net.labymod.api.util.logging.Logging;

/** Hvornår hvert sted sidst blev røvet (eller minen resat). Gemmes, så det huskes efter genstart. */
public final class Pois {
  private static final Gson GSON = new Gson();
  private static final Logging LOGGER = Logging.create(Pois.class);
  private static final String FILE_NAME = "mecraftplus-pois.json";
  private static final Pattern TIME = Pattern.compile("^\\s*(\\d{1,2})[:.](\\d{2})\\s*$");
  private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

  private static final class Data {
    Map<String, Long> last = new HashMap<>();
    /** Hvornår hver værdi blev set; bruges, når venners oplysninger flettes ind. */
    Map<String, Long> seen = new HashMap<>();
  }

  private static Data data = new Data();

  private Pois() {}

  public static synchronized void load() {
    Path file = file();
    if (!Files.isRegularFile(file)) return;
    try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
      Data loaded = GSON.fromJson(reader, Data.class);
      if (loaded != null && loaded.last != null) {
        if (loaded.seen == null) loaded.seen = new HashMap<>();
        data = loaded;
      }
    } catch (IOException | RuntimeException e) {
      LOGGER.warn("[MeCraft+] Kunne ikke læse POIs: " + e);
    }
  }

  /** Stedet er lige blevet røvet, eller minen resat på det givne tidspunkt. */
  public static synchronized void record(Poi poi, long millis) {
    store(poi, millis, System.currentTimeMillis());
  }

  /** En vens oplysning: bruges kun, hvis den er set senere end vores egen. */
  static synchronized void merge(Poi poi, long millis, long seen) {
    if (seen > seen(poi)) store(poi, millis, seen);
  }

  static synchronized long seen(Poi poi) {
    return data.seen.getOrDefault(poi.name(), 0L);
  }

  private static void store(Poi poi, long millis, long seen) {
    data.last.put(poi.name(), millis);
    data.seen.put(poi.name(), seen);
    try (Writer writer = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
      GSON.toJson(data, writer);
    } catch (IOException | RuntimeException e) {
      LOGGER.warn("[MeCraft+] Kunne ikke gemme POIs: " + e);
    }
  }

  /** Sidste tidspunkt i millisekunder, eller 0 hvis ukendt. */
  public static synchronized long last(Poi poi) {
    return data.last.getOrDefault(poi.name(), 0L);
  }

  /**
   * "tt:mm" til et tidspunkt: seneste gang klokken var det (i dag eller i går). Tomt = nu.
   * Returnerer -1, hvis teksten ikke er et klokkeslæt.
   */
  public static long parseTime(String text) {
    if (text == null || text.isBlank()) return System.currentTimeMillis();
    Matcher matcher = TIME.matcher(text);
    if (!matcher.matches()) return -1L;
    int hour = Integer.parseInt(matcher.group(1));
    int minute = Integer.parseInt(matcher.group(2));
    if (hour > 23 || minute > 59) return -1L;
    ZonedDateTime now = ZonedDateTime.now();
    ZonedDateTime time = now.with(LocalTime.of(hour, minute));
    if (time.isAfter(now)) time = time.minusDays(1);
    return time.toInstant().toEpochMilli();
  }

  public static String clock(long millis) {
    return CLOCK.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()));
  }

  /** Murstensminen resetter ikke mellem kl. 00 og 10. */
  private static final int NIGHT_ENDS = 10;

  /**
   * Murstensminens næste reset: tiden fra skiltet, men aldrig midt om natten, hvor det bliver kl. 10.
   * Returnerer 0, hvis den næste tid ikke kendes.
   */
  public static long brickReset(long signTime, ZonedDateTime now) {
    ZonedDateTime opening = now.with(LocalTime.of(NIGHT_ENDS, 0));
    if (now.getHour() < NIGHT_ENDS) return opening.toInstant().toEpochMilli();
    if (signTime <= now.toInstant().toEpochMilli()) return 0L;
    ZonedDateTime next = Instant.ofEpochMilli(signTime).atZone(now.getZone());
    if (next.getHour() < NIGHT_ENDS) next = next.with(LocalTime.of(NIGHT_ENDS, 0));
    return next.toInstant().toEpochMilli();
  }

  /** Næste reset efter nu, når der resættes med fast interval. */
  public static long nextReset(long last, int intervalMinutes, long now) {
    long step = intervalMinutes * 60_000L;
    return last + (Math.max(0L, now - last) / step + 1) * step;
  }

  /** "1:02:03" eller "4:05". */
  public static String duration(long millis) {
    long seconds = Math.max(0L, millis) / 1000L;
    return seconds >= 3600L
        ? String.format("%d:%02d:%02d", seconds / 3600L, seconds / 60L % 60L, seconds % 60L)
        : String.format("%d:%02d", seconds / 60L, seconds % 60L);
  }

  private static Path file() {
    return Constants.Files.CONFIGS.resolve(FILE_NAME);
  }
}
