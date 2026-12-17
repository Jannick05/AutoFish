package dk.nydt.mecraftplus.shared.poi;

import dk.nydt.mecraftplus.core.poi.SignPoller;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;

/** Læser teksten på et skilt i den indlæste verden. */
public final class SignTextReader implements SignPoller.Reader {
  public static void install() {
    SignPoller.reader = new SignTextReader();
  }

  @Override
  public List<String> read(int x, int y, int z) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null
        || !(minecraft.level.getBlockEntity(new BlockPos(x, y, z)) instanceof SignBlockEntity sign)) {
      return List.of();
    }
    List<String> lines = new ArrayList<>();
    for (SignText side : new SignText[] {sign.getFrontText(), sign.getBackText()}) {
      for (int i = 0; i < 4; i++) lines.add(side.getMessage(i, false).getString());
    }
    return lines;
  }
}
