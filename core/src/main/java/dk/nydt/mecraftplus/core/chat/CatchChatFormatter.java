package dk.nydt.mecraftplus.core.chat;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.stats.CatchStats.Kind;
import dk.nydt.mecraftplus.core.stats.Rarity;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.labymod.api.Laby;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.chat.ChatReceiveEvent;

/** Farver (eller skjuler) MeCrafts fangstbeskeder i chatten. Tællingen af fangster påvirkes ikke. */
public class CatchChatFormatter {
  private static final Pattern NORMAL = Pattern.compile("^Fangst:\\s*(.+?)\\s*(?:\\(\\+(\\d+)\\s*XP\\))?$");
  private static final Pattern SPECIAL_ITEM = Pattern.compile("^Du fangede:\\s*(?:(\\d+)x\\s+)?(.+)$");
  private static final Pattern SPECIAL_XP = Pattern.compile("^XP:\\s*\\+?(\\d+)$", Pattern.CASE_INSENSITIVE);
  private static final long SPECIAL_WINDOW_MS = 4_000L;

  private long specialSeenAt = 0L;

  @Subscribe
  public void onChat(ChatReceiveEvent event) {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null || !addon.configuration().enabled().get()) return;
    var messages = addon.configuration().messages();
    boolean color = messages.colorCatches();
    boolean hide = messages.hideCatches();
    if (!color && !hide) return;

    String text = Laby.labyAPI().renderPipeline().componentRenderer().plainSerializer().serialize(event.message()).trim();
    long now = System.currentTimeMillis();
    boolean inSpecial = specialSeenAt != 0L && now - specialSeenAt < SPECIAL_WINDOW_MS;

    Component formatted = null;
    boolean handled = false;
    Matcher normal = NORMAL.matcher(text);
    if (normal.matches()) {
      handled = true;
      formatted = Component.text("\u2714 ", NamedTextColor.GREEN).append(Component.text("Fangst: ", NamedTextColor.GRAY))
          .append(Component.text(normal.group(1), NamedTextColor.AQUA));
      if (normal.group(2) != null) {
        formatted = formatted.append(Component.text(" +" + normal.group(2) + " XP", NamedTextColor.GREEN));
      }
    } else if (text.equalsIgnoreCase("SÆRLIG FANGST") || text.equalsIgnoreCase("SAERLIG FANGST")) {
      handled = true;
      specialSeenAt = now;
      formatted = Component.text("\u2605 SÆRLIG FANGST \u2605", NamedTextColor.GOLD);
    } else if (inSpecial && text.isEmpty()) {
      handled = true;
    } else {
      Matcher item = SPECIAL_ITEM.matcher(text);
      if (inSpecial && item.matches()) {
        handled = true;
        String name = item.group(2).trim();
        String count = item.group(1) == null ? "" : item.group(1) + "x ";
        formatted = Component.text("Du fangede: ", NamedTextColor.GRAY)
            .append(Component.text(count + name, Rarity.of(Kind.SPECIAL, name, item.group(1) == null ? 1 : Integer.parseInt(item.group(1)))));
      } else {
        Matcher xp = SPECIAL_XP.matcher(text);
        if (inSpecial && xp.matches()) {
          handled = true;
          formatted = Component.text("+" + xp.group(1) + " XP", NamedTextColor.GREEN);
          specialSeenAt = 0L;
        }
      }
    }
    if (!handled) return;
    if (hide) {
      event.setCancelled(true);
    } else if (formatted != null) {
      event.setMessage(formatted);
    }
  }
}
