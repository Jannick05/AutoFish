package dk.nydt.mecraftplus.core.config;

import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.dropdown.DropdownWidget.DropdownSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingRequires;
import net.labymod.api.configuration.settings.annotation.SettingSection;
import net.labymod.api.util.Color;
import dk.nydt.mecraftplus.core.config.materials.DiamondColors;
import dk.nydt.mecraftplus.core.config.materials.IronColors;
import dk.nydt.mecraftplus.core.config.materials.LeatherColors;

/** Undermenu: farver rustning efter Protection. Hvid = ingen farveændring. */
public class ArmorColorsSubConfiguration extends Config {

  @SwitchSetting
  @SpriteSlot(x = 6, y = 4, size = 16)
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  @DropdownSetting
  @SettingRequires("enabled")
  @SpriteSlot(x = 1, y = 2, size = 16)
  private final ConfigProperty<ArmorTargetEnum> target = new ConfigProperty<>(ArmorTargetEnum.ALL);

  // Visning: hvor farven vises
  @SettingSection("display")
  @SwitchSetting
  @SettingRequires("enabled")
  @SpriteSlot(x = 0, y = 5, size = 16)
  private final ConfigProperty<Boolean> inventory = new ConfigProperty<>(true);

  @SwitchSetting
  @SettingRequires("enabled")
  @SpriteSlot(x = 2, y = 2, size = 16)
  private final ConfigProperty<Boolean> frames = new ConfigProperty<>(true);

  @SwitchSetting
  @SettingRequires("enabled")
  @SpriteSlot(x = 1, y = 5, size = 16)
  private final ConfigProperty<Boolean> dropped = new ConfigProperty<>(true);

  @SwitchSetting
  @SettingRequires("enabled")
  @SpriteSlot(x = 2, y = 5, size = 16)
  private final ConfigProperty<Boolean> border = new ConfigProperty<>(false);

  // Materialer: farver og til/fra pr. type
  @SettingSection("materials")
  @SettingRequires("enabled")
  @SpriteSlot(x = 5, y = 2, size = 16)
  private final LeatherColors leather = new LeatherColors();

  @SettingRequires("enabled")
  @SpriteSlot(x = 6, y = 5, size = 16)
  private final IronColors iron = new IronColors();

  @SettingRequires("enabled")
  @SpriteSlot(x = 7, y = 5, size = 16)
  private final DiamondColors diamond = new DiamondColors();

  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }

  public ConfigProperty<ArmorTargetEnum> target() {
    return this.target;
  }

  public ConfigProperty<Boolean> inventory() {
    return this.inventory;
  }

  public ConfigProperty<Boolean> frames() {
    return this.frames;
  }

  public ConfigProperty<Boolean> dropped() {
    return this.dropped;
  }

  public ConfigProperty<Boolean> border() {
    return this.border;
  }

  /** Farven for en rustningstype og et Protection-niveau, eller null (ukendt type eller slået fra). */
  public Color colorFor(String itemPath, int level) {
    if (itemPath.startsWith("leather_")) return this.leather.colorFor(level);
    if (itemPath.startsWith("iron_")) return this.iron.colorFor(level);
    if (itemPath.startsWith("diamond_")) return this.diamond.colorFor(level);
    return null;
  }
}
