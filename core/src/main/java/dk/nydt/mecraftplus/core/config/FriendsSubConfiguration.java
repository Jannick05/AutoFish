package dk.nydt.mecraftplus.core.config;

import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/** Kategori: Venner. Alt, der bruger LabyMod-venner med addonet. */
public class FriendsSubConfiguration extends Config {

  /** Del POI-oplysninger med LabyMod-venner, der også har addonet. */
  @SwitchSetting
  @SpriteSlot(x = 2, y = 6, size = 16)
  private final ConfigProperty<Boolean> share = new ConfigProperty<>(true);

  /** Venner med addonet får et glow-omrids. */
  @SwitchSetting
  @SpriteSlot(x = 3, y = 7, size = 16)
  private final ConfigProperty<Boolean> friendGlow = new ConfigProperty<>(false);

  /** Hele modellen af venner med addonet tegnes gennem vægge. */
  @SwitchSetting
  @SpriteSlot(x = 3, y = 0, size = 16)
  private final ConfigProperty<Boolean> friendSeeThrough = new ConfigProperty<>(false);

  public ConfigProperty<Boolean> share() {
    return this.share;
  }

  public ConfigProperty<Boolean> friendGlow() {
    return this.friendGlow;
  }

  public ConfigProperty<Boolean> friendSeeThrough() {
    return this.friendSeeThrough;
  }
}
