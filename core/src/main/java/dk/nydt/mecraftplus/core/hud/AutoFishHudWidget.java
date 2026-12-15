package dk.nydt.mecraftplus.core.hud;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.autofish.AutoFishStats;

import net.labymod.api.client.gui.hud.hudwidget.text.TextHudWidget;
import net.labymod.api.client.gui.hud.hudwidget.text.TextHudWidgetConfig;
import net.labymod.api.client.gui.hud.hudwidget.text.TextLine;

/** Viser den aktuelle fiskesession: tid, fangster, fangster pr. time, særlige og missede. */
public class AutoFishHudWidget extends TextHudWidget<TextHudWidgetConfig> {
  private TextLine sessionLine;
  private TextLine catchesLine;
  private TextLine perHourLine;
  private TextLine specialLine;
  private TextLine missesLine;
  private TextLine rodsLine;

  public AutoFishHudWidget() {
    super("autofish_stats");
  }

  @Override
  public void load(TextHudWidgetConfig config) {
    super.load(config);
    this.sessionLine = super.createLine("Session", "Ingen");
    this.catchesLine = super.createLine("Fangster", "0");
    this.perHourLine = super.createLine("Pr. time", "0");
    this.specialLine = super.createLine("Særlige", "0");
    this.missesLine = super.createLine("Missede", "0");
    this.rodsLine = super.createLine("Rods tilbage", "0");
  }

  @Override
  public void onTick(boolean isEditorContext) {
    super.onTick(isEditorContext);
    this.sessionLine.updateAndFlush(sessionText());
    this.catchesLine.updateAndFlush(AutoFishStats.catches());
    this.perHourLine.updateAndFlush(AutoFishStats.catchesPerHour());
    this.specialLine.updateAndFlush(AutoFishStats.special());
    this.missesLine.updateAndFlush(AutoFishStats.misses());
    this.rodsLine.updateAndFlush(AutoFishStats.rodsLeft());
  }

  /** Vises kun i spillet, når AutoFish er slået til, og en session er i gang. */
  @Override
  public boolean isVisibleInGame() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    return super.isVisibleInGame() && addon != null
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
