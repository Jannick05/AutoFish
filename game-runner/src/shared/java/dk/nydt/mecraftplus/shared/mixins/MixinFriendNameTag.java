package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.core.poi.PoiShare;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Navneskilt på venner med addonet: tegnes som normalt, også når de shifter. Med ESP vises det
 * altid og får afstand og liv på.
 */
@Mixin(EntityRenderer.class)
public abstract class MixinFriendNameTag {

  @Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
  private void mecraftPlus$friendNameTag(Entity entity, EntityRenderState state, float partialTick,
      CallbackInfo ci) {
    Minecraft minecraft = Minecraft.getInstance();
    if (!(entity instanceof Player player) || player == minecraft.player || minecraft.player == null) return;
    double distance = minecraft.player.distanceTo(player);
    boolean esp = PoiShare.esp(player.getUUID(), distance);
    if (esp || PoiShare.seesThrough(player.getUUID(), distance)) state.isDiscrete = false;
    if (!esp) return;

    int health = (int) Math.ceil(player.getHealth() + player.getAbsorptionAmount());
    Component name = state.nameTag != null ? state.nameTag : player.getDisplayName();
    state.nameTag = Component.empty().append(name)
        .append(Component.literal(" §7" + Math.round(distance) + " m §c"
            + health + " ❤"));
    if (state.nameTagAttachment == null) {
      state.nameTagAttachment = player.getAttachments()
          .getNullable(EntityAttachment.NAME_TAG, 0, player.getYRot(partialTick));
    }
  }
}
