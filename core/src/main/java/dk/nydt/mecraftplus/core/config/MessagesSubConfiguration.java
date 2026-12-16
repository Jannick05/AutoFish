package dk.nydt.mecraftplus.core.config;

import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingRequires;
import net.labymod.api.configuration.settings.annotation.SettingSection;

/** Kategori: Beskeder. Alle notifikationer, som kan slås til og fra enkeltvis. */
public class MessagesSubConfiguration extends Config {

  @SwitchSetting
  @SpriteSlot(x = 0, y = 0, size = 16)
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  // --- AutoFish ---
  @SettingSection("autofish")
  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 1, y = 0, size = 16)
  private final ConfigProperty<Boolean> autoFishToggled = new ConfigProperty<>(true);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 3, y = 3, size = 16)
  private final ConfigProperty<Boolean> noNormalRod = new ConfigProperty<>(true);

  // --- Stænger og inventory ---
  @SettingSection("items")
  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 2, y = 3, size = 16)
  private final ConfigProperty<Boolean> rodBreak = new ConfigProperty<>(true);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 5, y = 3, size = 16)
  private final ConfigProperty<Boolean> inventoryFull = new ConfigProperty<>(true);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 6, y = 2, size = 16)
  private final ConfigProperty<Boolean> lureBlocked = new ConfigProperty<>(true);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 4, y = 3, size = 16)
  private final ConfigProperty<Boolean> rodDropConfirm = new ConfigProperty<>(true);

  /** Hvor mange ledige pladser der er tilbage, når der advares. 0 = slået fra. */
  @SettingRequires("enabled")
  @SliderSetting(min = 0, max = 10)
  @SpriteSlot(x = 6, y = 3, size = 16)
  private final ConfigProperty<Integer> almostFullSlots = new ConfigProperty<>(3);

  // --- Opdateringer og effekter ---
  @SettingSection("extras")
  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 7, y = 0, size = 16)
  private final ConfigProperty<Boolean> updateReady = new ConfigProperty<>(true);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 6, y = 5, size = 16)
  private final ConfigProperty<Boolean> specialCatch = new ConfigProperty<>(true);

  public boolean showUpdateReady() {
    return this.enabled.get() && this.updateReady.get();
  }

  public boolean showSpecialCatch() {
    return this.enabled.get() && this.specialCatch.get();
  }

  // --- Vanish Checker ---
  @SettingSection("vanish")
  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 3, y = 0, size = 16)
  private final ConfigProperty<Boolean> vanishResult = new ConfigProperty<>(true);

  public boolean showLureBlocked() {
    return this.enabled.get() && this.lureBlocked.get();
  }

  public boolean showRodDropConfirm() {
    return this.enabled.get() && this.rodDropConfirm.get();
  }

  public boolean showVanishResult() {
    return this.enabled.get() && this.vanishResult.get();
  }

  // --- Chat ---
  @SettingSection("chat")
  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 2, y = 0, size = 16)
  private final ConfigProperty<Boolean> colorCatches = new ConfigProperty<>(true);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 7, y = 5, size = 16)
  private final ConfigProperty<Boolean> hideCatches = new ConfigProperty<>(false);

  public boolean colorCatches() {
    return this.enabled.get() && this.colorCatches.get();
  }

  public boolean hideCatches() {
    return this.enabled.get() && this.hideCatches.get();
  }

  public int almostFullSlots() {
    return this.enabled.get() ? this.almostFullSlots.get() : 0;
  }

  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }

  public boolean showAutoFishToggled() {
    return this.enabled.get() && this.autoFishToggled.get();
  }

  public boolean showInventoryFull() {
    return this.enabled.get() && this.inventoryFull.get();
  }

  public boolean showRodBreak() {
    return this.enabled.get() && this.rodBreak.get();
  }

  public boolean showNoNormalRod() {
    return this.enabled.get() && this.noNormalRod.get();
  }

}
