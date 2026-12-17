package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.shared.friends.SeeThroughTypes;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * RenderType.create kan ikke kaldes udefra, så en bestilling fra SeeThroughTypes udføres her,
 * når toString kaldes. (@Invoker virker ikke for addons og fik spillet til at crashe.)
 */
@Mixin(RenderType.class)
public abstract class MixinRenderTypeFactory {

  @Shadow
  static RenderType create(String name, RenderSetup setup) {
    throw new AssertionError();
  }

  @Inject(method = "toString", at = @At("HEAD"), require = 0)
  private void mecraftPlus$create(CallbackInfoReturnable<String> cir) {
    RenderSetup setup = SeeThroughTypes.pending;
    if (setup == null) return;
    SeeThroughTypes.pending = null;
    SeeThroughTypes.created = create("mecraftplus_see_through", setup);
  }
}
