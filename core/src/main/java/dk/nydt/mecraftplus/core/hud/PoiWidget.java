package dk.nydt.mecraftplus.core.hud;

import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.poi.Poi;
import dk.nydt.mecraftplus.core.poi.Pois;
import java.util.ArrayList;
import java.util.List;
import net.labymod.api.Laby;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.gui.hud.hudwidget.background.BackgroundHudWidget;
import net.labymod.api.client.gui.hud.position.HudSize;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.state.ScreenCanvas;
import net.labymod.api.client.render.RenderPipeline;

/** Viser, hvornår stederne sidst blev røvet, og hvornår de er klar igen. */
public class PoiWidget extends BackgroundHudWidget<BackgroundHudWidget.BackgroundHudWidgetConfig> {
  private static final float PAD = 3f;
  private static final float ROW = 12f;

  public PoiWidget() {
    super("pois", BackgroundHudWidget.BackgroundHudWidgetConfig.class);
    this.setIcon(Icons.glyph(4, 0));
  }

  @Override
  public void render(RenderPhase phase, ScreenContext context, boolean editor, HudSize size) {
    List<Component> lines = new ArrayList<>();
    long now = System.currentTimeMillis();
    for (Poi poi : Poi.values()) {
      lines.add(Component.text(poi.title() + ": ", NamedTextColor.GRAY).append(status(poi, now)));
    }

    RenderPipeline pipeline = Laby.labyAPI().renderPipeline();
    float widest = 0f;
    for (Component line : lines) widest = Math.max(widest, pipeline.componentRenderer().width(line));
    float width = PAD * 2 + widest;
    float height = PAD * 2 + ROW * lines.size();

    if (!phase.canRender()) {
      size.set(width, height);
      return;
    }
    super.render(phase, context, editor, size);

    ScreenCanvas canvas = context.canvas();
    float y = PAD;
    for (Component line : lines) {
      canvas.submitComponent(line, PAD, y + 2f, -1, 1);
      y += ROW;
    }
  }

  private static Component status(Poi poi, long now) {
    long last = Pois.last(poi);
    if (last == 0L) return Component.text(poi.mine() ? "ingen tid sat" : "ikke set", NamedTextColor.DARK_GRAY);
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (poi.mine()) {
      int minutes = addon == null ? 0 : addon.configuration().pois().intervalMinutes(poi);
      if (minutes <= 0) return Component.text("resat kl. " + Pois.clock(last), NamedTextColor.WHITE);
      long next = Pois.nextReset(last, minutes, now);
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
