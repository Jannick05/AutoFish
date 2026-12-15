package dk.nydt.mecraftplus.core.autofish;

import dk.nydt.mecraftplus.core.Icons;
import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.Notifier;
import net.labymod.api.Laby;

/** Viser en notifikation, når AutoFish tændes/slukkes med tasten (ikke når det sker i menuen). */
public class ToggleNotifier {
  public ToggleNotifier(MeCraftPlusAddon addon) {
    addon.configuration().autofishEnabled().addChangeListener((property, oldValue, newValue) -> {
      if (Laby.labyAPI().minecraft().minecraftWindow().isScreenOpened()) return;
      if (!addon.configuration().enabled().get() || !addon.configuration().messages().showAutoFishToggled()) return;
      Notifier.show(Icons.autoFish(), newValue ? "AutoFish er tændt" : "AutoFish er slukket", 2000L);
    });
  }
}
