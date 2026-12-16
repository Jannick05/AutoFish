package dk.nydt.mecraftplus.core.stats;

import dk.nydt.mecraftplus.core.stats.CatchStats.Kind;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.component.format.TextColor;

/** Sjældenhed: farven på en fangst i statistikken og i chatten. */
public final class Rarity {
  private Rarity() {}

  /** Fisk er hvide; særlige fangster farves efter, hvor sjældne de er. */
  public static TextColor of(Kind kind, String name) {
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
