package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.core.poi.PoiShare;
import dk.nydt.mecraftplus.shared.friends.PrefixColor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tegner en boks, der ses gennem vægge, omkring venner med addonet. */
@Mixin(DebugRenderer.class)
public abstract class MixinFriendBox {

  @Inject(method = "emitGizmos", at = @At("TAIL"), require = 0)
  private void mecraftPlus$friendBoxes(Frustum frustum, double cameraX, double cameraY, double cameraZ,
      float partialTick, CallbackInfo ci) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null) return;
    for (Player player : minecraft.level.players()) {
      if (player == minecraft.player || player.isInvisible() || minecraft.player == null
          || !PoiShare.esp(player.getUUID(), minecraft.player.distanceTo(player))) continue;
      // Boksen flyttes hen til den udjævnede position, så den følger modellen mellem ticks.
      Gizmos.cuboid(player.getBoundingBox()
              .move(player.getPosition(partialTick).subtract(player.position())),
          GizmoStyle.stroke(PrefixColor.of(player))).setAlwaysOnTop();
    }
  }
}
