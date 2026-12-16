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
    return at(2, 3);
  }

  public static Icon noRod() {
    return at(3, 3);
  }

  public static Icon inventoryFull() {
    return at(5, 3);
  }

  /** Enderøje: Vanish Checker. */
  public static Icon vanish() {
    return at(3, 0);
  }

  /** Ikon fra arket efter position (til widgets). */
  public static Icon glyph(int x, int y) {
    return at(x, y);
  }

  private static Icon at(int x, int y) {
    return Icon.sprite(ResourceLocation.create("mecraftplus", "textures/settings.png"),
        x * 16, y * 16, 16, 16, 128, 128);
  }
}
