package dk.nydt.mecraftplus.shared.autofish;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import net.labymod.api.Laby;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Smider automatisk de fangster, man har slået til, kort efter at de er fanget. */
public final class AutoDrop {
  private static final int MAX_ATTEMPTS = 3;

  private AutoDrop() {}

  /** Kaldes, når en fangst er set i chatten. Navn som serveren skriver det, fx "Wheat Seeds". */
  public static void onCatch(String name, int count) {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null || !addon.configuration().enabled().get()) return;
    if (!addon.configuration().drop().shouldDrop(name)) return;
    int min = addon.configuration().drop().delayMinMs().get();
    int max = addon.configuration().drop().delayMaxMs().get();
    schedule(name, Math.max(1, count), 1, ThreadLocalRandom.current().nextLong(Math.min(min, max), Math.max(min, max) + 1L));
  }

  private static void schedule(String name, int remaining, int attempt, long delayMs) {
    Minecraft minecraft = Minecraft.getInstance();
    Laby.labyAPI().taskExecutor().getScheduledPool().schedule(
        () -> minecraft.execute(() -> drop(minecraft, name, remaining, attempt)),
        delayMs,
        TimeUnit.MILLISECONDS
    );
  }

  /** "Wheat Seeds" -> "wheat_seeds", Minecrafts eget id. */
  private static String itemId(String name) {
    return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 _]", "").trim().replace(' ', '_');
  }

  private static void drop(Minecraft minecraft, String name, int remaining, int attempt) {
    Player player = minecraft.player;
    if (player == null || minecraft.gameMode == null) return;
    // Chat og pausemenu (også når vinduet har mistet fokus) er ikke i vejen. Kun når et inventar,
    // en kiste eller lignende er åben, venter vi, så vi ikke blander os i det, du laver.
    if (player.containerMenu != player.inventoryMenu) {
      if (attempt < MAX_ATTEMPTS) schedule(name, remaining, attempt + 1, ThreadLocalRandom.current().nextLong(600L, 1401L));
      return;
    }
    String id = itemId(name);
    AbstractContainerMenu menu = player.inventoryMenu;
    int wanted = remaining;
    // Hovedinventar (9-35) og hotbar (36-44).
    for (int index = 9; index <= 44 && remaining > 0; index++) {
      ItemStack stack = menu.getSlot(index).getItem();
      if (stack.isEmpty() || !isCatch(stack, id)) continue;
      int count = stack.getCount();
      if (count <= remaining) {
        // Hele stakken (knap 1).
        minecraft.gameMode.handleInventoryMouseClick(menu.containerId, index, 1, ClickType.THROW, player);
        remaining -= count;
      } else {
        // Kun så mange, som blev fanget: ét stk. ad gangen (knap 0).
        while (remaining > 0 && count > 0) {
          minecraft.gameMode.handleInventoryMouseClick(menu.containerId, index, 0, ClickType.THROW, player);
          remaining--;
          count--;
        }
      }
    }
    AutoFishController.logAlways("Auto-drop: " + id + " forsøg " + attempt + ": ville smide " + wanted + ", mangler " + remaining);
    if (remaining > 0) {
      StringBuilder ids = new StringBuilder();
      for (int index = 9; index <= 44; index++) {
        ItemStack stack = menu.getSlot(index).getItem();
        if (!stack.isEmpty()) ids.append(itemPath(stack)).append("x").append(stack.getCount()).append(" ");
      }
      AutoFishController.logAlways("Auto-drop: fandt ikke " + id + " i inventaret: " + ids);
    }
    // Genstanden er måske ikke landet i inventaret endnu: prøv igen lidt senere.
    if (remaining > 0 && attempt < MAX_ATTEMPTS) schedule(name, remaining, attempt + 1, ThreadLocalRandom.current().nextLong(600L, 1401L));
  }

  /** Bliver denne genstand smidt af Auto-drop (og skal den markeres i inventory)? */
  public static boolean wouldDrop(ItemStack stack) {
    if (stack == null || stack.isEmpty()) return false;
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null || !addon.configuration().enabled().get()) return false;
    var drop = addon.configuration().drop();
    if (!drop.enabled().get() || !drop.markSlots().get()) return false;
    String id = itemPath(stack);
    return drop.shouldDrop(id.replace('_', ' ')) && isCatch(stack, id);
  }

  /** Genstandens id uden "minecraft:", via LabyMods API, så det virker i alle versioner. */
  private static String itemPath(ItemStack stack) {
    return ((net.labymod.api.client.world.item.ItemStack) (Object) stack).getAsItem().getIdentifier().getPath();
  }

  /** Det rigtige id. Fiskestænger med enchants (dine egne) røres aldrig. */
  private static boolean isCatch(ItemStack stack, String id) {
    if (!itemPath(stack).equals(id)) return false;
    if (stack.is(Items.FISHING_ROD)) {
      // Dine egne stænger (med enchants, fx Lure) røres aldrig.
      return ((net.labymod.api.client.world.item.ItemStack) (Object) stack).getEnchantmentEntries().isEmpty();
    }
    return true;
  }
}
