package dk.nydt.mecraftplus.shared.vanish;

import com.mojang.brigadier.suggestion.Suggestion;
import dk.nydt.mecraftplus.core.vanish.VanishChecker;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import net.labymod.api.Laby;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;

/**
 * Spørger serveren om forslagene til en kommando (som når man trykker TAB i chatten) og
 * sammenligner navnene med spillerlisten (TAB-listen).
 */
public final class VanishRequester implements VanishChecker.Backend {
  /** Eget id, så svaret ikke blandes med chattens egne forslag. */
  private static final int ID_BASE = 7_340_000;
  private static final long TIMEOUT_MS = 4_000L;

  private static int nextId = ID_BASE;
  private static volatile int pendingId = -1;
  private static volatile String pendingCommand = "";

  /** Gør Vanish Checker klar, når man kommer på en server. */
  public static void install() {
    VanishChecker.reset();
    VanishChecker.backend = new VanishRequester();
  }

  @Override
  public void request(String command) {
    Minecraft minecraft = Minecraft.getInstance();
    minecraft.execute(() -> {
      ClientPacketListener connection = minecraft.getConnection();
      if (connection == null) return;
      int id = nextId++;
      if (nextId > ID_BASE + 10_000) nextId = ID_BASE;
      pendingId = id;
      pendingCommand = command;
      connection.send(new ServerboundCommandSuggestionPacket(id, command));
      Laby.labyAPI().taskExecutor().getScheduledPool().schedule(() -> minecraft.execute(() -> {
        if (pendingId == id) {
          pendingId = -1;
          VanishChecker.failed(command);
        }
      }), TIMEOUT_MS, TimeUnit.MILLISECONDS);
    });
  }

  /** Kaldes af mixin'en for hver forslags-pakke fra serveren. */
  public static void onSuggestions(ClientboundCommandSuggestionsPacket packet) {
    if (packet.id() != pendingId) return;
    pendingId = -1;
    Minecraft minecraft = Minecraft.getInstance();
    ClientPacketListener connection = minecraft.getConnection();
    if (connection == null) return;
    Set<String> tab = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    for (PlayerInfo info : connection.getOnlinePlayers()) {
      tab.add(info.getProfile().name());
    }
    List<String> suggestions = new ArrayList<>();
    for (Suggestion suggestion : packet.toSuggestions().getList()) {
      suggestions.add(suggestion.getText());
    }
    VanishChecker.report(pendingCommand, tab, suggestions);
  }
}
