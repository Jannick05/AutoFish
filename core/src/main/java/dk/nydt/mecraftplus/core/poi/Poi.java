package dk.nydt.mecraftplus.core.poi;

/** Stederne under POIs. */
public enum Poi {
  // Cooldown i minutter, til stedet kan røves igen. Minerne: resetinterval.
  BANK("Banken", 45, false),
  DEPOT("Gym depot", 45, false),
  DETENTION("Eftersidning", 45, false),
  // Minerne skriver ikke noget i chatten: tidspunktet sættes i menuen. Intervallet er fast.
  MINE_SCHOOL("PVP mine Skolen", 55, true),
  MINE_GYM("PVP mine Gym", 120, true);

  private final String title;
  private final int cooldownMinutes;
  private final boolean mine;

  Poi(String title, int cooldownMinutes, boolean mine) {
    this.title = title;
    this.cooldownMinutes = cooldownMinutes;
    this.mine = mine;
  }

  public String title() {
    return this.title;
  }

  public int cooldownMinutes() {
    return this.cooldownMinutes;
  }

  public boolean mine() {
    return this.mine;
  }
}
