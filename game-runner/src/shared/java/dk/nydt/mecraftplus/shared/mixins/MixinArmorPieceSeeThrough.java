package dk.nydt.mecraftplus.shared.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import dk.nydt.mecraftplus.shared.friends.SeeThrough;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Husker, om det rustningsstykke, der tegnes nu, skal ses gennem vægge. */
@Mixin(HumanoidArmorLayer.class)
public abstract class MixinArmorPieceSeeThrough {

  @Inject(method = "renderArmorPiece", at = @At("HEAD"), require = 0)
  private void mecraftPlus$begin(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack,
      EquipmentSlot slot, int light, HumanoidRenderState state, CallbackInfo ci) {
    SeeThrough.armor = SeeThrough.applies(state);
  }

  @Inject(method = "renderArmorPiece", at = @At("RETURN"), require = 0)
  private void mecraftPlus$end(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack,
      EquipmentSlot slot, int light, HumanoidRenderState state, CallbackInfo ci) {
    SeeThrough.armor = false;
  }
}
