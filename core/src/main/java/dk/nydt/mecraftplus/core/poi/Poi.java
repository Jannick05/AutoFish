package dk.nydt.mecraftplus.core.poi;

/** Stederne under POIs. */
public enum Poi {
  // Cooldown i minutter, til stedet kan røves igen. Minerne: resetinterval.
  BANK("Banken", 45, false, 6, 6),
  DEPOT("Gym depot", 45, false, 7, 6),
  DETENTION("Eftersidning", 45, false, 6, 2),
  // Minerne skriver ikke noget i chatten: tidspunktet sættes i menuen. Intervallet er fast.
  MINE_SCHOOL("PVP mine Skolen", 55, true, 0, 7),
  MINE_GYM("PVP mine Gym", 120, true, 1, 7),
  // Aflæses fra et skilt; her gemmes tidspunktet for næste reset.
  MINE_BRICK("Murstensminen", 0, true, 2, 7);

  private final String title;
  private final int cooldownMinutes;
  private final boolean mine;

  /** Ikonets plads i ikonarket. */
  private final int iconX;
  private final int iconY;

  Poi(String title, int cooldownMinutes, boolean mine, int iconX, int iconY) {
    this.iconX = iconX;
    this.iconY = iconY;
    this.title = title;
    this.cooldownMinutes = cooldownMinutes;
    this.mine = mine;
  }

  public int iconX() {
    return this.iconX;
  }

  public int iconY() {
    return this.iconY;
  }

  /** Kort navn til widgetten. */
  public String shortTitle() {
    return switch (this) {
      case BANK -> "Bank";
      case DEPOT -> "Depot";
      case DETENTION -> "Efters.";
      case MINE_SCHOOL -> "Skole";
      case MINE_GYM -> "Gym";
      case MINE_BRICK -> "Mursten";
    };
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
