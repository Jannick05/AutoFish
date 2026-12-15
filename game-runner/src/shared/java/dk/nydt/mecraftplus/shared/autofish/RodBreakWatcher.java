package dk.nydt.mecraftplus.shared.autofish;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.Notifier;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Opdager at en fiskestang går i stykker: en næsten opbrugt stang i hotbaren er væk,
 * og der er blevet færre stænger i alt, uden at en menu er åben.
 */
public final class RodBreakWatcher {
  /** Så meget holdbarhed kan et enkelt træk højst koste (krog i et dyr eller et item). */
  private static final int MAX_DAMAGE_PER_USE = 5;

  private static final boolean[] nearlyBroken = new boolean[9];
  private static int lastRodCount = 0;
  private static Player lastPlayer = null;

  private RodBreakWatcher() {}

  /** Kaldes hvert tick. */
  public static void tick(Minecraft minecraft) {
    Player player = minecraft.player;
    if (player == null) {
      lastPlayer = null;
      return;
    }
    Inventory inventory = player.getInventory();
    int count = countRods(inventory);
    dk.nydt.mecraftplus.core.autofish.AutoFishStats.setRodsLeft(countNormalRods(inventory));
    boolean comparable = player == lastPlayer && !net.labymod.api.Laby.labyAPI().minecraft().minecraftWindow().isScreenOpened();
    if (comparable && count < lastRodCount) {
      for (int slot = 0; slot < 9; slot++) {
        if (nearlyBroken[slot] && inventory.getItem(slot).isEmpty()) {
          notifyBroken(countNormalRods(inventory));
          break;
        }
      }
    }
    for (int slot = 0; slot < 9; slot++) {
      ItemStack stack = inventory.getItem(slot);
      nearlyBroken[slot] = stack.is(Items.FISHING_ROD)
          && stack.getMaxDamage() - stack.getDamageValue() <= MAX_DAMAGE_PER_USE;
    }
    lastRodCount = count;
    lastPlayer = player;
  }

  private static int countRods(Inventory inventory) {
    int count = 0;
    for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
      if (inventory.getItem(slot).is(Items.FISHING_ROD)) count++;
    }
    return count;
  }

  /** Stænger uden Lure 3: dem, der kan hales ind med. */
  private static int countNormalRods(Inventory inventory) {
    int count = 0;
    for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
      ItemStack stack = inventory.getItem(slot);
      if (stack.is(Items.FISHING_ROD) && !AutoFishController.isLureRod(stack)) count++;
    }
    return count;
  }

  private static void notifyBroken(int remaining) {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null || !addon.configuration().enabled().get()
        || !addon.configuration().messages().showRodBreak()) return;
    Notifier.show(Icons.rodBreak(), "En fiskestang gik i stykker. " + remaining + (remaining == 1 ? " stang" : " stænger") + " tilbage.");
  }
}
