package dk.nydt.mecraftplus.core.hud;

import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.autofish.AutoFishStats;
import dk.nydt.mecraftplus.core.autofish.AutoFishTimings;
import java.util.ArrayList;
import java.util.List;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.gui.hud.hudwidget.background.BackgroundHudWidget;
import net.labymod.api.client.gui.hud.position.HudSize;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/** Debug: viser den senest målte tid for hvert trin i AutoFish, med ikoner, i samme stil som tælleren. */
public class AutoFishDebugWidget extends RowHudWidget<AutoFishDebugWidget.Config> {

  /** Indstillinger for widgetten. */
  public static class Config extends BackgroundHudWidget.BackgroundHudWidgetConfig {
    @SwitchSetting
    private final ConfigProperty<Boolean> icons = new ConfigProperty<>(true);

    public ConfigProperty<Boolean> icons() {
      return this.icons;
    }

    @SwitchSetting
    private final ConfigProperty<Boolean> toNormal = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> biteWait = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> reaction = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> toLure = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> recast = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> cycle = new ConfigProperty<>(true);

    /** Om linjen skal vises. */
    public boolean shows(String label) {
      return switch (label) {
        case "Skift til normal" -> this.toNormal.get();
        case "Ventede på bid" -> this.biteWait.get();
        case "Reaktion" -> this.reaction.get();
        case "Skift til Lure" -> this.toLure.get();
        case "Nyt kast" -> this.recast.get();
        case "Hel runde" -> this.cycle.get();
        default -> true;
      };
    }
  }

  private record Row(Icon icon, String label, String value) {}

  public AutoFishDebugWidget() {
    super("autofish_debug", Config.class);
    this.setIcon(Icons.glyph(4, 5));
  }

  @Override
  public void render(RenderPhase phase, ScreenContext context, boolean editor, HudSize size) {
    boolean icons = this.config.icons().get();
    List<Line> lines = new ArrayList<>();
    for (Row row : rows()) if (this.config.shows(row.label())) lines.add(new Line(icons ? row.icon() : null, text(row)));
    renderLines(phase, context, editor, size, lines, false, -1f);
  }

  /** Trinnene i den rækkefølge, de sker: skift, bid, indhaling, skift, kast. */
  private static List<Row> rows() {
    return List.of(
        new Row(Icons.glyph(5, 1), "Skift til normal", format(AutoFishTimings.toNormal())),
        new Row(Icons.glyph(2, 1), "Ventede på bid", format(AutoFishTimings.biteWait())),
        new Row(Icons.glyph(1, 1), "Reaktion", format(AutoFishTimings.reaction())),
        new Row(Icons.glyph(0, 3), "Skift til Lure", format(AutoFishTimings.toLure())),
        new Row(Icons.glyph(0, 2), "Nyt kast", format(AutoFishTimings.recast())),
        new Row(Icons.glyph(0, 1), "Hel runde", format(AutoFishTimings.cycle())));
  }

  private static Component text(Row row) {
    return Component.text(row.label() + ": ", NamedTextColor.GRAY)
        .append(Component.text(row.value(), NamedTextColor.WHITE));
  }

  /** Vises kun i spillet, når AutoFish er slået til, og en session er i gang. */
  @Override
  public boolean isVisibleInGame() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    return this.isEnabled() && addon != null
        && addon.configuration().enabled().get()
        && addon.configuration().widgets().showDebug().get()
        && addon.configuration().autofishEnabled().get()
        && AutoFishStats.sessionActive();
  }

  private static String format(long millis) {
    if (millis < 0L) return "-";
    if (millis < 10_000L) return millis + " ms";
    return String.format("%.1f s", millis / 1000.0D);
  }
}
