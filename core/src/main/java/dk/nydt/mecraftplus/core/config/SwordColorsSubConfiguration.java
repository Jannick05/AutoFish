package dk.nydt.mecraftplus.core.config;

import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.dropdown.DropdownWidget.DropdownSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingRequires;
import net.labymod.api.configuration.settings.annotation.SettingSection;
import net.labymod.api.util.Color;
import dk.nydt.mecraftplus.core.config.materials.DiamondSwordColors;
import dk.nydt.mecraftplus.core.config.materials.IronSwordColors;

/** Undermenu: farver sværd efter Sharpness. Hvid = ingen farveændring. */
public class SwordColorsSubConfiguration extends Config {

  @SwitchSetting
  @SpriteSlot(x = 7, y = 4, size = 16)
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  @DropdownSetting
  @SettingRequires("enabled")
  @SpriteSlot(x = 1, y = 2, size = 16)
  private final ConfigProperty<ArmorTargetEnum> target = new ConfigProperty<>(ArmorTargetEnum.ALL);

  // Visning: hvor farven vises
  @SettingSection("display")
  @SwitchSetting
  @SettingRequires("enabled")
  @SpriteSlot(x = 3, y = 5, size = 16)
  private final ConfigProperty<Boolean> inventory = new ConfigProperty<>(true);

  @SwitchSetting
  @SettingRequires("enabled")
  @SpriteSlot(x = 2, y = 2, size = 16)
  private final ConfigProperty<Boolean> frames = new ConfigProperty<>(true);

  @SwitchSetting
  @SettingRequires("enabled")
  @SpriteSlot(x = 4, y = 5, size = 16)
  private final ConfigProperty<Boolean> dropped = new ConfigProperty<>(true);

  @SwitchSetting
  @SettingRequires("enabled")
  @SpriteSlot(x = 5, y = 5, size = 16)
  private final ConfigProperty<Boolean> border = new ConfigProperty<>(false);

  // Materialer: farver og til/fra pr. type
  @SettingSection("materials")
  @SettingRequires("enabled")
  @SpriteSlot(x = 0, y = 2, size = 16)
  private final IronSwordColors ironSword = new IronSwordColors();

  @SettingRequires("enabled")
  @SpriteSlot(x = 7, y = 2, size = 16)
  private final DiamondSwordColors diamondSword = new DiamondSwordColors();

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

  /** Farven for en sværdtype og et Sharpness-niveau, eller null (ukendt type eller slået fra). */
  public Color colorFor(String itemPath, int level) {
    if (itemPath.equals("iron_sword")) return this.ironSword.colorFor(level);
    if (itemPath.equals("diamond_sword")) return this.diamondSword.colorFor(level);
    return null;
  }
}
