package dk.nydt.mecraftplus.v1_21_11.mixins;

import dk.nydt.mecraftplus.v1_21_11.colors.SlotBorders;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Kant om felter i hotbaren. */
@Mixin(Gui.class)
public abstract class MixinGui {

  @Inject(method = "renderSlot", at = @At("RETURN"))
  private void autoFish$border(GuiGraphics graphics, int x, int y, DeltaTracker tracker, Player player,
      ItemStack stack, int seed, CallbackInfo ci) {
    SlotBorders.draw(graphics, x, y, stack);
  }
}
