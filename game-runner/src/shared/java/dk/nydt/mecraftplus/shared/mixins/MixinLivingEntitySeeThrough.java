package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.shared.friends.SeeThrough;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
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
    // Usynlige spillere forbliver usynlige.
    if (visible && SeeThrough.applies(state)) {
      cir.setReturnValue(RenderTypes.textSeeThrough(((LivingEntityRenderer) (Object) this).getTextureLocation(state)));
    }
  }
}
