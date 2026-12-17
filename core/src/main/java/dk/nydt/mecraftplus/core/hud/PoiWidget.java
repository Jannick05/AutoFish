package dk.nydt.mecraftplus.core.hud;

import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.poi.MineScanner;
import dk.nydt.mecraftplus.core.poi.Poi;
import dk.nydt.mecraftplus.core.poi.Pois;
import java.util.ArrayList;
import java.util.List;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.gui.hud.hudwidget.background.BackgroundHudWidget;
import net.labymod.api.client.gui.hud.position.HudSize;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/** Viser, hvornår stederne sidst blev røvet, og hvornår de er klar igen. */
public class PoiWidget extends RowHudWidget<PoiWidget.Config> {
  /** Indstillinger for widgetten (LabyMods egen klasse er abstrakt og kan ikke oprettes). */
  public static class Config extends BackgroundHudWidget.BackgroundHudWidgetConfig {
    @SwitchSetting
    private final ConfigProperty<Boolean> icons = new ConfigProperty<>(true);

    public ConfigProperty<Boolean> icons() {
      return this.icons;
    }

    @SwitchSetting
    private final ConfigProperty<Boolean> bank = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> depot = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> detention = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> mineSchool = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> mineGym = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> mineBrick = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> contents = new ConfigProperty<>(true);

    public boolean mineContents() {
      return this.contents.get();
    }

    /** Om stedet skal vises i widgetten. */
    public boolean shows(Poi poi) {
      return switch (poi) {
        case BANK -> this.bank.get();
        case DEPOT -> this.depot.get();
        case DETENTION -> this.detention.get();
        case MINE_SCHOOL -> this.mineSchool.get();
        case MINE_GYM -> this.mineGym.get();
        case MINE_BRICK -> this.mineBrick.get();
      };
    }
  }


  public PoiWidget() {
    super("pois", Config.class);
    this.setIcon(Icons.glyph(2, 6));
  }

  @Override
  public void render(RenderPhase phase, ScreenContext context, boolean editor, HudSize size) {
    List<Line> lines = new ArrayList<>();
    long now = System.currentTimeMillis();
    boolean icons = this.config.icons().get();
    for (Poi poi : Poi.values()) {
      if (!this.config.shows(poi)) continue;
      lines.add(new Line(icons ? Icons.glyph(poi.iconX(), poi.iconY()) : null, Component.text(poi.shortTitle() + ": ", NamedTextColor.GRAY).append(status(poi, now))
          .append(contents(poi))));
    }
    renderLines(phase, context, editor, size, lines, false, -1f);
  }

  /** Indholdet af en PVP-mine, når man er i nærheden af den. */
  private Component contents(Poi poi) {
    if (poi == Poi.MINE_BRICK) {
      MineScanner.Count bricks = MineScanner.brick();
      if (bricks == null || bricks.bricks() == 0 || !this.config.mineContents()) return Component.empty();
      return Component.text(" B:" + bricks.bricks(), NamedTextColor.RED);
    }
    MineScanner.Count count = switch (poi) {
      case MINE_SCHOOL -> MineScanner.school();
      case MINE_GYM -> MineScanner.gym();
      default -> null;
    };
    if (count == null || !this.config.mineContents()) return Component.empty();
    Component text = count.air() == 0
        ? Component.text(" Urørt", NamedTextColor.GREEN)
        : Component.empty();
    if (count.lapis() > 0) text = text.append(Component.text(" L:" + count.lapis(), NamedTextColor.BLUE));
    if (count.diamond() > 0) text = text.append(Component.text(" D:" + count.diamond(), NamedTextColor.AQUA));
    if (count.emerald() > 0) text = text.append(Component.text(" E:" + count.emerald(), NamedTextColor.GREEN));
    return text;
  }

  private static Component status(Poi poi, long now) {
    long last = Pois.last(poi);
    if (poi == Poi.MINE_BRICK) {
      // Tiden er tilfældig: efter et reset kendes den næste først, når man har set skiltet igen.
      long reset = Pois.brickReset(last, java.time.ZonedDateTime.now());
      return reset > now
          ? Component.text(Pois.duration(reset - now), NamedTextColor.WHITE)
          : Component.text("-", NamedTextColor.DARK_GRAY);
    }
    if (last == 0L) return Component.text("-", NamedTextColor.DARK_GRAY);
    if (poi.mine()) {
      long next = Pois.nextReset(last, poi.cooldownMinutes(), now);
      return Component.text(Pois.duration(next - now), NamedTextColor.WHITE);
    }
    int minutes = poi.cooldownMinutes();
    if (minutes <= 0) {
      return Component.text("røvet for " + Pois.duration(now - last) + " siden", NamedTextColor.WHITE);
    }
    long left = last + minutes * 60_000L - now;
    return left <= 0L
        ? Component.text("Klar", NamedTextColor.GREEN)
        : Component.text(Pois.duration(left), NamedTextColor.WHITE);
  }

  @Override
  public boolean isVisibleInGame() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    return this.isEnabled() && addon != null
        && addon.configuration().enabled().get()
        && addon.configuration().widgets().showPois().get();
  }
}
