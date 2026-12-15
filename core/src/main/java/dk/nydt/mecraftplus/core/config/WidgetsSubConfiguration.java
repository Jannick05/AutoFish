package dk.nydt.mecraftplus.core.config;

import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/** Kategori: Widgets. Hver kontakt har selv en tast, så du kan vise/skjule widgeten i spillet. */
public class WidgetsSubConfiguration extends Config {

  @SwitchSetting(hotkey = true)
  @SpriteSlot(x = 1, y = 0, size = 16)
  private final ConfigProperty<Boolean> showStats = new ConfigProperty<>(true);

  @SwitchSetting(hotkey = true)
  @SpriteSlot(x = 1, y = 3, size = 16)
  private final ConfigProperty<Boolean> showDebug = new ConfigProperty<>(true);

  public ConfigProperty<Boolean> showStats() {
    return this.showStats;
  }

  public ConfigProperty<Boolean> showDebug() {
    return this.showDebug;
  }
}
