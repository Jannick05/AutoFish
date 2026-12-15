package dk.nydt.mecraftplus.v1_21_11.mixins;

import dk.nydt.mecraftplus.v1_21_11.colors.ArmorColorizer;

import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Overstyrer farven på rustningens hovedlag med farven for Protection-niveauet. */
@Mixin(EquipmentLayerRenderer.class)
public abstract class MixinEquipmentLayerRenderer {

  @Inject(method = "getColorForLayer", at = @At("RETURN"), cancellable = true)
  private static void autoFish$color(EquipmentClientInfo.Layer layer, int dyeColor,
      CallbackInfoReturnable<Integer> cir) {
    Integer tint = ArmorColorizer.current();
    if (tint == null) return;
    // Addonets farve overstyrer alt, også farvet (dyed) leather.
    {
      cir.setReturnValue(tint);
    }
  }
}
