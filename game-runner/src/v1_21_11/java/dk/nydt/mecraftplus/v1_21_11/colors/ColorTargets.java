package dk.nydt.mecraftplus.v1_21_11.colors;

import dk.nydt.mecraftplus.core.config.ArmorTargetEnum;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** Afgør, om en tegnet entitet skal farves efter valget (andre eller alle). */
public final class ColorTargets {
  private ColorTargets() {}

  public static boolean allows(ArmorTargetEnum target, Object state) {
    if (target == ArmorTargetEnum.ALL) return true;
    if (!(state instanceof AvatarRenderState avatar)) return false;
    Minecraft minecraft = Minecraft.getInstance();
    boolean self = minecraft.player != null && avatar.id == minecraft.player.getId();
    return !self;
  }

  /** Blander en farve med hvid: 100 % = fuld farve, lavere = svagere, så materialet kan ses. */
  public static int blend(int rgb, int percent) {
    double s = Math.max(10, Math.min(100, percent)) / 100.0D;
    int r = (int) Math.round(255 + (((rgb >> 16) & 0xFF) - 255) * s);
    int g = (int) Math.round(255 + (((rgb >> 8) & 0xFF) - 255) * s);
    int b = (int) Math.round(255 + ((rgb & 0xFF) - 255) * s);
    return 0xFF000000 | (r << 16) | (g << 8) | b;
  }
}
