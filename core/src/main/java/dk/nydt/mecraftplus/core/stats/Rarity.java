package dk.nydt.mecraftplus.core.stats;

import dk.nydt.mecraftplus.core.stats.CatchStats.Kind;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.component.format.TextColor;

/** Sjældenhed: farven på en fangst i statistikken og i chatten. */
public final class Rarity {
  private Rarity() {}

  /** Mindst så mange fangster skal der være, før farven bygger på dine egne tal. */
  private static final int MIN_CATCHES = 30;

  /**
   * Farven efter, hvor sjældent du selv har fanget den, målt mod det, du fanger mest af samme slags (fisk for sig,
   * særlige for sig). Hvid er almindeligt (mindst en fjerdedel af det mest fangede), grøn mindst 10 %, turkis mindst 4 %,
   * lilla mindst 1,5 %, og guld er endnu sjældnere. Har du ikke fanget nok endnu, bruges en fast rækkefølge.
   */
  public static TextColor of(Kind kind, String name) {
    CatchStats.Totals totals = CatchStats.allTime();
    long total = totals.times(Kind.NORMAL) + totals.times(Kind.SPECIAL);
    if (total < MIN_CATCHES) return fixed(kind, name);
    CatchStats.Entry entry = totals.of(kind).get(name);
    if (entry == null || entry.times <= 0) return NamedTextColor.GOLD;
    int most = 0;
    for (CatchStats.Entry other : totals.of(kind).values()) most = Math.max(most, other.times);
    double ratio = entry.times / (double) most;
    if (ratio >= 0.25) return NamedTextColor.WHITE;
    if (ratio >= 0.10) return NamedTextColor.GREEN;
    if (ratio >= 0.04) return NamedTextColor.AQUA;
    if (ratio >= 0.015) return NamedTextColor.LIGHT_PURPLE;
    return NamedTextColor.GOLD;
  }

  /** Fast rækkefølge, til der er nok fangster. Fisk er hvide. */
  private static TextColor fixed(Kind kind, String name) {
    if (kind != Kind.SPECIAL) return NamedTextColor.WHITE;
    switch (name) {
      case "Player Head":
      case "Music Disc Wait":
        return NamedTextColor.GOLD;
      case "Skull Pottery Sherd":
      case "Prize Pottery Sherd":
      case "Flow Pottery Sherd":
      case "Miner Pottery Sherd":
        return NamedTextColor.LIGHT_PURPLE;
      case "Diamond":
      case "Iron Axe":
      case "Iron Pickaxe":
      case "Iron Helmet":
      case "Iron Chestplate":
      case "Iron Leggings":
      case "Iron Boots":
        return NamedTextColor.AQUA;
      case "Lapis Lazuli":
      case "Iron Ingot":
      case "Fishing Rod":
      case "Leather Helmet":
      case "Leather Chestplate":
      case "Leather Leggings":
      case "Leather Boots":
        return NamedTextColor.GREEN;
      default:
        return NamedTextColor.WHITE;
    }
  }

}
