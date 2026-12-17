package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.core.poi.PoiShare;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tegner hele modellen af en ven med addonet uden dybdetest, så den ses gennem vægge.
 * Bruger tekstens gennemsigtige tegnemåde med spillerens skin. Rustning og ting i hånden tegnes normalt.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class MixinLivingEntitySeeThrough {

  @SuppressWarnings({"unchecked", "rawtypes"})
  @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
  private void mecraftPlus$seeThrough(LivingEntityRenderState state, boolean visible, boolean translucent,
      boolean glowing, CallbackInfoReturnable<RenderType> cir) {
    Minecraft minecraft = Minecraft.getInstance();
    // Usynlige spillere forbliver usynlige.
    if (!visible || minecraft.level == null || !(state instanceof AvatarRenderState avatar)) return;
    if (minecraft.level.getEntity(avatar.id) instanceof Player player && player != minecraft.player
        && PoiShare.seesThrough(player.getUUID())
        // Uden en væg imellem tegnes spilleren normalt; ellers males baggrunden hen over modellen.
        && minecraft.player != null && !minecraft.player.hasLineOfSight(player)) {
      cir.setReturnValue(RenderTypes.textSeeThrough(((LivingEntityRenderer) (Object) this).getTextureLocation(state)));
    }
  }
}
