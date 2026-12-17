package dk.nydt.mecraftplus.core.config;

import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingSection;

/** Kategori: Widgets. Hver kontakt har selv en tast, så du kan vise/skjule widgeten i spillet. */
public class WidgetsSubConfiguration extends Config {

  @SwitchSetting(hotkey = true)
  @SpriteSlot(x = 6, y = 0, size = 16)
  private final ConfigProperty<Boolean> showStats = new ConfigProperty<>(true);

  @SwitchSetting(hotkey = true)
  @SpriteSlot(x = 4, y = 5, size = 16)
  private final ConfigProperty<Boolean> showDebug = new ConfigProperty<>(true);

  @SwitchSetting(hotkey = true)
  @SpriteSlot(x = 3, y = 0, size = 16)
  private final ConfigProperty<Boolean> showVanish = new ConfigProperty<>(true);

  @SwitchSetting(hotkey = true)
  @SpriteSlot(x = 4, y = 0, size = 16)
  private final ConfigProperty<Boolean> showPois = new ConfigProperty<>(true);

  // --- Effekter ---
  @SettingSection("effects")
  @SwitchSetting
  @SpriteSlot(x = 5, y = 3, size = 16)
  private final ConfigProperty<Boolean> fullBorder = new ConfigProperty<>(true);

  @SwitchSetting
  @SpriteSlot(x = 5, y = 0, size = 16)
  private final ConfigProperty<Boolean> specialSound = new ConfigProperty<>(true);

  public ConfigProperty<Boolean> showVanish() {
    return this.showVanish;
  }

  public ConfigProperty<Boolean> showPois() {
    return this.showPois;
  }

  public ConfigProperty<Boolean> fullBorder() {
    return this.fullBorder;
  }

  public ConfigProperty<Boolean> specialSound() {
    return this.specialSound;
  }

  public ConfigProperty<Boolean> showStats() {
    return this.showStats;
  }

  public ConfigProperty<Boolean> showDebug() {
    return this.showDebug;
  }
}
