package dk.nydt.mecraftplus.v1_21_11.colors;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/** Tegner en farvet kant om et felt med rustning (Protection) eller sværd (Sharpness). */
public final class SlotBorders {
  private SlotBorders() {}

  public static void draw(GuiGraphics graphics, int x, int y, ItemStack stack) {
    if (stack == null || stack.isEmpty()) return;
    Integer color = ArmorColorizer.borderColor(stack);
    if (color == null) {
      color = SwordColorizer.borderColor(stack);
    }
    if (color == null) return;
    graphics.renderOutline(x - 1, y - 1, 18, 18, color);
  }
}
