package dk.nydt.mecraftplus.v1_21_11.colors;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.config.ArmorTargetEnum;
import dk.nydt.mecraftplus.core.config.ColorsSubConfiguration;
import dk.nydt.mecraftplus.v1_21_11.autofish.AutoFishController;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

/** Finder farven til et holdt sværd ud fra dets Sharpness-niveau. */
public final class SwordColorizer {
  private static final ThreadLocal<Integer> CURRENT = new ThreadLocal<>();

  private SwordColorizer() {}

  public static void begin(ArmedEntityRenderState state, ItemStack stack) {
    CURRENT.remove();
    try {
      MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
      if (addon == null || !addon.configuration().enabled().get()) return;
      ColorsSubConfiguration cfg = addon.configuration().colors();
      if (!stack.is(ItemTags.SWORDS)) {
        // Armor i hånden hos andre spillere
        Integer armor = ArmorColorizer.heldColor(state, stack);
        if (armor != null) CURRENT.set(armor);
        return;
      }
      if (!cfg.swordEnabled().get()) return;

      Minecraft minecraft = Minecraft.getInstance();
      if (!ColorTargets.allows(cfg.swordTarget().get(), state)) return;

      int level = sharpnessLevel(minecraft, stack);
      Integer rgbOrNull = swordRgb(cfg, stack, level);
      if (rgbOrNull == null) return;
      int rgb = rgbOrNull;
      if (rgb == 0xFFFFFF) return; // hvid = ingen farveændring
      CURRENT.set(0xFF000000 | rgb);
    } catch (RuntimeException e) {
      AutoFishController.logAlways("Farvefejl: " + e);
      CURRENT.remove();
    }
  }

  public static void end() {
    CURRENT.remove();
  }

  public static Integer current() {
    return CURRENT.get();
  }

  private static int sharpnessLevel(Minecraft minecraft, ItemStack stack) {
    if (minecraft.level == null) return 0;
    var holder = minecraft.level.registryAccess()
        .lookupOrThrow(Registries.ENCHANTMENT)
        .getOrThrow(Enchantments.SHARPNESS);
    return stack.getEnchantments().getLevel(holder);
  }

  /** Farve til et sværd i inventory/hotbar, eller null hvis intet skal ændres. */
  public static Integer inventoryColor(ItemStack stack) {
    return itemColor(stack, ItemDisplayContext.GUI);
  }

  /** Farve til et item i en item frame, eller null. */
  public static Integer frameColor(ItemStack stack) {
    return itemColor(stack, ItemDisplayContext.FIXED);
  }

  /** Farve til et item, der ligger droppet på jorden, eller null. */
  public static Integer droppedColor(ItemStack stack) {
    return itemColor(stack, ItemDisplayContext.GROUND);
  }

  private static Integer itemColor(ItemStack stack, ItemDisplayContext context) {
    try {
      MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
      if (addon == null || !addon.configuration().enabled().get()) return null;
      var colors = addon.configuration().colors();
      if (!colors.swordEnabled().get() || !(context == ItemDisplayContext.FIXED ? colors.swordFrames()
          : context == ItemDisplayContext.GROUND ? colors.swordDropped() : colors.swordInventory()).get()) return null;
      if (!stack.is(ItemTags.SWORDS)) return null;
      Integer rgbOrNull = swordRgb(colors, stack, sharpnessLevel(Minecraft.getInstance(), stack));
      if (rgbOrNull == null) return null;
      int rgb = rgbOrNull;
      return rgb == 0xFFFFFF ? null : (0xFF000000 | rgb);
    } catch (RuntimeException e) {
      AutoFishController.logAlways("Farvefejl: " + e);
      return null;
    }
  }

  /** Kantfarve (fuld farve) til et sværd i inventory/hotbar, eller null. */
  public static Integer borderColor(ItemStack stack) {
    try {
      MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
      if (addon == null || !addon.configuration().enabled().get()) return null;
      var colors = addon.configuration().colors();
      if (!colors.swordEnabled().get() || !colors.swordBorder().get()) return null;
      if (!stack.is(ItemTags.SWORDS)) return null;
      Integer rgbOrNull = swordRgb(colors, stack, sharpnessLevel(Minecraft.getInstance(), stack));
      if (rgbOrNull == null) return null;
      int rgb = rgbOrNull;
      return rgb == 0xFFFFFF ? null : (0xFF000000 | rgb);
    } catch (RuntimeException e) {
      AutoFishController.logAlways("Farvefejl: " + e);
      return null;
    }
  }

  private static Integer swordRgb(dk.nydt.mecraftplus.core.config.ColorsSubConfiguration cfg, ItemStack stack, int level) {
    String path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
    var color = cfg.swordColorFor(path, level);
    return color == null ? null : (color.get() & 0xFFFFFF);
  }

  /** Farve til sværdet i din egen hånd i first person (kun når "Gælder for" er Alle). */
  public static Integer firstPersonColor(ItemStack stack) {
    try {
      MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
      if (addon == null || !addon.configuration().enabled().get()) return null;
      var colors = addon.configuration().colors();
      if (!colors.swordEnabled().get()) return null;
      if (colors.swordTarget().get() != dk.nydt.mecraftplus.core.config.ArmorTargetEnum.ALL) return null;
      if (!stack.is(ItemTags.SWORDS)) return null;
      Integer rgbOrNull = swordRgb(colors, stack, sharpnessLevel(Minecraft.getInstance(), stack));
      if (rgbOrNull == null || rgbOrNull == 0xFFFFFF) return null;
      return 0xFF000000 | rgbOrNull;
    } catch (RuntimeException e) {
      AutoFishController.logAlways("Farvefejl: " + e);
      return null;
    }
  }
}
