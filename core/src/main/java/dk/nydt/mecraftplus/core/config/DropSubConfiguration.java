package dk.nydt.mecraftplus.core.config;

import java.util.Locale;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.annotation.SpriteSlot;
import net.labymod.api.configuration.loader.annotation.SpriteTexture;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingRequires;
import net.labymod.api.configuration.settings.annotation.SettingSection;

@SpriteTexture(value = "drop.png", themed = false)
/** Kategori: Auto-drop. Slå til pr. fangst, hvad der automatisk skal smides, når det fanges. */
public class DropSubConfiguration extends Config {

  @SwitchSetting
  @SpriteSlot(x = 0, y = 0, size = 16)
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 4, y = 4, size = 16)
  private final ConfigProperty<Boolean> markSlots = new ConfigProperty<>(true);

  /** Pausen fra fangsten til genstanden smides, valgt tilfældigt mellem mindst og højst. */
  @SettingSection("delay")
  @SettingRequires("enabled")
  @SliderSetting(min = 0, max = 10000)
  @SpriteSlot(x = 1, y = 0, size = 16)
  private final ConfigProperty<Integer> delayMinMs = new ConfigProperty<>(1500);

  @SettingRequires("enabled")
  @SliderSetting(min = 0, max = 10000)
  @SpriteSlot(x = 2, y = 0, size = 16)
  private final ConfigProperty<Integer> delayMaxMs = new ConfigProperty<>(4000);

  public DropSubConfiguration() {
    // Mindst kan ikke komme over højst og omvendt (rettes i næste tick, så skyderen følger med).
    this.delayMinMs.addChangeListener(() -> Laby.labyAPI().minecraft().executeNextTick(() -> {
      if (this.delayMinMs.get() > this.delayMaxMs.get()) this.delayMinMs.set(this.delayMaxMs.get());
    }));
    this.delayMaxMs.addChangeListener(() -> Laby.labyAPI().minecraft().executeNextTick(() -> {
      if (this.delayMaxMs.get() < this.delayMinMs.get()) this.delayMaxMs.set(this.delayMinMs.get());
    }));
  }

  public ConfigProperty<Integer> delayMinMs() {
    return this.delayMinMs;
  }

  public ConfigProperty<Integer> delayMaxMs() {
    return this.delayMaxMs;
  }

  @SettingSection("fish")
  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 3, y = 0, size = 16)
  private final ConfigProperty<Boolean> cod = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 4, y = 0, size = 16)
  private final ConfigProperty<Boolean> salmon = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 5, y = 0, size = 16)
  private final ConfigProperty<Boolean> pufferfish = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 6, y = 0, size = 16)
  private final ConfigProperty<Boolean> tropicalFish = new ConfigProperty<>(false);

  @SettingSection("special")
  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 7, y = 0, size = 16)
  private final ConfigProperty<Boolean> bread = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 0, y = 1, size = 16)
  private final ConfigProperty<Boolean> wheat = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 1, y = 1, size = 16)
  private final ConfigProperty<Boolean> wheatSeeds = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 2, y = 1, size = 16)
  private final ConfigProperty<Boolean> hayBlock = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 3, y = 1, size = 16)
  private final ConfigProperty<Boolean> bone = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 4, y = 1, size = 16)
  private final ConfigProperty<Boolean> string = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 5, y = 1, size = 16)
  private final ConfigProperty<Boolean> coal = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 6, y = 1, size = 16)
  private final ConfigProperty<Boolean> lapisLazuli = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 7, y = 1, size = 16)
  private final ConfigProperty<Boolean> ironIngot = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 0, y = 2, size = 16)
  private final ConfigProperty<Boolean> diamond = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 1, y = 2, size = 16)
  private final ConfigProperty<Boolean> woodenSword = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 2, y = 2, size = 16)
  private final ConfigProperty<Boolean> woodenPickaxe = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 3, y = 2, size = 16)
  private final ConfigProperty<Boolean> ironAxe = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 4, y = 2, size = 16)
  private final ConfigProperty<Boolean> ironPickaxe = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 5, y = 2, size = 16)
  private final ConfigProperty<Boolean> leatherHelmet = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 6, y = 2, size = 16)
  private final ConfigProperty<Boolean> leatherChestplate = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 7, y = 2, size = 16)
  private final ConfigProperty<Boolean> leatherLeggings = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 0, y = 3, size = 16)
  private final ConfigProperty<Boolean> leatherBoots = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 1, y = 3, size = 16)
  private final ConfigProperty<Boolean> ironHelmet = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 2, y = 3, size = 16)
  private final ConfigProperty<Boolean> ironChestplate = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 3, y = 3, size = 16)
  private final ConfigProperty<Boolean> ironLeggings = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 4, y = 3, size = 16)
  private final ConfigProperty<Boolean> ironBoots = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 5, y = 3, size = 16)
  private final ConfigProperty<Boolean> fishingRod = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 6, y = 3, size = 16)
  private final ConfigProperty<Boolean> musicDiscWait = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 7, y = 3, size = 16)
  private final ConfigProperty<Boolean> skullPotterySherd = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 0, y = 4, size = 16)
  private final ConfigProperty<Boolean> prizePotterySherd = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 1, y = 4, size = 16)
  private final ConfigProperty<Boolean> flowPotterySherd = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 2, y = 4, size = 16)
  private final ConfigProperty<Boolean> minerPotterySherd = new ConfigProperty<>(false);

  @SettingRequires("enabled")
  @SwitchSetting
  @SpriteSlot(x = 3, y = 4, size = 16)
  private final ConfigProperty<Boolean> playerHead = new ConfigProperty<>(false);

  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }

  /** True, hvis den fangst (serverens navn, fx "Wheat Seeds") er slået til at blive smidt. */
  /** Markerer de felter i inventory, som bliver smidt, med en rød kant. */
  public ConfigProperty<Boolean> markSlots() {
    return this.markSlots;
  }

  public boolean shouldDrop(String serverName) {
    if (!this.enabled.get() || serverName == null) return false;
    ConfigProperty<Boolean> property = property(serverName.trim().toLowerCase(Locale.ROOT));
    return property != null && property.get();
  }

  // Direkte opslag på felterne (ikke et gemt kort), så det altid er de kontakter, du ser i menuen.
  private ConfigProperty<Boolean> property(String name) {
    switch (name) {
      case "cod": return this.cod;
      case "salmon": return this.salmon;
      case "pufferfish": return this.pufferfish;
      case "tropical fish": return this.tropicalFish;
      case "bread": return this.bread;
      case "wheat": return this.wheat;
      case "wheat seeds": return this.wheatSeeds;
      case "hay block": return this.hayBlock;
      case "bone": return this.bone;
      case "string": return this.string;
      case "coal": return this.coal;
      case "lapis lazuli": return this.lapisLazuli;
      case "iron ingot": return this.ironIngot;
      case "diamond": return this.diamond;
      case "wooden sword": return this.woodenSword;
      case "wooden pickaxe": return this.woodenPickaxe;
      case "iron axe": return this.ironAxe;
      case "iron pickaxe": return this.ironPickaxe;
      case "leather helmet": return this.leatherHelmet;
      case "leather chestplate": return this.leatherChestplate;
      case "leather leggings": return this.leatherLeggings;
      case "leather boots": return this.leatherBoots;
      case "iron helmet": return this.ironHelmet;
      case "iron chestplate": return this.ironChestplate;
      case "iron leggings": return this.ironLeggings;
      case "iron boots": return this.ironBoots;
      case "fishing rod": return this.fishingRod;
      case "music disc wait": return this.musicDiscWait;
      case "skull pottery sherd": return this.skullPotterySherd;
      case "prize pottery sherd": return this.prizePotterySherd;
      case "flow pottery sherd": return this.flowPotterySherd;
      case "miner pottery sherd": return this.minerPotterySherd;
      case "player head": return this.playerHead;
      default: return null;
    }
  }
}
