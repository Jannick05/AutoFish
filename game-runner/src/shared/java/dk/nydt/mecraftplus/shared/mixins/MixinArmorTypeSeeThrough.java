package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.shared.friends.SeeThrough;
import dk.nydt.mecraftplus.shared.friends.SeeThroughTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Giver rustning en tegnemåde uden dybdetest, mens et stykke på en ven skal ses gennem vægge.
 * require = 0: passer indgrebet ikke, skal spillet stadig kunne starte.
 */
@Mixin(RenderTypes.class)
public abstract class MixinArmorTypeSeeThrough {

  @Inject(method = "armorCutoutNoCull", at = @At("HEAD"), cancellable = true, require = 0)
  private static void mecraftPlus$armorType(Identifier texture, CallbackInfoReturnable<RenderType> cir) {
    if (!SeeThrough.armor) return;
    RenderType type = SeeThroughTypes.of(texture);
    if (type != null) cir.setReturnValue(type);
  }
}
