package dk.nydt.mecraftplus.core.hud;

import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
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
      lines.add(new Line(icons ? Icons.glyph(poi.iconX(), poi.iconY()) : null, Component.text(poi.title() + ": ", NamedTextColor.GRAY).append(status(poi, now))));
    }
    renderLines(phase, context, editor, size, lines, false, -1f);
  }

  private static Component status(Poi poi, long now) {
    long last = Pois.last(poi);
    if (last == 0L) return Component.text(poi.mine() ? "ingen tid sat" : "ikke set", NamedTextColor.DARK_GRAY);
    if (poi.mine()) {
      long next = Pois.nextReset(last, poi.cooldownMinutes(), now);
      return Component.text("om " + Pois.duration(next - now) + " (kl. " + Pois.clock(next) + ")",
          NamedTextColor.WHITE);
    }
    int minutes = poi.cooldownMinutes();
    if (minutes <= 0) {
      return Component.text("røvet for " + Pois.duration(now - last) + " siden", NamedTextColor.WHITE);
    }
    long left = last + minutes * 60_000L - now;
    return left <= 0L
        ? Component.text("Klar", NamedTextColor.GREEN)
        : Component.text("om " + Pois.duration(left), NamedTextColor.WHITE);
  }

  @Override
  public boolean isVisibleInGame() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    return this.isEnabled() && addon != null
        && addon.configuration().enabled().get()
        && addon.configuration().widgets().showPois().get();
  }
}
