package dk.nydt.mecraftplus.core.config.materials;

/** Standardfarver for LeatherColors (alle forskellige fra de andre materialer). */
public class LeatherColors extends ArmorMaterialColorSubConfiguration {
  public LeatherColors() {
    super(0xFFF000, 0xFF8000, 0xFF0000, 0xFF00C8);
    this.enabled().set(false);
  }
}
