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
    Notification.builder()
        .icon(icon)
        .title(Component.text("MeCraft+"))
        .text(Component.text(text))
        .duration(durationMs)
        .buildAndPush();
  }
}
