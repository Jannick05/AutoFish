package dk.nydt.mecraftplus.shared.autofish;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.Notifier;
import dk.nydt.mecraftplus.core.autofish.AutoFishStats;
import dk.nydt.mecraftplus.core.autofish.AutoFishTimings;
import dk.nydt.mecraftplus.core.stats.CatchStats;

import net.labymod.api.Laby;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Hiver stangen ind, når en fisk har bidt, og kaster igen efter et interval.
 * Reaktionstiden er pausen før indhaling (maks 500 ms). Intervalet er pausen før næste kast.
 */
public final class AutoFishController {
  private static final long BITE_DEBOUNCE_MS = 500L;
  private static long lastBiteAt = 0L;

  private AutoFishController() {}

  /** Logger altid (bruges til vigtige hændelser). */
  public static void logAlways(String message) {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon != null) {
      addon.logger().info("[AutoFish] " + message);
    } else {
      System.out.println("[AutoFish] (addon-instans mangler) " + message);
    }
  }

  private static String lastMessage = null;
  private static long lastMessageAt = 0L;

  // Serverens beskeder: "Fangst: Cod (+10 XP)" og for særlige fangster flere linjer:
  // "SÆRLIG FANGST", "Du fangede: 32x Wheat", "XP: +100".
  private static final Pattern NORMAL_CATCH =
      Pattern.compile("^Fangst:\\s*(.+?)\\s*(?:\\(\\+(\\d+)\\s*XP\\))?$", Pattern.CASE_INSENSITIVE);
  private static final Pattern SPECIAL_ITEM =
      Pattern.compile("^Du fangede:\\s*(?:(\\d+)x\\s+)?(.+)$", Pattern.CASE_INSENSITIVE);
  private static final Pattern SPECIAL_XP = Pattern.compile("^XP:\\s*\\+?(\\d+)$", Pattern.CASE_INSENSITIVE);
  /** Så længe venter vi på resten af en særlig fangst, efter at overskriften er set. */
  private static final long SPECIAL_WINDOW_MS = 5_000L;
  private static long specialSeenAt = 0L;
  private static String specialName = null;

  /** Kaldes for hver systembesked fra serveren. Tæller og gemmer fangster. */
  public static void onServerMessage(String text) {
    if (text == null) return;
    long nowMs = System.currentTimeMillis();
    if (text.equals(lastMessage) && nowMs - lastMessageAt < 400L) {
      return;
    }
    lastMessage = text;
    lastMessageAt = nowMs;
    for (String line : text.split("\\R")) {
      handleLine(line.trim(), nowMs);
    }
  }

  private static void handleLine(String line, long nowMs) {
    if (line.isEmpty()) return;
    if (line.equalsIgnoreCase("SÆRLIG FANGST")) {
      AutoFishStats.addCatch();
      AutoFishStats.addSpecial();
      VanillaCatchWatcher.onChatCatch();
      specialSeenAt = nowMs;
      specialName = null;
      return;
    }
    boolean waiting = specialSeenAt != 0L && nowMs - specialSeenAt < SPECIAL_WINDOW_MS;
    Matcher normal = NORMAL_CATCH.matcher(line);
    if (line.regionMatches(true, 0, "Fangst:", 0, 7) && normal.matches()) {
      AutoFishStats.addCatch();
      VanillaCatchWatcher.onChatCatch();
      int xp = normal.group(2) == null ? 0 : Integer.parseInt(normal.group(2));
      CatchStats.record(CatchStats.Kind.NORMAL, normal.group(1), 1, xp);
      AutoDrop.onCatch(normal.group(1), 1);
      return;
    }
    if (!waiting) return;
    Matcher item = SPECIAL_ITEM.matcher(line);
    if (item.matches()) {
      int count = item.group(1) == null ? 1 : Integer.parseInt(item.group(1));
      specialName = item.group(2).trim();
      CatchStats.record(CatchStats.Kind.SPECIAL, specialName, count, 0);
      AutoDrop.onCatch(specialName, count);
      dk.nydt.mecraftplus.core.effects.Effects.onSpecial(specialName, count);
      return;
    }
    Matcher xp = SPECIAL_XP.matcher(line);
    if (xp.matches()) {
      if (specialName != null) CatchStats.addXp(CatchStats.Kind.SPECIAL, specialName, Integer.parseInt(xp.group(1)));
      specialSeenAt = 0L;
      specialName = null;
    }
  }

  public static boolean isEnabled() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    return addon != null && addon.configuration().enabled().get()
        && addon.configuration().autofishEnabled().get();
  }

  /** Kaldes, når en fisk har bidt. */
  public static void onBite(Minecraft minecraft) {
    dk.nydt.mecraftplus.core.effects.Effects.onBite();
    if (!isEnabled()) {
      return;
    }
    long now = System.currentTimeMillis();
    if (now - lastBiteAt < BITE_DEBOUNCE_MS) {
      return;
    }
    Player player = minecraft.player;
    if (player == null || minecraft.gameMode == null || player.fishing == null) {
      return;
    }
    if (!player.getMainHandItem().is(Items.FISHING_ROD)) {
      return;
    }
    if (shouldStopNoNormalRod(minecraft)) return;
    lastBiteAt = now;
    MeCraftPlusAddon cfgAddon = MeCraftPlusAddon.instance;
    int missPercent = cfgAddon == null ? 0 : cfgAddon.configuration().missChancePercent().get();
    if (missPercent > 0 && java.util.concurrent.ThreadLocalRandom.current().nextInt(100) < missPercent) {
      AutoFishStats.addMiss();
      return;
    }
    AutoFishTimings.onBite();
    long reactionMs = reactionDelayMs();

    if (reactionMs <= 0L) {
      minecraft.execute(() -> reel(minecraft));
    } else {
      Laby.labyAPI().taskExecutor().getScheduledPool().schedule(
          () -> minecraft.execute(() -> reel(minecraft)),
          reactionMs,
          TimeUnit.MILLISECONDS
      );
    }
  }

  // --- Stangskift: kast med lure-stang, skift til normal efter kast, hal ind med normal,
  // --- skift tilbage til lure efter fangst og kast igen.
  private static int lureSlot = -1;
  private static int normalSlot = -1;
  private static boolean onNormal = false;

  private static boolean splitRods() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    return addon != null && addon.configuration().useSplitRods().get();
  }

  /** Kaldes når din egen fiskekrog er kastet (uanset om du eller addonet kastede). */
  public static void onOwnHookCast(Minecraft minecraft) {
    AutoFishTimings.onCast();
    if (!isEnabled() || !splitRods()) return;
    Player player = minecraft.player;
    if (player == null) return;
    int current = selectedSlot();
    if (!isLureRod(player.getInventory().getItem(current))) {
      return;
    }
    if (current != normalSlot || lureSlot < 0) {
      lureSlot = current;
    }
    long switchMs = switchDelayMs();
    Laby.labyAPI().taskExecutor().getScheduledPool().schedule(
        () -> minecraft.execute(() -> switchToNormalAfterCast(minecraft, current)),
        switchMs,
        TimeUnit.MILLISECONDS
    );
  }

  private static void switchToNormalAfterCast(Minecraft minecraft, int castSlot) {
    Player player = minecraft.player;
    if (player == null || player.fishing == null) {
      return;
    }
    Inventory inventory = player.getInventory();
    if (selectedSlot() != castSlot) {
      return;
    }
    int other = findOtherRod(inventory, castSlot);
    if (other < 0) {
      return;
    }
    lureSlot = castSlot;
    normalSlot = other;
    onNormal = true;
    selectSlot(minecraft, inventory, other);
    AutoFishTimings.onSwitchToNormal();
  }

  private static long lureWarnedAt = 0L;

  /** True, hvis klikket ville hale ind med en Lure 3-stang, og det er spærret. */
  public static boolean blockLureReel(Player player, ItemStack stack) {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null || player.fishing == null || !addon.configuration().enabled().get()
        || !addon.configuration().autofish().lockLureReel().get() || !isLureRod(stack)) {
      return false;
    }
    long now = System.currentTimeMillis();
    if (now - lureWarnedAt > 3_000L && addon.configuration().messages().showLureBlocked()) {
      lureWarnedAt = now;
      Notifier.show(Icons.noRod(), "Du kan ikke hale ind med en Lure 3-stang. Skift til en anden stang.", 3000L);
    }
    return true;
  }

  private static void reel(Minecraft minecraft) {
    Player player = minecraft.player;
    if (player == null || minecraft.gameMode == null || player.fishing == null) {
      return;
    }
    if (!player.getMainHandItem().is(Items.FISHING_ROD)) {
      return;
    }
    Inventory inventory = player.getInventory();
    // Bid før skiftet efter kast er sket: skift nu, så den normale stang bruges til indhaling.
    if (splitRods() && isLureRod(inventory.getItem(selectedSlot()))) {
      int current = selectedSlot();
      int other = findOtherRod(inventory, current);
      if (other >= 0) {
        lureSlot = current;
        normalSlot = other;
        onNormal = true;
        selectSlot(minecraft, inventory, other);
        AutoFishTimings.onSwitchToNormal();
      }
    }
    AutoFishTimings.onReel();
    minecraft.gameMode.useItem(player, InteractionHand.MAIN_HAND);
    Laby.labyAPI().minecraft().clientPlayer().swingArm(net.labymod.api.client.entity.LivingEntity.Hand.MAIN_HAND);
    if (splitRods() && onNormal && lureSlot >= 0) {
      // fangst -> vent x -> skift til lure -> vent z -> kast
      long switchMs = switchDelayMs();
      Laby.labyAPI().taskExecutor().getScheduledPool().schedule(
          () -> minecraft.execute(() -> switchBackToLure(minecraft)),
          switchMs,
          TimeUnit.MILLISECONDS
      );
    } else {
      Laby.labyAPI().taskExecutor().getScheduledPool().schedule(
          () -> minecraft.execute(() -> recast(minecraft)),
          recastDelayMs(),
          TimeUnit.MILLISECONDS
      );
    }
  }

  private static void switchBackToLure(Minecraft minecraft) {
    Player player = minecraft.player;
    if (player == null) return;
    selectSlot(minecraft, player.getInventory(), lureSlot);
    AutoFishTimings.onSwitchToLure();
    onNormal = false;
    Laby.labyAPI().taskExecutor().getScheduledPool().schedule(
        () -> minecraft.execute(() -> recast(minecraft)),
        recastDelayMs(),
        TimeUnit.MILLISECONDS
    );
  }

  private static void recast(Minecraft minecraft) {
    Player player = minecraft.player;
    if (player == null || minecraft.gameMode == null) return;
    if (shouldStopNoNormalRod(minecraft)) return;
    if (isEnabled() && player.getMainHandItem().is(Items.FISHING_ROD) && player.fishing == null) {
      AutoFishTimings.onRecast();
      minecraft.gameMode.useItem(player, InteractionHand.MAIN_HAND);
      Laby.labyAPI().minecraft().clientPlayer().swingArm(net.labymod.api.client.entity.LivingEntity.Hand.MAIN_HAND);
    }
  }

  /** En tilfældig ventetid mellem de to værdier, begge medregnet. Rækkefølgen er ligegyldig. */
  private static long randomBetween(int a, int b) {
    return java.util.concurrent.ThreadLocalRandom.current().nextLong(Math.min(a, b), Math.max(a, b) + 1L);
  }

  private static long reactionDelayMs() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null) return 0L;
    return randomBetween(addon.configuration().reactionMinMs().get(), addon.configuration().reactionMaxMs().get());
  }

  private static long switchDelayMs() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null) return 1000L;
    return randomBetween(addon.configuration().switchMinMs().get(), addon.configuration().switchMaxMs().get());
  }

  private static long recastDelayMs() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null) return 1000L;
    return randomBetween(addon.configuration().recastMinMs().get(), addon.configuration().recastMaxMs().get());
  }

  /** Valgt hotbar-slot. Via LabyMods API, så det virker i alle versioner. */
  private static int selectedSlot() {
    return Laby.labyAPI().minecraft().clientPlayer().inventory().getSelectedIndex();
  }

  /** Vælger hotbar-slot lokalt og fortæller serveren om skiftet. */
  private static void selectSlot(Minecraft minecraft, Inventory inventory, int slot) {
    Laby.labyAPI().minecraft().clientPlayer().inventory().setSelectedIndex(slot);
    if (minecraft.getConnection() != null) {
      minecraft.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
    }
  }

  private static boolean noRodWarned = false;

  /** True hvis AutoFish skal stoppe, fordi der ikke er flere normale stænger i hotbaren. */
  private static boolean shouldStopNoNormalRod(Minecraft minecraft) {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    Player player = minecraft.player;
    if (addon == null || player == null || !splitRods()
        || !addon.configuration().stopWithoutNormalRod().get()) {
      return false;
    }
    Inventory inventory = player.getInventory();
    for (int slot = 0; slot < 9; slot++) {
      ItemStack stack = inventory.getItem(slot);
      if (isNormalRod(stack)) {
        noRodWarned = false;
        return false;
      }
    }
    if (!noRodWarned) {
      noRodWarned = true;
      if (addon.configuration().messages().showNoNormalRod()) {
        minecraft.execute(() -> Notifier.show(Icons.noRod(), "AutoFish stopper: ingen normale fiskestænger i hotbaren."));
      }
    }
    return true;
  }

  /** Lure-stang = fiskestang med Lure 3 eller højere. */
  static boolean isLureRod(ItemStack stack) {
    if (!stack.is(Items.FISHING_ROD)) return false;
    return lureLevel(stack) >= 3;
  }

  /** Normal stang = alle fiskestænger undtagen lure 3. */
  private static boolean isNormalRod(ItemStack stack) {
    return stack.is(Items.FISHING_ROD) && !isLureRod(stack);
  }

  /** Lure-niveau via LabyMods item-API, så det virker i alle Minecraft-versioner. */
  private static int lureLevel(ItemStack stack) {
    try {
      return ((net.labymod.api.client.world.item.ItemStack) (Object) stack)
          .getEnchantmentLevel(net.labymod.api.client.resources.ResourceLocation.create("minecraft", "lure"));
    } catch (RuntimeException | LinkageError e) {
      return 0;
    }
  }

  /** Finder en normal stang (alle andre end lure 3) i hotbaren, bortset fra den valgte slot. */
  private static int findOtherRod(Inventory inventory, int current) {
    for (int slot = 0; slot < 9; slot++) {
      if (slot == current) continue;
      if (isNormalRod(inventory.getItem(slot))) return slot;
    }
    return -1;
  }
}
