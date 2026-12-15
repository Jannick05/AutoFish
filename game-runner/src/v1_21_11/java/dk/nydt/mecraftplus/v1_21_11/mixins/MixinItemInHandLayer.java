package dk.nydt.mecraftplus.v1_21_11.mixins;

import dk.nydt.mecraftplus.v1_21_11.colors.SwordColorizer;

import com.mojang.blaze3d.vertex.PoseStack;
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

/** Fortæller farvelageret, hvilket holdt item der tegnes lige nu. */
@Mixin(ItemInHandLayer.class)
public abstract class MixinItemInHandLayer {

  @Inject(method = "submitArmWithItem", at = @At("HEAD"))
  private void autoFish$begin(ArmedEntityRenderState state, ItemStackRenderState itemState, ItemStack stack,
      HumanoidArm arm, PoseStack poseStack, SubmitNodeCollector collector, int light, CallbackInfo ci) {
    SwordColorizer.begin(state, stack);
  }

  @Inject(method = "submitArmWithItem", at = @At("RETURN"))
  private void autoFish$end(ArmedEntityRenderState state, ItemStackRenderState itemState, ItemStack stack,
      HumanoidArm arm, PoseStack poseStack, SubmitNodeCollector collector, int light, CallbackInfo ci) {
    SwordColorizer.end();
  }
}
