package dk.nydt.mecraftplus.core.hud;

import java.util.List;
import net.labymod.api.Laby;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.gui.hud.hudwidget.background.BackgroundHudWidget;
import net.labymod.api.client.gui.hud.position.HudSize;
import net.labymod.api.client.gui.hud.position.HudWidgetAnchor;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.state.ScreenCanvas;

/**
 * Fælles layout for addonets widgets: linjer med et valgfrit ikon. Indholdet følger den side, widgetten
 * står i: i højre side flugter linjerne til højre, og ikonet sidder efter teksten.
 */
public abstract class RowHudWidget<T extends BackgroundHudWidget.BackgroundHudWidgetConfig>
    extends BackgroundHudWidget<T> {
  private static final float PAD = 3f;
  private static final float ICON = 10f;
  private static final float GAP = 3f;
  private static final float ROW = 12f;
  private static final float MIN_WIDTH = 40f;

  /** Én linje (eller ét felt i den kompakte udgave). icon må være null. */
  protected record Line(Icon icon, Component text) {}

  protected RowHudWidget(String id, Class<T> configClass) {
    super(id, configClass);
  }

  /**
   * Tegner linjerne under hinanden, eller ved siden af hinanden hvis inline er sand.
   * bar er en bjælke nederst (0-1); negativ = ingen bjælke.
   */
  protected void renderLines(RenderPhase phase, ScreenContext context, boolean editor, HudSize size,
      List<Line> lines, boolean inline, float bar) {
    if (lines.isEmpty() && bar < 0f) {
      // Alt er slået fra: intet i spillet, men stadig noget at tage fat i i editoren.
      if (!editor) {
        if (!phase.canRender()) size.set(0f, 0f);
        return;
      }
      lines = List.of(new Line(null, Component.text("Tom widget")));
    }
    float total = 0f;
    float widest = 0f;
    for (Line line : lines) {
      float width = width(line);
      widest = Math.max(widest, width);
      total += width + GAP * 2;
    }
    float content = inline ? total - GAP * 2 : widest;
    float width = Math.max(PAD * 2 + content, MIN_WIDTH);
    float height = PAD * 2 + ROW * (inline ? 1 : lines.size()) + (bar >= 0f ? 4f : 0f);

    if (!phase.canRender()) {
      size.set(width, height);
      return;
    }
    super.render(phase, context, editor, size);

    HudWidgetAnchor anchor = this.anchor();
    boolean right = anchor != null && anchor.isRight();
    boolean center = anchor != null && anchor.isCenter();
    ScreenCanvas canvas = context.canvas();
    float x = right ? width - PAD : center ? (width - content) / 2f : PAD;
    float y = PAD;
    for (Line line : lines) {
      float lineWidth = width(line);
      if (inline) {
        // I højre side går felterne fra højre mod venstre.
        draw(canvas, line, right ? x - lineWidth : x, y, right);
        x += right ? -(lineWidth + GAP * 2) : lineWidth + GAP * 2;
      } else {
        float lineX = right ? width - PAD - lineWidth : center ? (width - lineWidth) / 2f : PAD;
        draw(canvas, line, lineX, y, right);
        y += ROW;
      }
    }
    if (bar >= 0f) drawBar(canvas, width, height, bar, right);
  }

  private static float textWidth(Line line) {
    return Laby.labyAPI().renderPipeline().componentRenderer().width(line.text());
  }

  private static float width(Line line) {
    return (line.icon() != null ? ICON + GAP : 0f) + textWidth(line);
  }

  private static void draw(ScreenCanvas canvas, Line line, float x, float y, boolean right) {
    float textX = x;
    if (line.icon() != null) {
      float iconX = right ? x + textWidth(line) + GAP : x;
      canvas.submitIcon(line.icon(), iconX, y + 1f, ICON, ICON);
      if (!right) textX += ICON + GAP;
    }
    canvas.submitComponent(line.text(), textX, y + 2f, -1, 1);
  }

  private static void drawBar(ScreenCanvas canvas, float width, float height, float left, boolean right) {
    float w = width - PAD * 2;
    float y = height - PAD - 1f;
    canvas.submitRelativeRect(PAD, y, w, 2f, 0x80000000);
    int color = left > 0.5f ? 0xFF55FF55 : left > 0.2f ? 0xFFFFAA00 : 0xFFFF5555;
    if (left > 0f) canvas.submitRelativeRect(right ? PAD + w * (1f - left) : PAD, y, w * left, 2f, color);
  }
}
