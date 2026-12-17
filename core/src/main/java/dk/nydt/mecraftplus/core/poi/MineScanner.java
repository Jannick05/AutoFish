package dk.nydt.mecraftplus.core.poi;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.lifecycle.GameTickEvent;

/**
 * Gennemgår blokkene i PVP-minerne, når de er indlæst: hvilke malme er der, og er minen urørt
 * (ingen luft)?
 */
public class MineScanner {
  /** Antal blokke i kassen. mine = minernes egne blokke; other = alt andet end luft. */
  public record Count(int air, int lapis, int diamond, int emerald, int mine, int other) {}

  /** Spil-delen: tæller blokkene mellem to hjørner, eller null hvis området ikke er indlæst. */
  public interface Reader {
    Count count(int x1, int y1, int z1, int x2, int y2, int z2);
  }

  public static volatile Reader reader;
  private static volatile Count school;
  private static volatile Count gym;
  private int ticks = 0;

  /** Seneste tælling, eller null når man ikke er i nærheden af minen. */
  public static Count school() {
    return school;
  }

  public static Count gym() {
    return gym;
  }

  @Subscribe
  public void onTick(GameTickEvent event) {
    if (event.phase() != Phase.POST || ++this.ticks < 10) return;
    this.ticks = 0;
    MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
    Reader current = reader;
    if (addon == null || current == null || !addon.configuration().enabled().get()) {
      school = null;
      gym = null;
      return;
    }
    school = mineOnly(current.count(126, 24, -30, 131, 31, -19));
    gym = mineOnly(current.count(-247, 45, 109, -240, 54, 115));
  }

  /** Består kassen mest af andre blokke, er det ikke minen (fx en anden verden). */
  private static Count mineOnly(Count count) {
    return count != null && count.other() <= count.mine() ? count : null;
  }
}
