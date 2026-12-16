package dk.nydt.mecraftplus.core.hud;

import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.vanish.VanishChecker;
import java.util.ArrayList;
import java.util.List;
import net.labymod.api.Laby;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.gui.hud.hudwidget.background.BackgroundHudWidget;
import net.labymod.api.client.gui.hud.position.HudSize;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.state.ScreenCanvas;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.render.RenderPipeline;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/** Viser de mulige vanished spillere fra seneste tjek. */
public class VanishWidget extends BackgroundHudWidget<VanishWidget.Config> {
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

  public VanishWidget() {
    super("vanish_list", Config.class);
    this.setIcon(Icons.vanish());
  }

  @Override
  public void render(RenderPhase phase, ScreenContext context, boolean editor, HudSize size) {
    boolean icons = this.config.icons().get();
    List<String> hidden = VanishChecker.lastHidden();
    if (hidden == null && editor) hidden = List.of("Spiller1", "Spiller2");

    Component title = Component.text("Vanished: ", NamedTextColor.GRAY).append(Component.text(
        hidden == null ? "ikke tjekket" : String.valueOf(hidden.size()), NamedTextColor.WHITE));
    List<Component> names = new ArrayList<>();
    if (hidden != null) {
      for (String name : hidden) names.add(Component.text(name, NamedTextColor.YELLOW));
    }

    RenderPipeline pipeline = Laby.labyAPI().renderPipeline();
    float widest = (icons ? ICON + GAP : 0f) + pipeline.componentRenderer().width(title);
    for (Component name : names) widest = Math.max(widest, pipeline.componentRenderer().width(name));
    float width = Math.max(PAD * 2 + widest, 40f);
    float height = PAD * 2 + ROW * (names.size() + 1);

    if (!phase.canRender()) {
      size.set(width, height);
      return;
    }
    super.render(phase, context, editor, size);

    ScreenCanvas canvas = context.canvas();
    float x = PAD;
    if (icons) {
      canvas.submitIcon(Icons.vanish(), PAD, PAD + 1f, ICON, ICON);
      x += ICON + GAP;
    }
    canvas.submitComponent(title, x, PAD + 2f, -1, 1);
    float y = PAD + ROW;
    for (Component name : names) {
      canvas.submitComponent(name, PAD, y + 2f, -1, 1);
      y += ROW;
    }
  }

  @Override
  public boolean isVisibleInGame() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    return this.isEnabled() && addon != null
        && addon.configuration().enabled().get()
        && addon.configuration().widgets().showVanish().get();
  }
}
