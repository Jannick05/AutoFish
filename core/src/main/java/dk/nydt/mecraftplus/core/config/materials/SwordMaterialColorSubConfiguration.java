package dk.nydt.mecraftplus.core.config.materials;

import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.color.ColorPickerWidget.ColorPickerSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingRequires;
import net.labymod.api.util.Color;

/** Farver for én sværdtype (Iron eller Diamond) efter Sharpness-niveau. Hvid = ingen farveændring. */
public class SwordMaterialColorSubConfiguration extends Config {

  @SwitchSetting
  @SpriteSlot(x = 0, y = 0, size = 16)
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  @ColorPickerSetting
  @SettingRequires("enabled")
  private final ConfigProperty<Color> level0;

  @ColorPickerSetting
  @SettingRequires("enabled")
  private final ConfigProperty<Color> level1;

  @ColorPickerSetting
  @SettingRequires("enabled")
  private final ConfigProperty<Color> level2;

  @ColorPickerSetting
  @SettingRequires("enabled")
  private final ConfigProperty<Color> level3;

  @ColorPickerSetting
  @SettingRequires("enabled")
  private final ConfigProperty<Color> level4;

  @ColorPickerSetting
  @SettingRequires("enabled")
  private final ConfigProperty<Color> level5;

  public SwordMaterialColorSubConfiguration() {
    this(0x55FF55, 0x55FFFF, 0x5555FF, 0xAA55FF, 0xFF5555);
  }

  protected SwordMaterialColorSubConfiguration(int c1, int c2, int c3, int c4, int c5) {
    this.level0 = new ConfigProperty<>(Color.WHITE);
    this.level1 = new ConfigProperty<>(Color.of(c1));
    this.level2 = new ConfigProperty<>(Color.of(c2));
    this.level3 = new ConfigProperty<>(Color.of(c3));
    this.level4 = new ConfigProperty<>(Color.of(c4));
    this.level5 = new ConfigProperty<>(Color.of(c5));
  }

  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }

  /** Farven for et Sharpness-niveau (0 til 5 eller højere), eller null hvis typen er slået fra. */
  public Color colorFor(int level) {
    if (!this.enabled.get()) return null;
    switch (Math.max(0, Math.min(5, level))) {
      case 0: return this.level0.get();
      case 1: return this.level1.get();
      case 2: return this.level2.get();
      case 3: return this.level3.get();
      case 4: return this.level4.get();
      default: return this.level5.get();
    }
  }
}
