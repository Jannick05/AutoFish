package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.shared.autofish.AutoFishController;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Holder øje med kast, drop og spærret indhaling. */
@Mixin(MultiPlayerGameMode.class)
public abstract class MixinMultiPlayerGameMode {

  @Inject(method = "tick", at = @At("TAIL"))
  private void autoFish$onTick(CallbackInfo ci) {
    dk.nydt.mecraftplus.shared.autofish.InventoryFullWatcher.tick(net.minecraft.client.Minecraft.getInstance());
    var player = net.minecraft.client.Minecraft.getInstance().player;
    if (player != null && player.fishing != null) {
      dk.nydt.mecraftplus.core.autofish.AutoFishStats.markFishing();
    }
    dk.nydt.mecraftplus.shared.autofish.RodBreakWatcher.tick(net.minecraft.client.Minecraft.getInstance());
    dk.nydt.mecraftplus.shared.autofish.VanillaCatchWatcher.tick(net.minecraft.client.Minecraft.getInstance());
  }

  /** Drop fra inventory: drop-tasten over et felt, eller klik uden for vinduet med stangen på musen. */
  @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true)
  private void autoFish$confirmInventoryDrop(int containerId, int slotId, int button, ClickType clickType,
      Player player, CallbackInfo ci) {
    var menu = player.containerMenu;
    boolean throwSlot = clickType == ClickType.THROW && slotId >= 0 && slotId < menu.slots.size();
    boolean outside = clickType == ClickType.PICKUP && slotId == -999;
    if (!throwSlot && !outside) return;
    var stack = throwSlot ? menu.getSlot(slotId).getItem() : menu.getCarried();
    if (dk.nydt.mecraftplus.shared.autofish.RodDropGuard.block(stack)) {
      ci.cancel();
    }
  }

  @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
  private void autoFish$onUseItem(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
    // En Lure 3-stang må ikke hale ind: klikket stoppes, før serveren hører om det.
    if (AutoFishController.blockLureReel(player, player.getItemInHand(hand))) {
      cir.setReturnValue(InteractionResult.FAIL);
      return;
    }
    // Fiskestang i hånden uden krog ude = et kast.
    if (hand == InteractionHand.MAIN_HAND && player.fishing == null
        && player.getItemInHand(hand).is(net.minecraft.world.item.Items.FISHING_ROD)) {
      AutoFishController.onOwnHookCast(net.minecraft.client.Minecraft.getInstance());
    }
  }
}
