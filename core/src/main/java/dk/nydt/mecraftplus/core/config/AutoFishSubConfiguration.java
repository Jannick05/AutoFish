package dk.nydt.mecraftplus.core.config;

import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingRequires;
import net.labymod.api.configuration.settings.annotation.SettingSection;

/** Indstillinger for AutoFish-delen af MeCraft+. Tiderne ligger i en undermenu. */
public class AutoFishSubConfiguration extends Config {

  /** Kontakten har selv en tast ("hotkey"), så tænd/sluk og tast er ét og samme. */
  @SwitchSetting(hotkey = true)
  @SpriteSlot(x = 0, y = 3, size = 16)
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  // --- Tider (undermenu) ---
  @SettingRequires("enabled")
  @SpriteSlot(x = 1, y = 3, size = 16)
  private final TimingsSubConfiguration timings = new TimingsSubConfiguration();

  // --- Stænger ---
  @SettingSection("rods")
  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 0, y = 4, size = 16)
  private final ConfigProperty<Boolean> useSplitRods = new ConfigProperty<>(true);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 0, y = 1, size = 16)
  private final ConfigProperty<Boolean> stopWithoutNormalRod = new ConfigProperty<>(true);

  @SpriteSlot(x = 1, y = 4, size = 16)
  @SwitchSetting
  private final ConfigProperty<Boolean> lockLureReel = new ConfigProperty<>(true);

  // --- Realisme ---
  @SettingSection("realism")
  @SettingRequires("enabled")
  @SliderSetting(min = 0, max = 50)
  @SpriteSlot(x = 2, y = 4, size = 16)
  private final ConfigProperty<Integer> missChancePercent = new ConfigProperty<>(4);

  // --- Auto-drop (undermenu): smid valgte fangster automatisk ---
  @SettingSection("drop")
  @SettingRequires("enabled")
  @SpriteSlot(x = 6, y = 1, size = 16)
  private final DropSubConfiguration drop = new DropSubConfiguration();

  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }


  public ConfigProperty<Boolean> lockLureReel() {
    return this.lockLureReel;
  }

  public ConfigProperty<Boolean> useSplitRods() {
    return this.useSplitRods;
  }

  public ConfigProperty<Boolean> stopWithoutNormalRod() {
    return this.stopWithoutNormalRod;
  }

  public DropSubConfiguration drop() {
    return this.drop;
  }

  public ConfigProperty<Integer> missChancePercent() {
    return this.missChancePercent;
  }

  public ConfigProperty<Integer> sessionTimeoutMinutes() {
    return this.timings.sessionTimeoutMinutes();
  }

  public ConfigProperty<Integer> reactionMinMs() {
    return this.timings.reactionMinMs();
  }

  public ConfigProperty<Integer> reactionMaxMs() {
    return this.timings.reactionMaxMs();
  }

  public ConfigProperty<Integer> switchMinMs() {
    return this.timings.switchMinMs();
  }

  public ConfigProperty<Integer> switchMaxMs() {
    return this.timings.switchMaxMs();
  }

  public ConfigProperty<Integer> recastMinMs() {
    return this.timings.recastMinMs();
  }

  public ConfigProperty<Integer> recastMaxMs() {
    return this.timings.recastMaxMs();
  }
}
