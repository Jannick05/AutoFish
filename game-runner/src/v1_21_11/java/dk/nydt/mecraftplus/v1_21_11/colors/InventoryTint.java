package dk.nydt.mecraftplus.v1_21_11.colors;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Husker, hvilken farve et item i inventory/hotbar skal have (nøgle: dets render-state). */
public final class InventoryTint {
  private static final Map<ItemStackRenderState, Integer> TINTS =
      Collections.synchronizedMap(new WeakHashMap<>());

  private InventoryTint() {}

  public static void update(ItemStackRenderState state, ItemStack stack, ItemDisplayContext context) {
    boolean gui = context == ItemDisplayContext.GUI;
    boolean firstPerson = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
        || context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
    Integer color = null;
    if (gui && !stack.isEmpty()) {
      color = ArmorColorizer.inventoryColor(stack);
      if (color == null) {
        color = SwordColorizer.inventoryColor(stack);
      }
    }
    if (context == ItemDisplayContext.FIXED && !stack.isEmpty()) {
      color = ArmorColorizer.frameColor(stack);
      if (color == null) {
        color = SwordColorizer.frameColor(stack);
      }
    }
    if (context == ItemDisplayContext.GROUND && !stack.isEmpty()) {
      color = ArmorColorizer.droppedColor(stack);
      if (color == null) {
        color = SwordColorizer.droppedColor(stack);
      }
    }
    if (firstPerson && !stack.isEmpty()) {
      color = SwordColorizer.firstPersonColor(stack);
      if (color == null) {
        color = ArmorColorizer.heldColor(null, stack);
      }
    }
    if (color == null) {
      TINTS.remove(state);
    } else {
      TINTS.put(state, color);
      // GUI cacher tegnede items pr. model; farven skal med i nøglen, ellers deles billedet mellem items.
      state.appendModelIdentityElement(color);
    }
  }

  public static Integer get(ItemStackRenderState state) {
    return TINTS.get(state);
  }

  private static final ThreadLocal<Integer> CURRENT = new ThreadLocal<>();

  /** Sættes omkring ItemStackRenderState.submit, mens et inventory-item tegnes. */
  public static void begin(ItemStackRenderState state) {
    Integer color = TINTS.get(state);
    if (color == null) {
      CURRENT.remove();
    } else {
      CURRENT.set(color);
    }
  }

  public static void end() {
    CURRENT.remove();
  }

  public static Integer current() {
    return CURRENT.get();
  }
}
