package dk.nydt.mecraftplus.core.config;

import dk.nydt.mecraftplus.core.poi.Poi;
import dk.nydt.mecraftplus.core.poi.Pois;
import net.labymod.api.Laby;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.gui.screen.widget.widgets.input.ButtonWidget.ButtonSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.TextFieldWidget.TextFieldSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingSection;
import net.labymod.api.util.MethodOrder;

/** Kategori: POIs. PVP-minernes resettider sættes her. */
public class PoisSubConfiguration extends Config {

  /** Del POI-oplysninger med LabyMod-venner, der også har addonet. */
  @SwitchSetting
  @SpriteSlot(x = 2, y = 6, size = 16)
  private final ConfigProperty<Boolean> share = new ConfigProperty<>(true);

  public ConfigProperty<Boolean> share() {
    return this.share;
  }

  @SettingSection("school")
  @TextFieldSetting
  @SpriteSlot(x = 3, y = 6, size = 16)
  private final ConfigProperty<String> schoolTime = new ConfigProperty<>("");

  @MethodOrder(after = "schoolTime")
  @ButtonSetting(text = "Gem")
  @SpriteSlot(x = 4, y = 6, size = 16)
  public void schoolSave() {
    save(Poi.MINE_SCHOOL, this.schoolTime.get());
  }

  @SettingSection("gym")
  @TextFieldSetting
  @SpriteSlot(x = 3, y = 6, size = 16)
  private final ConfigProperty<String> gymTime = new ConfigProperty<>("");

  @MethodOrder(after = "gymTime")
  @ButtonSetting(text = "Gem")
  @SpriteSlot(x = 4, y = 6, size = 16)
  public void gymSave() {
    save(Poi.MINE_GYM, this.gymTime.get());
  }

  private static void save(Poi poi, String text) {
    long time = Pois.parseTime(text);
    if (time >= 0L) Pois.record(poi, time);
    Component message = time >= 0L
        ? Component.text(poi.title() + " resat kl. " + Pois.clock(time) + ".", NamedTextColor.WHITE)
        : Component.text("Skriv tiden som tt:mm, fx 14:30.", NamedTextColor.RED);
    Laby.labyAPI().minecraft().chatExecutor().displayClientMessage(
        Component.text("[POIs] ", NamedTextColor.GOLD).append(message));
  }
}
