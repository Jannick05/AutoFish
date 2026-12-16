package dk.nydt.mecraftplus.core;

import net.labymod.api.client.component.Component;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.notification.Notification;

/** Viser addonets beskeder som LabyMod-notifikationer, så intet skrives i chatten. */
public final class Notifier {
  private Notifier() {}

  public static void show(Icon icon, String text) {
    show(icon, text, 5000L);
  }

  public static void show(Icon icon, String text, long durationMs) {
    // Slås alle beskeder fra under Beskeder, vises ingen notifikationer.
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon != null && !addon.configuration().messages().enabled().get()) return;
    Notification.builder()
        .icon(icon)
        .title(Component.text("MeCraft+"))
        .text(Component.text(text))
        .duration(durationMs)
        .buildAndPush();
  }
}
