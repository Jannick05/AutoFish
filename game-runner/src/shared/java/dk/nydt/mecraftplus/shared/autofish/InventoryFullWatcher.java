package dk.nydt.mecraftplus.shared.autofish;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.Notifier;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Giver besked, når inventory er næsten fuldt, og når den sidste ledige plads bliver brugt. */
public final class InventoryFullWatcher {
  /** Mindste tid mellem to beskeder, så et item der skifter plads ikke spammer. */
  private static final long COOLDOWN_MS = 10_000L;
  /** Hotbar og de tre inventory-rækker. */
  private static final int MAIN_SLOTS = 36;

  private static Player lastPlayer = null;
  private static int lastFree = 0;
  private static long fullNotifiedAt = 0L;
  private static long almostNotifiedAt = 0L;

  private InventoryFullWatcher() {}

  /** Kaldes hvert tick. */
  public static void tick(Minecraft minecraft) {
    Player player = minecraft.player;
    if (player == null) {
      lastPlayer = null;
      dk.nydt.mecraftplus.core.effects.Effects.setInventoryFull(false);
      return;
    }
    int free = 0;
    for (int slot = 0; slot < MAIN_SLOTS; slot++) {
      if (player.getInventory().getItem(slot).isEmpty()) free++;
    }
    if (player == lastPlayer && free < lastFree) {
      notify(free);
    }
    dk.nydt.mecraftplus.core.effects.Effects.setInventoryFull(free == 0);
    lastFree = free;
    lastPlayer = player;
  }

  private static void notify(int free) {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null || !addon.configuration().enabled().get()) return;
    var messages = addon.configuration().messages();
    long now = System.currentTimeMillis();

    if (free == 0) {
      if (!messages.showInventoryFull() || now - fullNotifiedAt < COOLDOWN_MS) return;
      fullNotifiedAt = now;
      Notifier.show(Icons.inventoryFull(), "Dit inventory er fuldt.");
      return;
    }

    int limit = messages.almostFullSlots();
    // Kun i det øjeblik grænsen krydses.
    if (free > limit || lastFree <= limit
        || now - almostNotifiedAt < COOLDOWN_MS) return;
    almostNotifiedAt = now;
    Notifier.show(Icons.inventoryFull(),
        "Kun " + free + (free == 1 ? " ledig plads" : " ledige pladser") + " tilbage i dit inventory.");
  }
}
