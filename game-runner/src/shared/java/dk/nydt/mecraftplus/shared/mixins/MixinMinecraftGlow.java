package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.core.poi.PoiShare;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Giver venner med addonet Minecrafts glow-omrids, når indstillingen er slået til. */
@Mixin(Minecraft.class)
public abstract class MixinMinecraftGlow {

  @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
  private void mecraftPlus$glowFriends(Entity entity, CallbackInfoReturnable<Boolean> cir) {
    if (entity instanceof Player player && entity != ((Minecraft) (Object) this).player
        && PoiShare.glows(player.getUUID())) {
      cir.setReturnValue(true);
    }
  }
}
