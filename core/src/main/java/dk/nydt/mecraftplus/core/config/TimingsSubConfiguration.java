package dk.nydt.mecraftplus.core.config;

import net.labymod.api.Laby;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingSection;

/** Undermenu: hver pause vælges tilfældigt mellem mindst og højst (ms). */
public class TimingsSubConfiguration extends Config {

  @SettingSection("reaction")
  @SliderSetting(min = 0, max = 500)
  @SpriteSlot(x = 3, y = 1, size = 16)
  private final ConfigProperty<Integer> reactionMinMs = new ConfigProperty<>(115);

  @SliderSetting(min = 0, max = 500)
  @SpriteSlot(x = 4, y = 1, size = 16)
  private final ConfigProperty<Integer> reactionMaxMs = new ConfigProperty<>(235);

  @SettingSection("switching")
  @SliderSetting(min = 0, max = 3000)
  @SpriteSlot(x = 6, y = 1, size = 16)
  private final ConfigProperty<Integer> switchMinMs = new ConfigProperty<>(200);

  @SliderSetting(min = 0, max = 3000)
  @SpriteSlot(x = 7, y = 1, size = 16)
  private final ConfigProperty<Integer> switchMaxMs = new ConfigProperty<>(400);

  @SettingSection("recast")
  @SliderSetting(min = 200, max = 5000)
  @SpriteSlot(x = 1, y = 2, size = 16)
  private final ConfigProperty<Integer> recastMinMs = new ConfigProperty<>(200);

  @SliderSetting(min = 200, max = 5000)
  @SpriteSlot(x = 2, y = 2, size = 16)
  private final ConfigProperty<Integer> recastMaxMs = new ConfigProperty<>(340);

  @SettingSection("session")
  @SliderSetting(min = 1, max = 120)
  @SpriteSlot(x = 2, y = 1, size = 16)
  private final ConfigProperty<Integer> sessionTimeoutMinutes = new ConfigProperty<>(15);

  public TimingsSubConfiguration() {
    keepOrdered(this.reactionMinMs, this.reactionMaxMs);
    keepOrdered(this.switchMinMs, this.switchMaxMs);
    keepOrdered(this.recastMinMs, this.recastMaxMs);
  }

  /**
   * Stopper den skyder, man flytter, ved den anden: Mindst kan ikke komme over Højst og omvendt.
   * Der rettes først i næste tick, så skyderen på skærmen følger med, og så begge værdier
   * er læst, når gemte indstillinger indlæses.
   */
  private static void keepOrdered(ConfigProperty<Integer> min, ConfigProperty<Integer> max) {
    min.addChangeListener(() -> Laby.labyAPI().minecraft().executeNextTick(() -> {
      if (min.get() > max.get()) min.set(max.get());
    }));
    max.addChangeListener(() -> Laby.labyAPI().minecraft().executeNextTick(() -> {
      if (max.get() < min.get()) max.set(min.get());
    }));
  }

  public ConfigProperty<Integer> sessionTimeoutMinutes() {
    return this.sessionTimeoutMinutes;
  }

  public ConfigProperty<Integer> reactionMinMs() {
    return this.reactionMinMs;
  }

  public ConfigProperty<Integer> reactionMaxMs() {
    return this.reactionMaxMs;
  }

  public ConfigProperty<Integer> switchMinMs() {
    return this.switchMinMs;
  }

  public ConfigProperty<Integer> switchMaxMs() {
    return this.switchMaxMs;
  }

  public ConfigProperty<Integer> recastMinMs() {
    return this.recastMinMs;
  }

  public ConfigProperty<Integer> recastMaxMs() {
    return this.recastMaxMs;
  }
}
