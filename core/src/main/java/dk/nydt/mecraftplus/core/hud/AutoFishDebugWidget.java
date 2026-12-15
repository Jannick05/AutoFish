package dk.nydt.mecraftplus.core.hud;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.autofish.AutoFishStats;
import dk.nydt.mecraftplus.core.autofish.AutoFishTimings;

import net.labymod.api.client.gui.hud.hudwidget.text.TextHudWidget;
import net.labymod.api.client.gui.hud.hudwidget.text.TextHudWidgetConfig;
import net.labymod.api.client.gui.hud.hudwidget.text.TextLine;

/** Debug: viser den senest målte tid for hvert trin i AutoFish. */
public class AutoFishDebugWidget extends TextHudWidget<TextHudWidgetConfig> {
  private TextLine biteWaitLine;
  private TextLine reactionLine;
  private TextLine toNormalLine;
  private TextLine toLureLine;
  private TextLine recastLine;
  private TextLine cycleLine;

  public AutoFishDebugWidget() {
    super("autofish_debug");
  }

  @Override
  public void load(TextHudWidgetConfig config) {
    super.load(config);
    // Linjerne står i den rækkefølge, trinnene sker i: kast, skift, bid, indhaling, skift, kast.
    this.toNormalLine = super.createLine("Skift til normal", "-");
    this.biteWaitLine = super.createLine("Ventede på bid", "-");
    this.reactionLine = super.createLine("Reaktion", "-");
    this.toLureLine = super.createLine("Skift til Lure", "-");
    this.recastLine = super.createLine("Nyt kast", "-");
    this.cycleLine = super.createLine("Hel runde", "-");
  }

  @Override
  public void onTick(boolean isEditorContext) {
    super.onTick(isEditorContext);
    this.toNormalLine.updateAndFlush(format(AutoFishTimings.toNormal()));
    this.biteWaitLine.updateAndFlush(format(AutoFishTimings.biteWait()));
    this.reactionLine.updateAndFlush(format(AutoFishTimings.reaction()));
    this.toLureLine.updateAndFlush(format(AutoFishTimings.toLure()));
    this.recastLine.updateAndFlush(format(AutoFishTimings.recast()));
    this.cycleLine.updateAndFlush(format(AutoFishTimings.cycle()));
  }

  /** Vises kun i spillet, når AutoFish er slået til, og en session er i gang. */
  @Override
  public boolean isVisibleInGame() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    return super.isVisibleInGame() && addon != null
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
