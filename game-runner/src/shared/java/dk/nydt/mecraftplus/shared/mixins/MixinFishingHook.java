package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.shared.autofish.AutoFishController;

import net.minecraft.client.Minecraft;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Læser krogens synkroniserede "bider"-flag: sikkert bid på egen krog, uafhængigt af lyd. */
@Mixin(FishingHook.class)
public abstract class MixinFishingHook {

  @Shadow
  private boolean biting;

  @Unique
  private boolean autoFish$lastBiting;

  @Inject(method = "onSyncedDataUpdated", at = @At("TAIL"))
  private void autoFish$onSyncedData(EntityDataAccessor<?> accessor, CallbackInfo ci) {
    boolean now = this.biting;
    boolean was = this.autoFish$lastBiting;
    this.autoFish$lastBiting = now;
    Minecraft minecraft = Minecraft.getInstance();
    Player player = minecraft.player;
    if (player == null || player.fishing != (Object) this) return;
    if (now && !was) {
      AutoFishController.onBite(minecraft);
    }
  }
}
