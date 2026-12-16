package dk.nydt.mecraftplus.core.effects;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.Notifier;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.labymod.api.Laby;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.render.RenderPipeline;
import net.labymod.api.client.gui.screen.state.ScreenCanvas;
import net.labymod.api.client.resources.ResourceLocation;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.render.GameRenderEvent;

/**
 * Effekter på skærmen og i lyden: pop-up og lyd ved særlig fangst, glimt ved bid, rød ramme ved fuldt
 * inventory og listen fra Vanish Checker. Alt kan slås fra under Widgets.
 */
public final class Effects {
  private static final Map<String, int[]> ICONS = Map.ofEntries(
      Map.entry("cod", new int[] {3, 0}),
      Map.entry("salmon", new int[] {4, 0}),
      Map.entry("pufferfish", new int[] {5, 0}),
      Map.entry("tropicalfish", new int[] {6, 0}),
      Map.entry("bread", new int[] {7, 0}),
      Map.entry("wheat", new int[] {0, 1}),
      Map.entry("wheatseeds", new int[] {1, 1}),
      Map.entry("hayblock", new int[] {2, 1}),
      Map.entry("bone", new int[] {3, 1}),
      Map.entry("string", new int[] {4, 1}),
      Map.entry("coal", new int[] {5, 1}),
      Map.entry("lapislazuli", new int[] {6, 1}),
      Map.entry("ironingot", new int[] {7, 1}),
      Map.entry("diamond", new int[] {0, 2}),
      Map.entry("woodensword", new int[] {1, 2}),
      Map.entry("woodenpickaxe", new int[] {2, 2}),
      Map.entry("ironaxe", new int[] {3, 2}),
      Map.entry("ironpickaxe", new int[] {4, 2}),
      Map.entry("leatherhelmet", new int[] {5, 2}),
      Map.entry("leatherchestplate", new int[] {6, 2}),
      Map.entry("leatherleggings", new int[] {7, 2}),
      Map.entry("leatherboots", new int[] {0, 3}),
      Map.entry("ironhelmet", new int[] {1, 3}),
      Map.entry("ironchestplate", new int[] {2, 3}),
      Map.entry("ironleggings", new int[] {3, 3}),
      Map.entry("ironboots", new int[] {4, 3}),
      Map.entry("fishingrod", new int[] {5, 3}),
      Map.entry("musicdiscwait", new int[] {6, 3}),
      Map.entry("skullpotterysherd", new int[] {7, 3}),
      Map.entry("prizepotterysherd", new int[] {0, 4}),
      Map.entry("flowpotterysherd", new int[] {1, 4}),
      Map.entry("minerpotterysherd", new int[] {2, 4}),
      Map.entry("playerhead", new int[] {3, 4}));

  private static volatile long biteUntil = 0L;
  private static volatile boolean inventoryFull = false;
  private static volatile long vanishUntil = 0L;
  private static volatile List<String> vanishNames = List.of();

  private static final long BITE_MS = 450L;
  private static final long VANISH_MS = 12_000L;

  /** Lytter på tegningen af spillet og lægger effekterne ovenpå. */
  public static final class Overlay {
    @Subscribe
    public void onRender(GameRenderEvent event) {
      if (event.phase() != Phase.POST) return;
      try {
        draw(event.context().canvas());
      } catch (RuntimeException ignored) {
        // en effekt må aldrig vælte spillet
      }
    }
  }

  private Effects() {}

