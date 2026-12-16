package dk.nydt.mecraftplus.core.hud;

import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.autofish.AutoFishStats;
import dk.nydt.mecraftplus.core.autofish.AutoFishTimings;
import java.util.List;
import net.labymod.api.Laby;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.gui.hud.hudwidget.background.BackgroundHudWidget;
import net.labymod.api.client.gui.hud.position.HudSize;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.state.ScreenCanvas;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.render.RenderPipeline;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/** Debug: viser den senest målte tid for hvert trin i AutoFish, med ikoner, i samme stil som tælleren. */
public class AutoFishDebugWidget extends BackgroundHudWidget<AutoFishDebugWidget.Config> {
  private static final float PAD = 3f;
  private static final float ICON = 10f;
  private static final float GAP = 3f;
  private static final float ROW = 12f;

  /** Indstillinger for widgetten. */
  public static class Config extends BackgroundHudWidget.BackgroundHudWidgetConfig {
    @SwitchSetting
    private final ConfigProperty<Boolean> icons = new ConfigProperty<>(true);

    public ConfigProperty<Boolean> icons() {
      return this.icons;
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
    List<Row> rows = rows();
    RenderPipeline pipeline = Laby.labyAPI().renderPipeline();

    float widest = 0f;
    for (Row row : rows) {
      float textWidth = pipeline.componentRenderer().width(text(row));
      widest = Math.max(widest, (icons ? ICON + GAP : 0f) + textWidth);
    }
    float width = Math.max(PAD * 2 + widest, 40f);
    float height = PAD * 2 + ROW * rows.size();

    if (!phase.canRender()) {
      size.set(width, height);
      return;
    }
    super.render(phase, context, editor, size);

    ScreenCanvas canvas = context.canvas();
    float y = PAD;
    for (Row row : rows) {
      float textX = PAD;
      if (icons) {
        canvas.submitIcon(row.icon(), PAD, y + 1f, ICON, ICON);
        textX += ICON + GAP;
      }
      canvas.submitComponent(text(row), textX, y + 2f, -1, 1);
      y += ROW;
    }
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
