package dk.nydt.mecraftplus.core.hud;

import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.autofish.AutoFishStats;
import java.util.ArrayList;
import java.util.List;
import net.labymod.api.Laby;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.gui.hud.hudwidget.background.BackgroundHudWidget;
import net.labymod.api.client.gui.hud.position.HudSize;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.render.RenderPipeline;
import net.labymod.api.client.render.matrix.Stack;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/**
 * Viser den aktuelle fiskesession med ikoner: tid, fangster, fangster pr. time, særlige, missede og stænger.
 * En bjælke nederst viser, hvor meget af tiden uden fiskeri der er tilbage, før sessionen slutter.
 */
public class AutoFishHudWidget extends BackgroundHudWidget<AutoFishHudWidget.Config> {
  private static final float PAD = 3f;
  private static final float ICON = 10f;
  private static final float GAP = 3f;
  private static final float ROW = 12f;

  /** Indstillinger for widgetten. */
  public static class Config extends BackgroundHudWidget.BackgroundHudWidgetConfig {
    @SwitchSetting
    private final ConfigProperty<Boolean> compact = new ConfigProperty<>(false);

    @SwitchSetting
    private final ConfigProperty<Boolean> icons = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> timeBar = new ConfigProperty<>(true);

    public ConfigProperty<Boolean> compact() {
      return this.compact;
    }

    public ConfigProperty<Boolean> icons() {
      return this.icons;
    }

    public ConfigProperty<Boolean> timeBar() {
      return this.timeBar;
    }
  }

  private record Row(Icon icon, String label, String value) {}

  public AutoFishHudWidget() {
    super("autofish_stats", Config.class);
  }

  @Override
  public void render(RenderPhase phase, ScreenContext context, boolean editor, HudSize size) {
    Config config = this.config;
    boolean compact = config.compact().get();
    boolean icons = config.icons().get();
    boolean bar = config.timeBar().get();
    List<Row> rows = rows(compact);
    RenderPipeline pipeline = Laby.labyAPI().renderPipeline();

    float width;
    float height;
    if (compact) {
      width = PAD * 2;
      for (Row row : rows) width += cell(pipeline, row, icons, compact) + GAP * 2;
      width -= GAP * 2;
      height = PAD * 2 + ROW;
    } else {
      float widest = 0f;
      for (Row row : rows) widest = Math.max(widest, cell(pipeline, row, icons, compact));
      width = PAD * 2 + widest;
      height = PAD * 2 + ROW * rows.size();
    }
    if (bar) height += 4f;
    width = Math.max(width, 40f);

    if (!phase.canRender()) {
      size.set(width, height);
      return;
    }
    super.render(phase, context, editor, size);

    Stack stack = context.stack();
    float x = PAD;
    float y = PAD;
    for (Row row : rows) {
      drawCell(pipeline, stack, row, icons, compact, x, y);
      if (compact) {
        x += cell(pipeline, row, icons, compact) + GAP * 2;
      } else {
        y += ROW;
      }
    }
    if (bar) drawBar(pipeline, stack, width, height);
  }

  /** Rækkerne. I den kompakte udgave kun ikon og tal. */
  private static List<Row> rows(boolean compact) {
    List<Row> rows = new ArrayList<>();
    rows.add(new Row(Icons.glyph(0, 1), "Session", sessionText()));
    rows.add(new Row(Icons.glyph(1, 0), "Fangster", String.valueOf(AutoFishStats.catches())));
    if (compact) {
      rows.add(new Row(Icons.glyph(6, 5), "Særlige", String.valueOf(AutoFishStats.special())));
      return rows;
    }
    rows.add(new Row(Icons.glyph(6, 0), "Pr. time", String.valueOf(AutoFishStats.catchesPerHour())));
    rows.add(new Row(Icons.glyph(6, 5), "Særlige", String.valueOf(AutoFishStats.special())));
    rows.add(new Row(Icons.glyph(7, 5), "Missede", String.valueOf(AutoFishStats.misses())));
    rows.add(new Row(Icons.glyph(0, 3), "Stænger", String.valueOf(AutoFishStats.rodsLeft())));
    return rows;
  }

  private static Component text(Row row, boolean compact) {
    Component value = Component.text(row.value(), NamedTextColor.WHITE);
    if (compact) return value;
    return Component.text(row.label() + ": ", NamedTextColor.GRAY).append(value);
  }

  private static float cell(RenderPipeline pipeline, Row row, boolean icons, boolean compact) {
    float textWidth = pipeline.componentRenderer().width(text(row, compact));
    return (icons ? ICON + GAP : 0f) + textWidth;
  }

  private static void drawCell(RenderPipeline pipeline, Stack stack, Row row, boolean icons, boolean compact, float x,
      float y) {
    float textX = x;
    if (icons) {
      row.icon().render(stack, x, y + 1f, ICON);
      textX += ICON + GAP;
    }
    pipeline.componentRenderer().builder().text(text(row, compact)).pos(textX, y + 2f).shadow(true).render(stack);
  }

  private static void drawBar(RenderPipeline pipeline, Stack stack, float width, float height) {
    float left = AutoFishStats.timeLeftFraction();
    float x = PAD;
    float w = width - PAD * 2;
    float y = height - PAD - 1f;
    pipeline.rectangleRenderer().renderRectangle(stack, x, y, x + w, y + 2f, 0x80000000);
    int color = left > 0.5f ? 0xFF55FF55 : left > 0.2f ? 0xFFFFAA00 : 0xFFFF5555;
    if (left > 0f) pipeline.rectangleRenderer().renderRectangle(stack, x, y, x + w * left, y + 2f, color);
  }

  /** Vises kun i spillet, når AutoFish er slået til, og en session er i gang. */
  @Override
  public boolean isVisibleInGame() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    return this.isEnabled() && addon != null
        && addon.configuration().enabled().get()
        && addon.configuration().widgets().showStats().get()
        && addon.configuration().autofishEnabled().get()
        && AutoFishStats.sessionActive();
  }

  private static String sessionText() {
    long millis = AutoFishStats.sessionMillis();
    if (!AutoFishStats.sessionActive() && millis == 0L) return "Ingen";
    long seconds = millis / 1000L;
    String time = seconds >= 3600L
        ? String.format("%d:%02d:%02d", seconds / 3600L, seconds / 60L % 60L, seconds % 60L)
        : String.format("%d:%02d", seconds / 60L, seconds % 60L);
    return AutoFishStats.sessionActive() ? time : "Slut (" + time + ")";
  }
}
