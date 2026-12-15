package dk.nydt.mecraftplus.v1_21_11.mixins;

import dk.nydt.mecraftplus.v1_21_11.colors.InventoryTint;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Husker farven for items i inventory, hotbar og første person. */
@Mixin(ItemModelResolver.class)
public abstract class MixinItemModelResolver {

  @Inject(method = "updateForTopItem", at = @At("RETURN"))
  private void autoFish$guiTint(ItemStackRenderState state, ItemStack stack, ItemDisplayContext context,
      Level level, ItemOwner owner, int seed, CallbackInfo ci) {
    InventoryTint.update(state, stack, context);
  }
}
