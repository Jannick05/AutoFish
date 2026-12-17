package dk.nydt.mecraftplus.core.hud;

import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.autofish.AutoFishStats;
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

/**
 * Viser den aktuelle fiskesession med ikoner: tid, fangster, fangster pr. time, særlige, missede og stænger.
 * En bjælke nederst viser, hvor meget af tiden uden fiskeri der er tilbage, før sessionen slutter.
 */
public class AutoFishHudWidget extends RowHudWidget<AutoFishHudWidget.Config> {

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

    @SwitchSetting
    private final ConfigProperty<Boolean> session = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> catches = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> perHour = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> special = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> missed = new ConfigProperty<>(true);

    @SwitchSetting
    private final ConfigProperty<Boolean> rods = new ConfigProperty<>(true);

    /** Om linjen skal vises. */
    public boolean shows(String label) {
      return switch (label) {
        case "Session" -> this.session.get();
        case "Fangster" -> this.catches.get();
        case "Pr. time" -> this.perHour.get();
        case "Særlige" -> this.special.get();
        case "Missede" -> this.missed.get();
        case "Stænger" -> this.rods.get();
        default -> true;
      };
    }

    public ConfigProperty<Boolean> timeBar() {
      return this.timeBar;
    }
  }

  private record Row(Icon icon, String label, String value) {}

  public AutoFishHudWidget() {
    super("autofish_stats", Config.class);
    this.setIcon(Icons.glyph(6, 0));
  }

  @Override
  public void render(RenderPhase phase, ScreenContext context, boolean editor, HudSize size) {
    boolean compact = this.config.compact().get();
    boolean icons = this.config.icons().get();
    List<Line> lines = new ArrayList<>();
    for (Row row : rows()) if (this.config.shows(row.label())) lines.add(new Line(icons ? row.icon() : null, text(row, compact)));
    float bar = this.config.timeBar().get() ? AutoFishStats.timeLeftFraction() : -1f;
    renderLines(phase, context, editor, size, lines, compact, bar);
  }

  /** Rækkerne. I den kompakte udgave kun ikon og tal. */
  private static List<Row> rows() {
    List<Row> rows = new ArrayList<>();
    rows.add(new Row(Icons.glyph(0, 1), "Session", sessionText()));
    rows.add(new Row(Icons.glyph(1, 0), "Fangster", String.valueOf(AutoFishStats.catches())));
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
