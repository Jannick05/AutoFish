package dk.nydt.mecraftplus.v1_21_11.mixins;

import dk.nydt.mecraftplus.v1_21_11.autofish.RodDropGuard;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Drop fra hånden (drop-tasten). */
@Mixin(LocalPlayer.class)
public abstract class MixinLocalPlayer {

  @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
  private void autoFish$confirmDrop(boolean fullStack, CallbackInfoReturnable<Boolean> cir) {
    if (RodDropGuard.block(((LocalPlayer) (Object) this).getMainHandItem())) {
      cir.setReturnValue(false);
    }
  }
}
