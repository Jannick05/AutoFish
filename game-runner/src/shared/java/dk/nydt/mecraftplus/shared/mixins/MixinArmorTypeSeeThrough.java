package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.shared.friends.SeeThrough;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Bytter rustningens tegnemåde ud med en uden dybdetest, når stykket skal ses gennem vægge. */
@Mixin(EquipmentLayerRenderer.class)
public abstract class MixinArmorTypeSeeThrough {

  @Redirect(method = "renderLayers", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;armorCutoutNoCull(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"))
  private RenderType mecraftPlus$armorType(Identifier texture) {
    return SeeThrough.armor ? RenderTypes.textSeeThrough(texture) : RenderTypes.armorCutoutNoCull(texture);
  }
}
