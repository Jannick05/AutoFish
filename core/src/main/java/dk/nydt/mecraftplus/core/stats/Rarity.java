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
   * Farven efter, hvor sjældent du selv har fanget den: den andel af alle dine fangster, genstanden udgør.
   * Guld er under 1 %, lilla under 3 %, turkis under 8 %, grøn under 20 %, ellers hvid. Har du ikke fanget nok endnu,
   * bruges en fast rækkefølge.
   */
  public static TextColor of(Kind kind, String name) {
    CatchStats.Totals totals = CatchStats.allTime();
    long total = totals.times(Kind.NORMAL) + totals.times(Kind.SPECIAL);
    if (total < MIN_CATCHES) return fixed(kind, name);
    CatchStats.Entry entry = totals.of(kind).get(name);
    if (entry == null || entry.times <= 0) return NamedTextColor.GOLD;
    double share = entry.times * 100.0 / total;
    if (share < 1.0) return NamedTextColor.GOLD;
    if (share < 3.0) return NamedTextColor.LIGHT_PURPLE;
    if (share < 8.0) return NamedTextColor.AQUA;
    if (share < 20.0) return NamedTextColor.GREEN;
    return NamedTextColor.WHITE;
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
