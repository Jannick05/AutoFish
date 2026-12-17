package dk.nydt.mecraftplus.shared.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import dk.nydt.mecraftplus.shared.friends.SeeThrough;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Husker, om tingen i hånden, der tegnes nu, skal ses gennem vægge. */
@Mixin(ItemInHandLayer.class)
public abstract class MixinHandSeeThrough {

  @Inject(method = "submitArmWithItem", at = @At("HEAD"), require = 0)
  private void mecraftPlus$begin(ArmedEntityRenderState state, ItemStackRenderState itemState, ItemStack stack,
      HumanoidArm arm, PoseStack poseStack, SubmitNodeCollector collector, int light, CallbackInfo ci) {
    SeeThrough.hand = SeeThrough.applies(state);
  }

  @Inject(method = "submitArmWithItem", at = @At("RETURN"), require = 0)
  private void mecraftPlus$end(ArmedEntityRenderState state, ItemStackRenderState itemState, ItemStack stack,
      HumanoidArm arm, PoseStack poseStack, SubmitNodeCollector collector, int light, CallbackInfo ci) {
    SeeThrough.hand = false;
  }
}
