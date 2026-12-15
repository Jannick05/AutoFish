# MeCraft+

LabyMod 4-addon til MeCraft.dk (Minecraft 1.21.11, Fabric + LabyFabric). Forfatter: Nydt.

## Funktioner
- **AutoFish:** hal ind ved bid, skift mellem Lure 3-stang og normal stang, kast igen, tæller i HUD.
- **Farver:** farvekoder armor (Protection) og sword (Sharpness) på spillere, i inventory, i item frames og i hånden.

## Projektstruktur
```
core/        LabyMod API (ingen Minecraft-kode)
  config/        MeCraftPlusConfiguration + AutoFish- og Farver-indstillinger
    materials/   Farver pr. materiale (Leather, Iron, Diamond) med standardfarver
  autofish/      Statistik og tænd/sluk-tast
  hud/           HUD-widget
game-runner/src/shared/   Minecraft-kode (1.21.11)
  autofish/      AutoFishController: fiskeflow
  colors/        Farvelogik: armor, sword, inventory, kant
  mixins/        Mixins ind i Minecraft
```
Internt navn: `mecraftplus`. Pakke: `dk.nydt.mecraftplus`.

## Byg
```
JAVA_HOME=<jdk-21> ./gradlew createReleaseJar -Pnet.labymod.minecraft-versions=1.21.11
```
Brug ikke `clean`. Resultat: `build/libs/mecraftplus-release.jar`.
