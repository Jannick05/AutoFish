package dk.nydt.mecraftplus.shared.poi;

import dk.nydt.mecraftplus.core.poi.MineScanner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Tæller blokkene i en kasse i den indlæste verden. */
public final class MineBlockReader implements MineScanner.Reader {
  public static void install() {
    MineScanner.reader = new MineBlockReader();
  }

  @Override
  public MineScanner.Count count(int x1, int y1, int z1, int x2, int y2, int z2) {
    ClientLevel level = Minecraft.getInstance().level;
    if (level == null) return null;
    // Ikke-indlæste områder læses som luft, så alle chunks skal være der.
    for (int cx = Math.min(x1, x2) >> 4; cx <= Math.max(x1, x2) >> 4; cx++) {
      for (int cz = Math.min(z1, z2) >> 4; cz <= Math.max(z1, z2) >> 4; cz++) {
        if (!level.getChunkSource().hasChunk(cx, cz)) return null;
      }
    }
    int air = 0;
    int lapis = 0;
    int diamond = 0;
    int emerald = 0;
    int bricks = 0;
    int mine = 0;
    int other = 0;
    for (BlockPos pos : BlockPos.betweenClosed(x1, y1, z1, x2, y2, z2)) {
      BlockState state = level.getBlockState(pos);
      if (state.isAir()) {
        air++;
        continue;
      }
      if (state.is(Blocks.BRICKS)) bricks++;
      if (state.is(Blocks.LAPIS_ORE) || state.is(Blocks.DEEPSLATE_LAPIS_ORE)) {
        lapis++;
        mine++;
      } else if (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)) {
        diamond++;
        mine++;
      } else if (state.is(Blocks.EMERALD_ORE) || state.is(Blocks.DEEPSLATE_EMERALD_ORE)) {
        emerald++;
        mine++;
      } else if (state.is(Blocks.STONE) || state.is(Blocks.COBBLESTONE) || state.is(Blocks.DIRT)) {
        mine++;
      } else {
        other++;
      }
    }
    return new MineScanner.Count(air, lapis, diamond, emerald, bricks, mine, other);
  }
}