  private static dk.nydt.mecraftplus.core.config.WidgetsSubConfiguration settings() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null || !addon.configuration().enabled().get()) return null;
    return addon.configuration().widgets();
  }

  /** Der er bid. */
  public static void onBite() {
    var s = settings();
    if (s != null && s.biteFlash().get()) biteUntil = System.currentTimeMillis() + BITE_MS;
  }

  /** Inventory er fuldt (ingen ledige pladser). */
  public static void setInventoryFull(boolean full) {
    inventoryFull = full;
  }

  /** En særlig fangst: pop-up med genstandens ikon og en lyd. */
  public static void onSpecial(String name, int count) {
    var s = settings();
    if (s == null) return;
    if (dk.nydt.mecraftplus.core.MeCraftPlusAddon.instance.configuration().messages().showSpecialCatch()) {
      Icon icon = iconFor(name);
      String text = (count > 1 ? count + "x " : "") + displayName(name);
      Laby.labyAPI().minecraft().executeNextTick(() -> Notifier.show(icon, "Særlig fangst: " + text, 6000L));
    }
    if (s.specialSound().get()) {
      Laby.labyAPI().minecraft().executeNextTick(() -> Laby.labyAPI().minecraft().sounds()
          .playSound(ResourceLocation.create("minecraft", "entity.player.levelup"), 0.6f, 1.0f));
    }
  }

  /** Vanish Checkerens mulige vanished vises som en liste på skærmen i nogle sekunder. */
  public static void showVanish(List<String> names) {
    var addon = MeCraftPlusAddon.instance;
    if (addon == null || !addon.configuration().vanish().showList().get()) return;
    vanishNames = List.copyOf(names);
    vanishUntil = names.isEmpty() ? 0L : System.currentTimeMillis() + VANISH_MS;
  }

  private static String displayName(String name) {
    return name.equalsIgnoreCase("Music Disc Wait") ? "Diamond Polet" : name;
  }

  private static Icon iconFor(String name) {
    int[] cell = ICONS.get(name.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", ""));
    if (cell == null) return dk.nydt.mecraftplus.core.Icons.glyph(6, 5);
    return Icon.sprite(ResourceLocation.create("mecraftplus", "textures/drop.png"), cell[0] * 16, cell[1] * 16, 16, 16, 128, 128);
  }

  private static void draw(ScreenCanvas canvas) {
    var s = settings();
    if (s == null) return;
    long now = System.currentTimeMillis();
    var window = Laby.labyAPI().minecraft().minecraftWindow();
    float width = window.getScaledWidth();
    float height = window.getScaledHeight();
    RenderPipeline pipeline = Laby.labyAPI().renderPipeline();

    if (now < biteUntil) {
      float fade = (biteUntil - now) / (float) BITE_MS;
      int color = ((int) (230 * fade) << 24) | 0xFFFF55;
      float cx = width / 2f, cy = height / 2f, half = 9f + 6f * (1f - fade), t = 2f;
      canvas.submitRelativeRect(cx - half, cy - half, (cx + half) - (cx - half), (cy - half + t) - (cy - half), color);
      canvas.submitRelativeRect(cx - half, cy + half - t, (cx + half) - (cx - half), (cy + half) - (cy + half - t), color);
      canvas.submitRelativeRect(cx - half, cy - half, (cx - half + t) - (cx - half), (cy + half) - (cy - half), color);
      canvas.submitRelativeRect(cx + half - t, cy - half, (cx + half) - (cx + half - t), (cy + half) - (cy - half), color);
    }

    if (inventoryFull && s.fullBorder().get()
        && dk.nydt.mecraftplus.core.autofish.AutoFishStats.sessionActive()) {
      float pulse = 0.5f + 0.5f * (float) Math.sin(now / 250.0);
      int color = ((int) (70 + 110 * pulse) << 24) | 0xFF2222;
      float t = 4f;
      canvas.submitRelativeRect(0, 0, (width) - (0), (t) - (0), color);
      canvas.submitRelativeRect(0, height - t, (width) - (0), (height) - (height - t), color);
      canvas.submitRelativeRect(0, 0, (t) - (0), (height) - (0), color);
      canvas.submitRelativeRect(width - t, 0, (width) - (width - t), (height) - (0), color);
    }

    if (now < vanishUntil && !vanishNames.isEmpty()) {
      float x = 6f, y = 40f;
      float lines = vanishNames.size() + 1;
      float boxW = 110f;
      for (String name : vanishNames) boxW = Math.max(boxW, pipeline.componentRenderer().width(Component.text(name)) + 12f);
      canvas.submitRelativeRect(x - 3f, y - 3f, (x + boxW) - (x - 3f), (y + lines * 11f + 3f) - (y - 3f), 0x90000000);
      text(canvas, Component.text("Mulig vanish", NamedTextColor.GOLD), x, y);
      float yy = y + 11f;
      for (String name : vanishNames) {
        text(canvas, Component.text(name, NamedTextColor.YELLOW), x + 4f, yy);
        yy += 11f;
      }
    }
  }

  private static void text(ScreenCanvas canvas, Component component, float x, float y) {
    canvas.submitComponent(component, x, y, -1, 1);
  }
}
