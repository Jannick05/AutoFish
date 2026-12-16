package dk.nydt.mecraftplus.core.config;

import net.labymod.api.configuration.loader.annotation.SpriteTexture;
import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import dk.nydt.mecraftplus.core.stats.StatsActivity;
import net.labymod.api.addon.AddonConfig;
import net.labymod.api.client.gui.screen.activity.Activity;
import net.labymod.api.client.gui.screen.widget.widgets.activity.settings.ActivitySettingWidget.ActivitySetting;
import net.labymod.api.util.MethodOrder;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.dropdown.DropdownWidget.DropdownSetting;
import net.labymod.api.configuration.loader.annotation.ConfigName;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/** Hovedindstillinger for MeCraft+. Hver funktion har sin egen kategori. */
@ConfigName("settings")
@SpriteTexture(value = "settings.png", themed = false)
public class MeCraftPlusConfiguration extends AddonConfig {

  @SwitchSetting
  @SpriteSlot(x = 0, y = 0, size = 16)
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  /** Hurtig-profil: slår grupper af funktioner til og fra med ét valg. */
  @DropdownSetting
  @SpriteSlot(x = 4, y = 0, size = 16)
  private final ConfigProperty<ProfileEnum> profile = new ConfigProperty<>(ProfileEnum.CUSTOM);

  /** Henter nye versioner fra GitHub og lægger dem på plads, når spillet lukker. */
  @SwitchSetting
  @SpriteSlot(x = 7, y = 0, size = 16)
  private final ConfigProperty<Boolean> autoUpdate = new ConfigProperty<>(true);

  /** Kategori: AutoFish. */
  @SpriteSlot(x = 1, y = 0, size = 16)
  private final AutoFishSubConfiguration autofish = new AutoFishSubConfiguration();

  /** Kategori: Farver (armor og sværd). */
  @SpriteSlot(x = 2, y = 0, size = 16)
  private final ColorsSubConfiguration colors = new ColorsSubConfiguration();

  /** Kategori: Vanish Checker. */
  @SpriteSlot(x = 3, y = 0, size = 16)
  private final VanishCheckerSubConfiguration vanish = new VanishCheckerSubConfiguration();

  /** Kategori: Widgets (vis/skjul med tast). */
  @SpriteSlot(x = 4, y = 0, size = 16)
  private final WidgetsSubConfiguration widgets = new WidgetsSubConfiguration();

  /** Kategori: Beskeder. */
  @SpriteSlot(x = 5, y = 0, size = 16)
  private final MessagesSubConfiguration messages = new MessagesSubConfiguration();

  @Override
  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }

  public ConfigProperty<ProfileEnum> profile() {
    return this.profile;
  }

  /** Anvender en profil på de enkelte funktioner. CUSTOM rører ikke noget. */
  public void applyProfile(ProfileEnum value) {
    if (value == null || value == ProfileEnum.CUSTOM) return;
    boolean fishing = value == ProfileEnum.ALL || value == ProfileEnum.FISHING;
    boolean colors = value == ProfileEnum.ALL || value == ProfileEnum.COLORS;
    this.autofish.enabled().set(fishing);
    this.widgets.showStats().set(fishing);
    this.widgets.showDebug().set(fishing && value == ProfileEnum.ALL);
    this.colors.armorEnabled().set(colors);
    this.colors.swordEnabled().set(colors);
  }

  public ConfigProperty<Boolean> autoUpdate() {
    return this.autoUpdate;
  }

  public MessagesSubConfiguration messages() {
    return this.messages;
  }

  public VanishCheckerSubConfiguration vanish() {
    return this.vanish;
  }

  public WidgetsSubConfiguration widgets() {
    return this.widgets;
  }

  public DropSubConfiguration drop() {
    return this.autofish.drop();
  }

  public ColorsSubConfiguration colors() {
    return this.colors;
  }

  /** Knap direkte i menuen: åbner skærmen med alt, der er fanget. */
  @MethodOrder(after = "messages")
  @ActivitySetting
  @SpriteSlot(x = 6, y = 0, size = 16)
  public Activity stats() {
    return new StatsActivity();
  }

  public AutoFishSubConfiguration autofish() {
    return this.autofish;
  }

  // Genveje, så resten af koden kan læse AutoFish-indstillingerne direkte.
  public ConfigProperty<Boolean> autofishEnabled() {
    return this.autofish.enabled();
  }

  public ConfigProperty<Boolean> useSplitRods() {
    return this.autofish.useSplitRods();
  }

  public ConfigProperty<Boolean> stopWithoutNormalRod() {
    return this.autofish.stopWithoutNormalRod();
  }

  public ConfigProperty<Integer> missChancePercent() {
    return this.autofish.missChancePercent();
  }

  public ConfigProperty<Integer> reactionMinMs() {
    return this.autofish.reactionMinMs();
  }

  public ConfigProperty<Integer> reactionMaxMs() {
    return this.autofish.reactionMaxMs();
  }

  public ConfigProperty<Integer> switchMinMs() {
    return this.autofish.switchMinMs();
  }

  public ConfigProperty<Integer> switchMaxMs() {
    return this.autofish.switchMaxMs();
  }

  public ConfigProperty<Integer> recastMinMs() {
    return this.autofish.recastMinMs();
  }

  public ConfigProperty<Integer> recastMaxMs() {
    return this.autofish.recastMaxMs();
  }
}
