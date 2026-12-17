package dk.nydt.mecraftplus.shared.friends;

import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.player.Player;

/** Farven på en spillers prefix. */
public final class PrefixColor {
  private static final int FALLBACK = 0xFF55FF55;

  private PrefixColor() {}

  /**
   * Den første rigtige farve i navnet. Grå og hvid springes over, da de typisk er klammerne om
   * prefixet. Ellers bruges holdfarven og til sidst grøn.
   */
  public static int of(Player player) {
    PlayerInfo info = Minecraft.getInstance().getConnection() == null ? null
        : Minecraft.getInstance().getConnection().getPlayerInfo(player.getUUID());
    Component tabName = info == null ? null : info.getTabListDisplayName();
    Integer color = find(tabName);
    if (color == null) color = find(player.getDisplayName());
    if (color != null) return 0xFF000000 | color;
    int team = player.getTeamColor() & 0xFFFFFF;
    return team == 0xFFFFFF ? FALLBACK : 0xFF000000 | team;
  }

  private static Integer find(Component name) {
    if (name == null) return null;
    return name.visit((style, text) -> {
      TextColor current = style.getColor();
      for (int i = 0; i < text.length(); i++) {
        char c = text.charAt(i);
        // Nogle servere sender farverne som §-koder inde i teksten.
        if (c == '§' && i + 1 < text.length()) {
          ChatFormatting code = ChatFormatting.getByCode(text.charAt(++i));
          if (code != null && code.isColor()) current = TextColor.fromLegacyFormat(code);
        } else if (!Character.isWhitespace(c) && current != null && !neutral(current.getValue())) {
          return Optional.of(current.getValue());
        }
      }
      return Optional.<Integer>empty();
    }, Style.EMPTY).orElse(null);
  }

  private static boolean neutral(int rgb) {
    return rgb == 0xFFFFFF || rgb == 0xAAAAAA || rgb == 0x555555;
  }
}
