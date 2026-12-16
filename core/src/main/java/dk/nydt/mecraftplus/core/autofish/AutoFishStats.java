package dk.nydt.mecraftplus.core.autofish;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tæller fangster, særlige fangster og missede fisk i den aktuelle fiskesession.
 * En session slutter efter den valgte tid uden fiskeri (standard 15 minutter); tallene bliver stående, til næste session begynder.
 */
public final class AutoFishStats {
  private static final AtomicInteger catches = new AtomicInteger();
  private static final AtomicInteger misses = new AtomicInteger();
  private static final AtomicInteger special = new AtomicInteger();
  private static final long DEFAULT_SESSION_TIMEOUT_MS = 15L * 60L * 1000L;

  /** Tid uden fiskeri før sessionen slutter. Vælges i indstillingerne. */
  public static long sessionTimeoutMs() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null) return DEFAULT_SESSION_TIMEOUT_MS;
    return Math.max(1, addon.configuration().autofish().sessionTimeoutMinutes().get()) * 60_000L;
  }
  private static volatile long sessionStartAt = 0L;
  private static volatile long lastFishingAt = 0L;

  private static volatile int rodsLeft = 0;

  /** Sættes hvert tick: fiskestænger i inventory uden Lure 3. */
  public static void setRodsLeft(int rods) {
    rodsLeft = rods;
  }

  public static int rodsLeft() {
    return rodsLeft;
  }

  private AutoFishStats() {}

  /** Kaldes, mens der fiskes. Starter en ny session, hvis den forrige er udløbet. */
  public static synchronized void markFishing() {
    long now = System.currentTimeMillis();
    if (!sessionActive()) {
      reset();
      sessionStartAt = now;
    }
    lastFishingAt = now;
  }

  /** Hvor meget af tiden uden fiskeri der er tilbage før sessionen slutter: 1 = fuld, 0 = slut. */
  public static float timeLeftFraction() {
    if (sessionStartAt == 0L) return 0f;
    float left = 1f - (System.currentTimeMillis() - lastFishingAt) / (float) sessionTimeoutMs();
    return Math.max(0f, Math.min(1f, left));
  }

  public static boolean sessionActive() {
    return sessionStartAt != 0L && System.currentTimeMillis() - lastFishingAt < sessionTimeoutMs();
  }

  /** Sessionens længde. En afsluttet session slutter ved den sidste fiskeaktivitet. */
  public static long sessionMillis() {
    if (sessionStartAt == 0L) return 0L;
    return (sessionActive() ? System.currentTimeMillis() : lastFishingAt) - sessionStartAt;
  }

  public static void addCatch() {
    markFishing();
    catches.incrementAndGet();
  }

  public static void addSpecial() {
    markFishing();
    special.incrementAndGet();
  }

  public static int special() {
    return special.get();
  }

  public static void addMiss() {
    markFishing();
    misses.incrementAndGet();
  }

  public static int catches() {
    return catches.get();
  }

  public static int misses() {
    return misses.get();
  }

  /** Fangster pr. time i den aktuelle session. */
  public static int catchesPerHour() {
    if (sessionStartAt == 0L) return 0;
    double hours = Math.max(1.0D / 60.0D, sessionMillis() / 3_600_000.0D);
    return (int) Math.round(catches.get() / hours);
  }

  private static void reset() {
    catches.set(0);
    misses.set(0);
    special.set(0);
    dk.nydt.mecraftplus.core.stats.CatchStats.resetSession();
  }
}
