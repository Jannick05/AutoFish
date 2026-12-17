package dk.nydt.mecraftplus.core.poi;

/** Stederne under POIs. */
public enum Poi {
  // Cooldown i minutter, til stedet kan røves igen. 0 = ikke kendt endnu.
  BANK("Banken", 0, false),
  DEPOT("Gym depot", 0, false),
  DETENTION("Eftersidning", 0, false),
  // Minerne skriver ikke noget i chatten: tidspunkt og interval sættes i menuen.
  MINE_SCHOOL("PVP mine Skolen", 0, true),
  MINE_GYM("PVP mine Gym", 0, true);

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
