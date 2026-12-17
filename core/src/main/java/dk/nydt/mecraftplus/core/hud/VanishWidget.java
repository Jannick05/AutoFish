package dk.nydt.mecraftplus.core.hud;

import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.vanish.VanishChecker;
import java.util.ArrayList;
import java.util.List;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.gui.hud.hudwidget.background.BackgroundHudWidget;
import net.labymod.api.client.gui.hud.position.HudSize;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/** Viser de mulige vanished spillere fra seneste tjek. */
public class VanishWidget extends RowHudWidget<VanishWidget.Config> {

  /** Indstillinger for widgetten. */
  public static class Config extends BackgroundHudWidget.BackgroundHudWidgetConfig {
    @SwitchSetting
    private final ConfigProperty<Boolean> icons = new ConfigProperty<>(true);

    public ConfigProperty<Boolean> icons() {
      return this.icons;
    }

    @SwitchSetting
    private final ConfigProperty<Boolean> count = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> names = new ConfigProperty<>(true);

    public boolean count() {
      return this.count.get();
    }

    public boolean names() {
      return this.names.get();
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

    List<Line> lines = new ArrayList<>();
    if (this.config.count()) lines.add(new Line(icons ? Icons.vanish() : null, title));
    if (this.config.names()) for (Component name : names) lines.add(new Line(null, name));
    renderLines(phase, context, editor, size, lines, false, -1f);
  }

  @Override
  public boolean isVisibleInGame() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    return this.isEnabled() && addon != null
        && addon.configuration().enabled().get()
        && addon.configuration().widgets().showVanish().get();
  }
}
