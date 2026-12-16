package dk.nydt.mecraftplus.core.config;

import dk.nydt.mecraftplus.core.vanish.VanishChecker;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.widget.widgets.input.ButtonWidget.ButtonSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.KeybindWidget.KeyBindSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.util.MethodOrder;

/** Kategori: Vanish Checker. Sammenligner TAB-listen med forslagene fra /k (altid /k). */
public class VanishCheckerSubConfiguration extends Config {

  /** Viser de mulige vanished som en liste på skærmen i nogle sekunder. */
  @SwitchSetting
  @SpriteSlot(x = 3, y = 0, size = 16)
  private final ConfigProperty<Boolean> showList = new ConfigProperty<>(true);

  @KeyBindSetting
  @SpriteSlot(x = 5, y = 5, size = 16)
  private final ConfigProperty<Key> key = new ConfigProperty<>(Key.NONE);

  @MethodOrder(after = "key")
  @ButtonSetting(text = "Tjek nu")
  @SpriteSlot(x = 0, y = 6, size = 16)
  public void check() {
    VanishChecker.run();
  }

  public ConfigProperty<Boolean> showList() {
    return this.showList;
  }

  public ConfigProperty<Key> key() {
    return this.key;
  }
}
