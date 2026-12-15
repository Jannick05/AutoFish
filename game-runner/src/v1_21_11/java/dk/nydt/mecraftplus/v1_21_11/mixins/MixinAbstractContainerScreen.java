package dk.nydt.mecraftplus.v1_21_11.mixins;

import dk.nydt.mecraftplus.v1_21_11.colors.SlotBorders;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Kant om felter i inventory og kister. */
@Mixin(AbstractContainerScreen.class)
public abstract class MixinAbstractContainerScreen {

  @Inject(method = "renderSlot", at = @At("RETURN"))
  private void autoFish$border(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
    SlotBorders.draw(graphics, slot.x, slot.y, slot.getItem());
  }
}
