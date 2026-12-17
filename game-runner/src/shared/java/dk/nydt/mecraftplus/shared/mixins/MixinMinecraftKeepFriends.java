package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.core.poi.PoiShare;
import net.labymod.api.util.time.TimeUtil;
import net.labymod.core.client.render.culling.CullTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * LabyMods Entity Culling skjuler spillere, der ikke har været synlige i 2 sekunder.
 * Venner, der skal ses gennem vægge, markeres derfor som synlige hvert tick.
 */
@Mixin(Minecraft.class)
public abstract class MixinMinecraftKeepFriends {

  @Inject(method = "tick", at = @At("TAIL"), require = 0)
  private void mecraftPlus$keepFriendsVisible(CallbackInfo ci) {
    Minecraft minecraft = (Minecraft) (Object) this;
    if (minecraft.level == null || minecraft.player == null) return;
    long now = TimeUtil.getCurrentTimeMillis();
    for (Player player : minecraft.level.players()) {
      if (player != minecraft.player && (Object) player instanceof CullTarget target
          && (PoiShare.seesThrough(player.getUUID(), minecraft.player.distanceTo(player))
              || PoiShare.esp(player.getUUID(), minecraft.player.distanceTo(player)))) {
        target.labyclient$setCullingResult(true, now);
      }
    }
  }
}
