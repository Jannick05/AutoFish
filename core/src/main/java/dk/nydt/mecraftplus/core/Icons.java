package dk.nydt.mecraftplus.core;

import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.resources.ResourceLocation;

/** Ikoner fra textures/settings.png (8 x 8 felter på 16 px). */
public final class Icons {
  private Icons() {}

  public static Icon autoFish() {
    return at(1, 0);
  }

  public static Icon rodBreak() {
    return at(5, 1);
  }

  public static Icon noRod() {
    return at(0, 1);
  }

  public static Icon inventoryFull() {
    return at(6, 1);
  }

  /** Enderøje: Vanish Checker. */
  public static Icon vanish() {
    return at(0, 6);
  }

  private static Icon at(int x, int y) {
    return Icon.sprite(ResourceLocation.create("mecraftplus", "textures/settings.png"),
        x * 16, y * 16, 16, 16, 128, 128);
  }
}
