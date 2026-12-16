package dk.nydt.mecraftplus.core;

import dk.nydt.mecraftplus.core.config.MeCraftPlusConfiguration;
import dk.nydt.mecraftplus.core.hud.AutoFishHudWidget;

import net.labymod.api.addon.LabyAddon;
import net.labymod.api.models.addon.annotation.AddonMain;

@AddonMain
public class MeCraftPlusAddon extends LabyAddon<MeCraftPlusConfiguration> {
  public static MeCraftPlusAddon instance;

  @Override
  protected void enable() {
    instance = this;
    dk.nydt.mecraftplus.core.stats.CatchStats.load();
    this.registerSettingCategory();
    dk.nydt.mecraftplus.core.update.Updater.start();
    this.configuration().profile().addChangeListener((property, oldValue, newValue) -> this.configuration().applyProfile(newValue));
    this.registerListener(new dk.nydt.mecraftplus.core.effects.Effects.Overlay());
    this.registerListener(new dk.nydt.mecraftplus.core.chat.CatchChatFormatter());
    this.registerListener(new dk.nydt.mecraftplus.core.autofish.ToggleNotifier(this));
    this.registerListener(new dk.nydt.mecraftplus.core.vanish.VanishKeyListener(this));
    this.registerCommand(new dk.nydt.mecraftplus.core.vanish.VanishCheckCommand());
    this.labyAPI().hudWidgetRegistry().register(new dk.nydt.mecraftplus.core.hud.AutoFishHudWidget());
    this.labyAPI().hudWidgetRegistry().register(new dk.nydt.mecraftplus.core.hud.AutoFishDebugWidget());
    this.logger().info("[AutoFish] MeCraft+ aktiveret (forfatter: Nydt)");
  }

  @Override
  protected Class<MeCraftPlusConfiguration> configurationClass() {
    return MeCraftPlusConfiguration.class;
  }
}
