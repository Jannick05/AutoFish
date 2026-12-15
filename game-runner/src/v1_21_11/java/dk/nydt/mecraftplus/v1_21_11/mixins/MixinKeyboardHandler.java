package dk.nydt.mecraftplus.v1_21_11.mixins;


import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Husker, om en tast holdes nede, så det ikke tæller som bekræftelse af et drop. */
@Mixin(KeyboardHandler.class)
public abstract class MixinKeyboardHandler {

  @Inject(method = "keyPress", at = @At("HEAD"))
  private void autoFish$onKey(long window, int action, net.minecraft.client.input.KeyEvent event, CallbackInfo ci) {
    // action 2 = tasten holdes nede og gentages.
    dk.nydt.mecraftplus.v1_21_11.autofish.RodDropGuard.setKeyRepeating(action == 2);
  }
}
