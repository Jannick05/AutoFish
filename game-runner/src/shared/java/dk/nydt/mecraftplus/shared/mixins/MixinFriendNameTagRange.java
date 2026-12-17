package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.core.poi.PoiShare;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Shift forkorter ikke afstanden, navneskiltet kan ses på, for venner med addonet. */
@Mixin(LivingEntityRenderer.class)
public abstract class MixinFriendNameTagRange {

  @Redirect(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z", require = 0,
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isDiscrete()Z"))
  private boolean mecraftPlus$friendRange(LivingEntity entity) {
    Player self = Minecraft.getInstance().player;
    if (entity instanceof Player && self != null
        && PoiShare.seesThrough(entity.getUUID(), self.distanceTo(entity))) return false;
    return entity.isDiscrete();
  }
}
