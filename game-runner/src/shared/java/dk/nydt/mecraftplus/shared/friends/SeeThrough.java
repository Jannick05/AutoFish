package dk.nydt.mecraftplus.shared.friends;

import dk.nydt.mecraftplus.core.poi.PoiShare;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.player.Player;

/** Afgør, om en spiller skal tegnes gennem vægge: kun venner med addonet. */
public final class SeeThrough {

  /** Sat, mens et rustningsstykke på sådan en ven tegnes. */
  public static boolean armor = false;
  /** Sat, mens tingen i hånden på sådan en ven tegnes. */
  public static boolean hand = false;

  private SeeThrough() {}

  public static boolean applies(Object state) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null || minecraft.player == null || !(state instanceof AvatarRenderState avatar)) {
      return false;
    }
    return minecraft.level.getEntity(avatar.id) instanceof Player player && player != minecraft.player
        && PoiShare.seesThrough(player.getUUID(), minecraft.player.distanceTo(player))
        // Uden en væg imellem tegnes spilleren normalt; ellers males baggrunden hen over modellen.
        && !minecraft.player.hasLineOfSight(player);
  }
}
