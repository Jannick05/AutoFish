package dk.nydt.mecraftplus.v1_21_11.mixins;

import dk.nydt.mecraftplus.v1_21_11.colors.InventoryTint;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fortæller farvelageret, at et item med inventory-farve tegnes nu. */
@Mixin(ItemStackRenderState.class)
public abstract class MixinItemStackRenderState {

  @Inject(method = "submit", at = @At("HEAD"))
  private void autoFish$begin(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay,
      int outline, CallbackInfo ci) {
    InventoryTint.begin((ItemStackRenderState) (Object) this);
  }

  @Inject(method = "submit", at = @At("RETURN"))
  private void autoFish$end(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay,
      int outline, CallbackInfo ci) {
    InventoryTint.end();
  }
}
