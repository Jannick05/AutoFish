package dk.nydt.mecraftplus.shared.mixins;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.shared.autofish.AutoFishController;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tæller fangster fra serverens chatbeskeder og viser at mixin'en kører. */
@Mixin(ClientPacketListener.class)
public abstract class MixinClientPacketListener {

  /** Beviser i loggen, at mixin'en er indlæst og kører. */
  @Inject(method = "handleLogin", at = @At("HEAD"))
  private void autoFish$onLogin(ClientboundLoginPacket packet, CallbackInfo ci) {
    if (!Minecraft.getInstance().isSameThread()) return;
    dk.nydt.mecraftplus.shared.vanish.VanishRequester.install();
    dk.nydt.mecraftplus.shared.poi.SignTextReader.install();
    dk.nydt.mecraftplus.shared.poi.MineBlockReader.install();
    AutoFishController.logAlways("mixin aktiv: login-pakke modtaget (addon-instans: "
        + (MeCraftPlusAddon.instance != null ? "ok" : "MANGLER") + ")");
  }

  @Inject(method = "handleSystemChat", at = @At("HEAD"))
  private void autoFish$onSystemChat(ClientboundSystemChatPacket packet, CallbackInfo ci) {
    if (!Minecraft.getInstance().isSameThread()) return;
    if (packet.overlay()) return;
    AutoFishController.onServerMessage(packet.content().getString());
  }

  /** Svar på Vanish Checkerens forslags-forespørgsel. */
  @Inject(method = "handleCommandSuggestions", at = @At("HEAD"))
  private void autoFish$onSuggestions(net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket packet, CallbackInfo ci) {
    if (!Minecraft.getInstance().isSameThread()) return;
    dk.nydt.mecraftplus.shared.vanish.VanishRequester.onSuggestions(packet);
  }

  /**
   * Serveren sender en 'luk beholder'-pakke, når en fiskestang kastes. Den lukker ellers chat, inventory og pausemenuen
   * i klienten. Mens AutoFish er i gang, ignoreres den, medmindre den gælder en rigtig åben beholder (kiste o.l.).
   */
  @Inject(method = "handleContainerClose", at = @At("HEAD"), cancellable = true)
  private void autoFish$keepScreenOpen(net.minecraft.network.protocol.game.ClientboundContainerClosePacket packet, CallbackInfo ci) {
    Minecraft minecraft = Minecraft.getInstance();
    if (!minecraft.isSameThread() || minecraft.player == null || minecraft.screen == null) return;
    if (!AutoFishController.isEnabled()) return;
    boolean container = minecraft.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>
        && packet.getContainerId() != 0;
    if (!container) ci.cancel();
  }

}
