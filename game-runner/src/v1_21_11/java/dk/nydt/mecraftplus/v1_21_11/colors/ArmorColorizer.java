package dk.nydt.mecraftplus.v1_21_11.colors;

import dk.nydt.mecraftplus.core.MeCraftPlusAddon;
import dk.nydt.mecraftplus.core.config.ColorsSubConfiguration;
import dk.nydt.mecraftplus.v1_21_11.autofish.AutoFishController;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

/** Finder farven til et stykke rustning ud fra dets Protection-niveau. */
public final class ArmorColorizer {
  /** Rustningsstykket, der tegnes lige nu (sat af mixin'en omkring renderArmorPiece). */
  private static final ThreadLocal<Integer> CURRENT = new ThreadLocal<>();

  private ArmorColorizer() {}

  public static void begin(HumanoidRenderState state, ItemStack stack) {
    CURRENT.remove();
    try {
      MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
      if (addon == null || !addon.configuration().enabled().get()) return;
      ColorsSubConfiguration cfg = addon.configuration().colors();
      if (!cfg.armorEnabled().get()) return;

      Minecraft minecraft = Minecraft.getInstance();
      if (!ColorTargets.allows(cfg.armorTarget().get(), state)) return;

      int level = protectionLevel(minecraft, stack);
      Integer rgbOrNull = armorRgb(cfg, stack, level);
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

  /** Farven til det stykke, der tegnes nu, eller null hvis intet skal ændres. */
  public static Integer current() {
    return CURRENT.get();
  }

  private static int protectionLevel(Minecraft minecraft, ItemStack stack) {
    if (minecraft.level == null) return 0;
    var holder = minecraft.level.registryAccess()
        .lookupOrThrow(Registries.ENCHANTMENT)
        .getOrThrow(Enchantments.PROTECTION);
    return stack.getEnchantments().getLevel(holder);
  }

  /** Farve til et rustningsstykke i inventory/hotbar, eller null hvis intet skal ændres. */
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
      if (!colors.armorEnabled().get() || !(context == ItemDisplayContext.FIXED ? colors.armorFrames()
          : context == ItemDisplayContext.GROUND ? colors.armorDropped() : colors.armorInventory()).get()) return null;
      var equippable = stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
      if (equippable == null || !equippable.slot().isArmor()) return null;
      Integer rgbOrNull = armorRgb(colors, stack, protectionLevel(Minecraft.getInstance(), stack));
      if (rgbOrNull == null) return null;
      int rgb = rgbOrNull;
      return rgb == 0xFFFFFF ? null : (0xFF000000 | rgb);
    } catch (RuntimeException e) {
      AutoFishController.logAlways("Farvefejl: " + e);
      return null;
    }
  }


  /** Kantfarve (fuld farve) til et rustningsstykke i inventory/hotbar, eller null. */
  public static Integer borderColor(ItemStack stack) {
    try {
      MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
      if (addon == null || !addon.configuration().enabled().get()) return null;
      var colors = addon.configuration().colors();
      if (!colors.armorEnabled().get() || !colors.armorBorder().get()) return null;
      var equippable = stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
      if (equippable == null || !equippable.slot().isArmor()) return null;
      Integer rgbOrNull = armorRgb(colors, stack, protectionLevel(Minecraft.getInstance(), stack));
      if (rgbOrNull == null) return null;
      int rgb = rgbOrNull;
      return rgb == 0xFFFFFF ? null : (0xFF000000 | rgb);
    } catch (RuntimeException e) {
      AutoFishController.logAlways("Farvefejl: " + e);
      return null;
    }
  }

  /** RGB-farve for et rustningsstykke ud fra dets materiale og Protection-niveau, eller null. */
  private static Integer armorRgb(ColorsSubConfiguration cfg, ItemStack stack, int level) {
    String path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
    var color = cfg.armorColorFor(path, level);
    return color == null ? null : (color.get() & 0xFFFFFF);
  }

  /** Farve til armor, der holdes i hånden (first person eller andres hænder), eller null. state er null i first person. */
  public static Integer heldColor(Object state, ItemStack stack) {
    try {
      MeCraftPlusAddon addon = MeCraftPlusAddon.instance;
      if (addon == null || !addon.configuration().enabled().get()) return null;
      ColorsSubConfiguration cfg = addon.configuration().colors();
      if (!cfg.armorEnabled().get()) return null;
      if (state == null) {
        if (cfg.armorTarget().get() != dk.nydt.mecraftplus.core.config.ArmorTargetEnum.ALL) return null;
      } else if (!ColorTargets.allows(cfg.armorTarget().get(), state)) {
        return null;
      }
      var equippable = stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
      if (equippable == null || !equippable.slot().isArmor()) return null;
      Integer rgbOrNull = armorRgb(cfg, stack, protectionLevel(Minecraft.getInstance(), stack));
      if (rgbOrNull == null || rgbOrNull == 0xFFFFFF) return null;
      return 0xFF000000 | rgbOrNull;
    } catch (RuntimeException e) {
      AutoFishController.logAlways("Farvefejl: " + e);
      return null;
    }
  }
}
