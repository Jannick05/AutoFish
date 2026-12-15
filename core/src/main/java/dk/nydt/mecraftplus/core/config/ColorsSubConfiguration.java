package dk.nydt.mecraftplus.core.config;

import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.util.Color;

/** Farver rustning (Protection) og sværd (Sharpness), i hver sin undermenu. */
public class ColorsSubConfiguration extends Config {

  @SpriteSlot(x = 4, y = 4, size = 16)
  private final ArmorColorsSubConfiguration armor = new ArmorColorsSubConfiguration();

  @SpriteSlot(x = 1, y = 5, size = 16)
  private final SwordColorsSubConfiguration sword = new SwordColorsSubConfiguration();

  // Genveje, så farvelogikken kan læse indstillingerne direkte.
  public ConfigProperty<Boolean> armorEnabled() {
    return this.armor.enabled();
  }

  public ConfigProperty<ArmorTargetEnum> armorTarget() {
    return this.armor.target();
  }

  public ConfigProperty<Boolean> armorInventory() {
    return this.armor.inventory();
  }

  public ConfigProperty<Boolean> armorFrames() {
    return this.armor.frames();
  }

  public ConfigProperty<Boolean> armorDropped() {
    return this.armor.dropped();
  }

  public ConfigProperty<Boolean> armorBorder() {
    return this.armor.border();
  }

  public ConfigProperty<Boolean> swordEnabled() {
    return this.sword.enabled();
  }

  public ConfigProperty<ArmorTargetEnum> swordTarget() {
    return this.sword.target();
  }

  public ConfigProperty<Boolean> swordInventory() {
    return this.sword.inventory();
  }

  public ConfigProperty<Boolean> swordFrames() {
    return this.sword.frames();
  }

  public ConfigProperty<Boolean> swordDropped() {
    return this.sword.dropped();
  }

  public ConfigProperty<Boolean> swordBorder() {
    return this.sword.border();
  }

  /** Farven for en rustningstype og et Protection-niveau, eller null (ukendt type eller slået fra). */
  public Color armorColorFor(String itemPath, int level) {
    return this.armor.colorFor(itemPath, level);
  }

  /** Farven for en sværdtype og et Sharpness-niveau, eller null (ukendt type eller slået fra). */
  public Color swordColorFor(String itemPath, int level) {
    return this.sword.colorFor(itemPath, level);
  }
}
