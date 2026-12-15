package dk.nydt.mecraftplus.shared.autofish;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.autofish.AutoFishStats;
import dk.nydt.mecraftplus.core.stats.CatchStats;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import net.labymod.api.Laby;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Fangster på servere, der ikke skriver dem i chatten (alt andet end MeCraft.dk): når krogen er
 * hevet ind, sammenlignes inventaret med lige før, og det nye regnes som fangsten.
 * Skriver serveren selv fangsten i chatten, bruges den i stedet, så intet tælles to gange.
 */
public final class VanillaCatchWatcher {
  /** Så længe efter indhalingen kigger vi efter nye genstande. */
  private static final long CHECK_AFTER_MS = 900L;
  /** Skriver serveren en fangst-besked inden for dette vindue, har den allerede styr på det. */
  private static final long CHAT_WINDOW_MS = 2_500L;

  private static boolean hookWas = false;
  private static Map<String, Integer> lastWithHook = new HashMap<>();
  private static volatile long lastChatCatchAt = 0L;

  private VanillaCatchWatcher() {}

  /** Kaldes, når serverens egen chat har givet en fangst. */
  public static void onChatCatch() {
    lastChatCatchAt = System.currentTimeMillis();
  }

  /** Kaldes hvert tick. */
  public static void tick(Minecraft minecraft) {
    Player player = minecraft.player;
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (player == null || addon == null || !addon.configuration().enabled().get()) {
      hookWas = false;
      return;
    }
    boolean hook = player.fishing != null;
    if (hook) {
      lastWithHook = snapshot(player);
    } else if (hookWas) {
      Map<String, Integer> before = lastWithHook;
      long reelAt = System.currentTimeMillis();
      Laby.labyAPI().taskExecutor().getScheduledPool().schedule(
          () -> minecraft.execute(() -> check(minecraft, before, reelAt)),
          CHECK_AFTER_MS,
          TimeUnit.MILLISECONDS
      );
    }
    hookWas = hook;
  }

  private static void check(Minecraft minecraft, Map<String, Integer> before, long reelAt) {
    Player player = minecraft.player;
    if (player == null) return;
    // Serveren har selv skrevet fangsten i chatten: så er den allerede talt.
    if (lastChatCatchAt >= reelAt - CHAT_WINDOW_MS) return;
    Map<String, Integer> after = snapshot(player);
    for (Map.Entry<String, Integer> entry : after.entrySet()) {
      int gained = entry.getValue() - before.getOrDefault(entry.getKey(), 0);
      if (gained <= 0) continue;
      String id = entry.getKey();
      String name = title(id);
      AutoFishStats.addCatch();
      boolean fish = id.equals("cod") || id.equals("salmon") || id.equals("pufferfish") || id.equals("tropical_fish");
      if (!fish) AutoFishStats.addSpecial();
      CatchStats.record(fish ? CatchStats.Kind.NORMAL : CatchStats.Kind.SPECIAL, name, gained, 0);
      AutoDrop.onCatch(name, gained);
    }
  }

  /** Antal pr. genstands-id i hovedinventar og hotbar. */
  private static Map<String, Integer> snapshot(Player player) {
    Map<String, Integer> counts = new HashMap<>();
    for (int slot = 0; slot < 36; slot++) {
      ItemStack stack = player.getInventory().getItem(slot);
      if (stack.isEmpty()) continue;
      String id = ((net.labymod.api.client.world.item.ItemStack) (Object) stack).getAsItem().getIdentifier().getPath();
      counts.merge(id, stack.getCount(), Integer::sum);
    }
    return counts;
  }

  /** "tropical_fish" -> "Tropical Fish". */
  private static String title(String id) {
    StringBuilder out = new StringBuilder();
    for (String word : id.toLowerCase(Locale.ROOT).split("_")) {
      if (word.isEmpty()) continue;
      if (out.length() > 0) out.append(' ');
      out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
    }
    return out.toString();
  }
}
