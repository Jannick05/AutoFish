package dk.nydt.mecraftplus.v1_21_11.mixins;

import dk.nydt.mecraftplus.v1_21_11.colors.ArmorColorizer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fortæller farvelageret, hvilket stykke rustning der tegnes lige nu. */
@Mixin(HumanoidArmorLayer.class)
public abstract class MixinHumanoidArmorLayer {

  @Inject(method = "renderArmorPiece", at = @At("HEAD"))
  private void autoFish$begin(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack,
      EquipmentSlot slot, int light, HumanoidRenderState state, CallbackInfo ci) {
    ArmorColorizer.begin(state, stack);
  }

  @Inject(method = "renderArmorPiece", at = @At("RETURN"))
  private void autoFish$end(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack,
      EquipmentSlot slot, int light, HumanoidRenderState state, CallbackInfo ci) {
    ArmorColorizer.end();
  }
}
