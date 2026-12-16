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
   * Almindelige fangster er hvide, ualmindelige guld og sjældne gule. Almindeligt er mindst en fjerdedel af det, du
   * fanger mest af samme slags (fisk for sig, særlige for sig), ualmindeligt mindst 5 %, og resten er sjældent.
   * Har du ikke fanget nok endnu, bruges en fast liste.
   */
  public static TextColor of(Kind kind, String name) {
    CatchStats.Totals totals = CatchStats.allTime();
    long total = totals.times(Kind.NORMAL) + totals.times(Kind.SPECIAL);
    if (total < MIN_CATCHES) return fixed(kind, name);
    CatchStats.Entry entry = totals.of(kind).get(name);
    if (entry == null || entry.times <= 0) return NamedTextColor.YELLOW;
    int most = 0;
    for (CatchStats.Entry other : totals.of(kind).values()) most = Math.max(most, other.times);
    double ratio = entry.times / (double) most;
    if (ratio >= 0.25) return NamedTextColor.WHITE;
    return ratio >= 0.05 ? NamedTextColor.GOLD : NamedTextColor.YELLOW;
  }

  /** Fast liste, til der er nok fangster: de sjældne er gule, de ualmindelige guld, resten hvide. */
  private static TextColor fixed(Kind kind, String name) {
    if (kind != Kind.SPECIAL) return NamedTextColor.WHITE;
    switch (name) {
      case "Player Head":
      case "Music Disc Wait":
      case "Skull Pottery Sherd":
      case "Prize Pottery Sherd":
      case "Flow Pottery Sherd":
      case "Miner Pottery Sherd":
      case "Diamond":
        return NamedTextColor.YELLOW;
      case "Iron Axe":
      case "Iron Pickaxe":
      case "Iron Helmet":
      case "Iron Chestplate":
      case "Iron Leggings":
      case "Iron Boots":
      case "Lapis Lazuli":
      case "Iron Ingot":
      case "Fishing Rod":
      case "Leather Helmet":
      case "Leather Chestplate":
      case "Leather Leggings":
      case "Leather Boots":
        return NamedTextColor.GOLD;
      default:
        return NamedTextColor.WHITE;
    }
  }
}
