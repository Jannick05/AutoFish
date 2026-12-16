package dk.nydt.mecraftplus.core.vanish;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.input.KeyEvent;
import net.labymod.api.event.client.lifecycle.GameTickEvent;
import net.labymod.api.event.client.network.server.ServerDisconnectEvent;

/** Starter et tjek med den valgte tast (ikke mens chat eller en menu er åben) og de automatiske tjek. */
public class VanishKeyListener {
  private final MeCraftPlusAddon addon;

  public VanishKeyListener(MeCraftPlusAddon addon) {
    this.addon = addon;
  }

  @Subscribe
  public void onTick(GameTickEvent event) {
    if (event.phase() == Phase.POST) VanishChecker.autoTick();
  }

  @Subscribe
  public void onDisconnect(ServerDisconnectEvent event) {
    VanishChecker.reset();
  }

  @Subscribe
  public void onKey(KeyEvent event) {
    if (event.state() != KeyEvent.State.PRESS) return;
    Key key = this.addon.configuration().vanish().key().get();
    if (key == null || key == Key.NONE || !key.equals(event.key())) return;
    if (Laby.labyAPI().minecraft().minecraftWindow().isScreenOpened()) return;
    VanishChecker.run();
  }
}
