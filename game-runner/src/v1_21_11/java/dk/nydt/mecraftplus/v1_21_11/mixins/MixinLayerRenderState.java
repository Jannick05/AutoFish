package dk.nydt.mecraftplus.v1_21_11.mixins;

import dk.nydt.mecraftplus.v1_21_11.colors.InventoryTint;
import dk.nydt.mecraftplus.v1_21_11.colors.SwordColorizer;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Giver et sværds flader en farvekanal lige før det tegnes. */
@Mixin(ItemStackRenderState.LayerRenderState.class)
public abstract class MixinLayerRenderState {

  @Shadow
  @Final
  private List<BakedQuad> quads;

  @Shadow
  private int[] tintLayers;


  @Inject(method = "submit", at = @At("HEAD"))
  private void autoFish$tint(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay,
      int outline, CallbackInfo ci) {
    Integer color = SwordColorizer.current();
    if (color == null) {
      color = InventoryTint.current();
    }
    if (color == null) return;
    for (int i = 0; i < this.quads.size(); i++) {
      BakedQuad q = this.quads.get(i);
      if (q.tintIndex() != 0) {
        this.quads.set(i, new BakedQuad(q.position0(), q.position1(), q.position2(), q.position3(),
            q.packedUV0(), q.packedUV1(), q.packedUV2(), q.packedUV3(), 0, q.direction(), q.sprite(),
            q.shade(), q.lightEmission()));
      }
    }
    this.tintLayers = new int[] {color};
  }
}
