package dk.nydt.mecraftplus.core.config;

import dk.nydt.mecraftplus.core.vanish.VanishChecker;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.widget.widgets.input.ButtonWidget.ButtonSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.KeybindWidget.KeyBindSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.util.MethodOrder;

/** Kategori: Vanish Checker. */
public class VanishCheckerSubConfiguration extends Config {

  @KeyBindSetting
  @SpriteSlot(x = 5, y = 5, size = 16)
  private final ConfigProperty<Key> key = new ConfigProperty<>(Key.NONE);

  @MethodOrder(after = "key")
  @ButtonSetting(text = "Tjek nu")
  @SpriteSlot(x = 0, y = 6, size = 16)
  public void check() {
    VanishChecker.run();
  }

  @SliderSetting(min = 0, max = 60, steps = 1)
  @SpriteSlot(x = 0, y = 1, size = 16)
  private final ConfigProperty<Integer> interval = new ConfigProperty<>(0);

  public ConfigProperty<Integer> interval() {
    return this.interval;
  }

  public ConfigProperty<Key> key() {
    return this.key;
  }
}
