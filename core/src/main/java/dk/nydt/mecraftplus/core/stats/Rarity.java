package dk.nydt.mecraftplus.core.stats;

import dk.nydt.mecraftplus.core.stats.CatchStats.Kind;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.component.format.TextColor;

/**
 * Sjældenhed: farven på en fangst i statistikken og i chatten.
 * Hvid er almindelig, guld ualmindelig, gul sjælden og aqua legendarisk. Stakke bliver sjældnere, jo flere stk. der
 * falder på én gang; står der intet tal, er det 1.
 */
public final class Rarity {
  private Rarity() {}

  public static TextColor of(Kind kind, String name, int count) {
    if (kind != Kind.SPECIAL) return NamedTextColor.WHITE;
    switch (name) {
      case "Wooden Sword":
      case "Wooden Pickaxe":
        return NamedTextColor.WHITE;
      case "Iron Axe":
      case "Iron Pickaxe":
      case "Lapis Lazuli":
        return NamedTextColor.GOLD;
      case "Diamond":
      case "String":
      case "Leather Helmet":
      case "Leather Chestplate":
      case "Leather Leggings":
      case "Leather Boots":
        return NamedTextColor.YELLOW;
      case "Iron Helmet":
      case "Iron Chestplate":
      case "Iron Leggings":
      case "Iron Boots":
      case "Fishing Rod":
      case "Music Disc Wait":
      case "Player Head":
      case "Skull Pottery Sherd":
      case "Prize Pottery Sherd":
      case "Flow Pottery Sherd":
      case "Miner Pottery Sherd":
        return NamedTextColor.AQUA;
      case "Bone":
        return count >= 4 ? NamedTextColor.YELLOW : count >= 2 ? NamedTextColor.GOLD : NamedTextColor.WHITE;
      default:
        // Brød, hvede, frø, høballe, jernbarre, kul: efter antal.
        return count >= 10 ? NamedTextColor.YELLOW : count >= 3 ? NamedTextColor.GOLD : NamedTextColor.WHITE;
    }
  }
}
