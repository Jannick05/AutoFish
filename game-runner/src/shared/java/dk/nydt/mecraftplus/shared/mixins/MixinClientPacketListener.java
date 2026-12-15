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

}
