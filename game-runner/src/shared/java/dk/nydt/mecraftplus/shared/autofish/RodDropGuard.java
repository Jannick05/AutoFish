package dk.nydt.mecraftplus.shared.autofish;

import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.Notifier;
import dk.nydt.mecraftplus.core.autofish.AutoFishStats;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Kræver, at man bekræfter, før en fiskestang smides under en fiskesession. */
public final class RodDropGuard {
  private static final long CONFIRM_WINDOW_MS = 3_000L;

  private static long warnedAt = 0L;
  private static boolean keyRepeating = false;

  private RodDropGuard() {}

  /** Sættes af tastatur-mixin'en: true, når den seneste tastehændelse var en holdt tast. */
  public static void setKeyRepeating(boolean repeating) {
    keyRepeating = repeating;
  }

  /** True, hvis droppet skal stoppes. */
  public static boolean block(ItemStack stack) {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null || !addon.configuration().enabled().get()
        || !AutoFishStats.sessionActive() || !stack.is(Items.FISHING_ROD)) {
      return false;
    }
    // En tast, der bare holdes nede, må ikke tælle som bekræftelse.
    if (keyRepeating) return true;
    long now = System.currentTimeMillis();
    if (now - warnedAt <= CONFIRM_WINDOW_MS) {
      warnedAt = 0L;
      return false;
    }
    warnedAt = now;
    if (addon.configuration().messages().showRodDropConfirm()) {
      Notifier.show(Icons.noRod(), "Gør det igen for at smide fiskestangen.", CONFIRM_WINDOW_MS);
    }
    return true;
  }
}
