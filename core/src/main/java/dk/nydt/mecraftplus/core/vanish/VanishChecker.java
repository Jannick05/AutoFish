package dk.nydt.mecraftplus.core.vanish;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.Notifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import net.labymod.api.Laby;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.gui.icon.Icon;

/**
 * Vanish Checker: spørger serveren om forslagene til en kommando (fx /k), som også kan nævne
 * spillere, der ikke står i TAB-listen, og sammenligner med TAB-listen.
 * Selve pakkerne ligger i spil-delen; her er logikken og rapporten.
 */
public final class VanishChecker {
  /** Spil-delen: sender forslags-forespørgslen og kalder {@link #report} med svaret. */
  public interface Backend {
    void request(String command);
  }

  /** Kommandoen, hvis forslag sammenlignes med TAB-listen. Altid /k. */
  private static final String COMMAND = "/k";
  private static final long COOLDOWN_MS = 2_500L;
  private static final Pattern PLAYER_NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");

  /** Underkommandoer til /k, som serveren foreslår, men som ikke er spillere. */
  private static final Set<String> NOT_PLAYERS = Set.of("accept", "ally", "decline", "ff", "help", "invite",
      "kick", "leave", "relations", "rival", "stats");

  public static volatile Backend backend;
  private static long lastRunAt = 0L;

  /** Så længe ventes højst på et svar, før et nyt automatisk tjek må sendes. */
  private static final long PENDING_MS = 5_000L;
  private static boolean pending = false;
  /** Om svaret skal i chatten (kun tjek, man selv har startet). */
  private static boolean announce = false;
  /** Sidste resultat til widgetten; null = ikke tjekket endnu. */
  private static volatile List<String> lastHidden = null;

  private VanishChecker() {}

  /** Starter et tjek. Kaldes af knappen, tasten og kommandoen. */
  public static void run() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null || !addon.configuration().enabled().get()) return;
    long now = System.currentTimeMillis();
    if (now - lastRunAt < COOLDOWN_MS) return;
    Backend current = backend;
    if (current == null) {
      message("Du skal være på en server, før du kan tjekke.");
      return;
    }
    announce = true;
    send(current, now);
  }

  /** Kaldes hvert tick: tjekker i stilhed, når det valgte interval er gået (0 = slået fra). */
  public static void autoTick() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    Backend current = backend;
    if (addon == null || current == null || !addon.configuration().enabled().get()) return;
    int seconds = addon.configuration().vanish().interval().get();
    if (seconds <= 0 || !Laby.labyAPI().serverController().isConnected()) return;
    long now = System.currentTimeMillis();
    if (now - lastRunAt < seconds * 1000L || (pending && now - lastRunAt < PENDING_MS)) return;
    announce = false;
    send(current, now);
  }

  private static void send(Backend current, long now) {
    lastRunAt = now;
    pending = true;
    current.request(COMMAND + " ");
  }

  /** Glemmer resultatet, når man skifter eller forlader serveren. */
  public static void reset() {
    pending = false;
    lastHidden = null;
  }

  public static List<String> lastHidden() {
    return lastHidden;
  }

  /** Serveren svarede ikke inden for tiden. */
  public static void failed(String command) {
    pending = false;
    if (announce) message("Ingen svar fra serveren.");
  }

  /** Sammenligner TAB-listen med forslagene og skriver resultatet. */
  public static void report(String command, Set<String> tabNames, List<String> suggestions) {
    Set<String> tabLower = new TreeSet<>();
    for (String name : tabNames) tabLower.add(name.toLowerCase(Locale.ROOT));
    Set<String> hidden = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    int names = 0;
    for (String suggestion : suggestions) {
      if (!PLAYER_NAME.matcher(suggestion).matches()) continue;
      if (NOT_PLAYERS.contains(suggestion.toLowerCase(Locale.ROOT))) continue;
      names++;
      if (!tabLower.contains(suggestion.toLowerCase(Locale.ROOT))) hidden.add(suggestion);
    }
    pending = false;
    lastHidden = List.copyOf(hidden);
    if (!announce) return;
    if (hidden.isEmpty()) {
      message("Ingen mulige vanished.");
      if (notifyResult()) Notifier.show(icon(), "Ingen mulige vanished.", 4000L);
    } else {
      Component line = Component.text(hidden.size() + " mulig(e) vanished: ", NamedTextColor.WHITE);
      boolean first = true;
      for (String name : hidden) {
        if (!first) line = line.append(Component.text(", ", NamedTextColor.WHITE));
        line = line.append(Component.text(name, NamedTextColor.YELLOW));
        first = false;
      }
      send(line);
      if (notifyResult()) Notifier.show(icon(), hidden.size() + " mulig(e) vanished", 8000L);
    }
  }

  private static boolean notifyResult() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    return addon != null && addon.configuration().messages().showVanishResult();
  }

  private static Icon icon() {
    return dk.nydt.mecraftplus.core.Icons.vanish();
  }

  /** Hvid tekst efter det orange præfiks. */
  private static void message(String text) {
    send(Component.text(text, NamedTextColor.WHITE));
  }

  private static void send(Component body) {
    Laby.labyAPI().minecraft().chatExecutor().displayClientMessage(
        Component.text("[Vanish Checker] ", NamedTextColor.GOLD).append(body));
  }
}
