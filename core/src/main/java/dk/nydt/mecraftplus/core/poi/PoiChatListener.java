package dk.nydt.mecraftplus.core.poi;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import java.util.regex.Pattern;
import net.labymod.api.Laby;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.chat.ChatReceiveEvent;

/** Opdager røverier på serverens beskeder. Spillerbeskeder starter med en rang og rammer derfor ikke. */
public class PoiChatListener {
  private static final Pattern BANK = Pattern.compile("(?m)^\\s*røvet banken i byen!\\s*$");
  private static final Pattern DEPOT =
      Pattern.compile("(?m)^\\s*DEPOTET \\(alarm\\) \\S+ har røvet gymnasiets depot!\\s*$");
  private static final Pattern DETENTION =
      Pattern.compile("(?m)^\\s*\\[EFTERSIDNING\\] \\S+ fra banden .+ er ved at overtage eftersidningen!\\s*$");

  @Subscribe
  public void onChat(ChatReceiveEvent event) {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null || !addon.configuration().enabled().get()) return;
    String text = Laby.labyAPI().renderPipeline().componentRenderer().plainSerializer()
        .serialize(event.message()).replaceAll("§.", "");
    long now = System.currentTimeMillis();
    if (BANK.matcher(text).find()) Pois.record(Poi.BANK, now);
    if (DEPOT.matcher(text).find()) Pois.record(Poi.DEPOT, now);
    if (DETENTION.matcher(text).find()) Pois.record(Poi.DETENTION, now);
  }
}
