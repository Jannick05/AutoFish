package dk.nydt.mecraftplus.core.poi;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.lifecycle.GameTickEvent;

/**
 * Aflæser Murstensminens skilt ("Næste reset om ... Kl. 18:11:42"), når det er indlæst, altså når man
 * er i nærheden. Tidspunktet for næste reset gemmes.
 */
public class SignPoller {
  /** Spil-delen: linjerne på skiltet på positionen, eller en tom liste. */
  public interface Reader {
    List<String> read(int x, int y, int z);
  }

  private static final int X = -159;
  private static final int Y = 66;
  private static final int Z = 179;
  private static final Pattern CLOCK = Pattern.compile("Kl\\.?\\s*(\\d{1,2}):(\\d{2})(?::(\\d{2}))?");

  /** Så længe læses der, efter skiltet er dukket op; serveren kan sende den rigtige tekst lidt senere. */
  private static final long SETTLE_MS = 3_000L;

  public static volatile Reader reader;
  /** Hvornår skiltet dukkede op; 0 = man er ikke i nærheden. */
  private long seenSince = 0L;
  @Subscribe
  public void onTick(GameTickEvent event) {
    if (event.phase() != Phase.POST) return;
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    Reader current = reader;
    if (addon == null || current == null || !addon.configuration().enabled().get()) return;
    ZonedDateTime now = ZonedDateTime.now();
    long next = parse(current.read(X, Y, Z), now);
    if (next <= 0L) {
      this.seenSince = 0L;
      return;
    }
    long millis = now.toInstant().toEpochMilli();
    if (this.seenSince == 0L) this.seenSince = millis;
    // Opdater, når man lige er kommet i nærheden (også selvom en tid allerede er gemt),
    // og igen, hvis den gemte tid udløber, mens man står der.
    boolean arriving = millis - this.seenSince <= SETTLE_MS;
    long saved = Pois.last(Poi.MINE_BRICK);
    if ((arriving || saved <= millis) && next != saved) Pois.record(Poi.MINE_BRICK, next);
  }

  /** Næste reset i millisekunder ud fra skiltets linjer, eller 0 hvis det ikke er minens skilt. */
  static long parse(List<String> lines, ZonedDateTime now) {
    String text = String.join("\n", lines);
    if (!text.toLowerCase(Locale.ROOT).contains("mursten")) return 0L;
    Matcher matcher = CLOCK.matcher(text);
    if (!matcher.find()) return 0L;
    int hour = Integer.parseInt(matcher.group(1));
    int minute = Integer.parseInt(matcher.group(2));
    int second = matcher.group(3) == null ? 0 : Integer.parseInt(matcher.group(3));
    if (hour > 23 || minute > 59 || second > 59) return 0L;
    ZonedDateTime next = now.with(LocalTime.of(hour, minute, second));
    // Næste reset ligger forude; et klokkeslæt, der er passeret, er i morgen.
    if (next.isBefore(now.minusMinutes(1))) next = next.plusDays(1);
    return next.toInstant().toEpochMilli();
  }
}
