package dk.nydt.mecraftplus.core.autofish;

/**
 * De senest målte tider for hvert trin i AutoFish, til debug-widgetten.
 * Alle tider er i millisekunder; -1 betyder, at trinnet ikke er målt endnu.
 */
public final class AutoFishTimings {
  private static long castAt = 0L;
  private static long biteAt = 0L;
  private static long reelAt = 0L;
  private static long recastFromAt = 0L;

  private static volatile long biteWait = -1L;
  private static volatile long reaction = -1L;
  private static volatile long toNormal = -1L;
  private static volatile long toLure = -1L;
  private static volatile long recast = -1L;
  private static volatile long cycle = -1L;

  private AutoFishTimings() {}

  /** Krogen er kastet. */
  public static void onCast() {
    long now = System.currentTimeMillis();
    if (castAt != 0L) cycle = now - castAt;
    castAt = now;
  }

  /** Et bid, som AutoFish reagerer på. */
  public static void onBite() {
    biteAt = System.currentTimeMillis();
    if (castAt != 0L) biteWait = biteAt - castAt;
  }

  /** Der hales ind. */
  public static void onReel() {
    reelAt = System.currentTimeMillis();
    recastFromAt = reelAt;
    if (biteAt != 0L) reaction = reelAt - biteAt;
    biteAt = 0L;
  }

  /** Skiftet til den normale stang. */
  public static void onSwitchToNormal() {
    if (castAt != 0L) toNormal = System.currentTimeMillis() - castAt;
  }

  /** Skiftet tilbage til Lure-stangen. */
  public static void onSwitchToLure() {
    long now = System.currentTimeMillis();
    if (reelAt != 0L) toLure = now - reelAt;
    recastFromAt = now;
  }

  /** AutoFish kaster igen. Målt fra skiftet til Lure-stangen, ellers fra indhalingen. */
  public static void onRecast() {
    if (recastFromAt != 0L) recast = System.currentTimeMillis() - recastFromAt;
    recastFromAt = 0L;
  }

  public static long biteWait() {
    return biteWait;
  }

  public static long reaction() {
    return reaction;
  }

  public static long toNormal() {
    return toNormal;
  }

  public static long toLure() {
    return toLure;
  }

  public static long recast() {
    return recast;
  }

  public static long cycle() {
    return cycle;
  }
}
