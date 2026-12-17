package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.shared.friends.SeeThrough;
import dk.nydt.mecraftplus.shared.friends.SeeThroughTypes;
import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.objectweb.asm.Opcodes;

/** Bytter tingens tegnemåde ud, når den skal ses gennem vægge. */
@Mixin(ItemStackRenderState.LayerRenderState.class)
public abstract class MixinHandTypeSeeThrough {

  @Shadow
  @Final
  private List<BakedQuad> quads;

  @Shadow
  private RenderType renderType;

  @Redirect(method = "submit", require = 0, at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
      target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState;renderType:Lnet/minecraft/client/renderer/rendertype/RenderType;"))
  private RenderType mecraftPlus$handType(ItemStackRenderState.LayerRenderState layer) {
    if (SeeThrough.hand && !this.quads.isEmpty()) {
      RenderType type = SeeThroughTypes.of(this.quads.get(0).sprite().atlasLocation());
      if (type != null) return type;
    }
    return this.renderType;
  }
}
