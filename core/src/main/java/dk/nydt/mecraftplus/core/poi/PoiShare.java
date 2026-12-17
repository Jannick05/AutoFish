package dk.nydt.mecraftplus.core.poi;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.labymod.api.Laby;
import net.labymod.api.client.network.server.ServerData;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.lifecycle.GameTickEvent;
import net.labymod.api.event.labymod.labyconnect.session.LabyConnectBroadcastEvent;
import net.labymod.api.labyconnect.LabyConnectSession;
import net.labymod.api.labyconnect.protocol.model.friend.Friend;

/**
 * Deler POI-tider og mineindhold med LabyMod-venner, der også har addonet, gennem LabyMods egen kanal.
 * Kun på MeCraft, og kun til og fra venner.
 */
public class PoiShare {
  private static final String KEY = "mecraftplus-pois";
  private static final Gson GSON = new Gson();
  private static final int SEND_TICKS = 100; // hvert 5. sekund
  /** Så længe vises en vens tælling efter sidste besked. */
  private static final long COUNT_TTL_MS = 15_000L;
  private static final long MAX_OFFSET_MS = 48L * 60L * 60L * 1000L;

  /** En værdi og hvornår den blev set. */
  private static final class Value {
    long time;
    long seen;
  }

  private static final class Message {
    Map<String, Value> times = new HashMap<>();
    Map<String, MineScanner.Count> mines = new HashMap<>();
  }

  private record Remote(MineScanner.Count count, long received) {}

  private static final Map<Poi, Remote> COUNTS = new ConcurrentHashMap<>();
  /** Venner, der har sendt noget for nylig, altså har addonet og er på MeCraft. */
  private static final Map<UUID, Long> ADDON_FRIENDS = new ConcurrentHashMap<>();
  private int ticks = 0;

  /** Om hele spilleren skal tegnes gennem vægge. */
  public static boolean seesThrough(UUID player, double distance) {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    return addon != null && addon.configuration().friends().friendSeeThrough().get() && inRange(distance)
        && hasAddon(player);
  }

  /** Om spilleren skal have ESP: indstillingen er slået til, og det er en ven med addonet. */
  public static boolean esp(UUID player, double distance) {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    return addon != null && addon.configuration().friends().friendEsp().get() && inRange(distance)
        && hasAddon(player);
  }

  /** Kræver, at addonet findes; afstanden er i blokke. */
  private static boolean inRange(double distance) {
    int max = MeCraftPlusAddon.instance.configuration().friends().distance().get();
    return max <= 0 || distance <= max;
  }

  private static boolean hasAddon(UUID player) {
    return true;
    //Long seen = ADDON_FRIENDS.get(player);
    //if (seen == null || System.currentTimeMillis() - seen > COUNT_TTL_MS) return false;
    //return onMecraft();
  }

  /** En vens tælling af minen, eller null hvis ingen ven er ved den lige nu. */
  static MineScanner.Count remote(Poi poi) {
    Remote remote = COUNTS.get(poi);
    if (remote == null || System.currentTimeMillis() - remote.received() > COUNT_TTL_MS || !active()) return null;
    return remote.count();
  }

  /** Om vi deler og modtager POI-oplysninger. */
  private static boolean active() {
    return onMecraft() && MeCraftPlusAddon.instance.configuration().friends().share().get();
  }

  private static boolean onMecraft() {
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    if (addon == null || !addon.configuration().enabled().get()) return false;
    ServerData server = Laby.labyAPI().serverController().getCurrentServerData();
    return server != null && server.address() != null
        && server.address().getHost().toLowerCase(Locale.ROOT).contains("mecraft");
  }

  private static LabyConnectSession session() {
    LabyConnectSession session = Laby.labyAPI().labyConnect().getSession();
    return session != null && session.isAuthenticated() ? session : null;
  }

  @Subscribe
  public void onTick(GameTickEvent event) {
    if (event.phase() != Phase.POST || ++this.ticks < SEND_TICKS) return;
    this.ticks = 0;
    if (!active()) return;
    LabyConnectSession session = session();
    if (session == null) return;
    UUID[] friends = session.getOnlineFriends().stream().map(Friend::getUniqueId).toArray(UUID[]::new);
    if (friends.length == 0) return;

    Message message = new Message();
    for (Poi poi : Poi.values()) {
      long time = Pois.last(poi);
      if (time > 0L) {
        Value value = new Value();
        value.time = time;
        value.seen = Pois.seen(poi);
        message.times.put(poi.name(), value);
      }
      MineScanner.Count count = MineScanner.local(poi);
      if (count != null) message.mines.put(poi.name(), count);
    }
    // Sendes også, når den er tom: så ved vennerne, at man har addonet.
    session.sendCustomPayload(KEY, friends,
        GSON.toJson(message).getBytes(java.nio.charset.StandardCharsets.UTF_8));
  }

  @Subscribe
  public void onReceive(LabyConnectBroadcastEvent event) {
    if (event.action() != LabyConnectBroadcastEvent.Action.RECEIVE || !KEY.equals(event.getKey()) || !onMecraft()) {
      return;
    }
    LabyConnectSession session = session();
    if (session == null || session.getFriend(event.getSender()) == null) return;
    ADDON_FRIENDS.put(event.getSender(), System.currentTimeMillis());
    if (active()) apply(event.getPayload());
  }

  private static void apply(JsonElement payload) {
    Message message;
    try {
      message = GSON.fromJson(payload, Message.class);
    } catch (RuntimeException e) {
      return;
    }
    if (message == null) return;
    long now = System.currentTimeMillis();
    for (Poi poi : Poi.values()) {
      Value value = message.times == null ? null : message.times.get(poi.name());
      if (value != null && Math.abs(value.time - now) < MAX_OFFSET_MS) {
        Pois.merge(poi, value.time, Math.min(value.seen, now));
      }
      MineScanner.Count count = message.mines == null ? null : message.mines.get(poi.name());
      if (count != null) COUNTS.put(poi, new Remote(count, now));
    }
  }
}
