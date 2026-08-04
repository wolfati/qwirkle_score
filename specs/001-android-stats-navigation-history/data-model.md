# Data Model: Statisztika, navigáció és offline előzmények

## Meglévő perzisztált entitások

### GameEntity (`games`)

Az előzménybe kerülés feltétele:

- `status = COMPLETED`
- `deleted = false`

Rendezési kulcs: `updatedAt DESC`. A jelenlegi modell megtartandó; új mező nem szükséges.

### PlayerEntity (`players`)

- `gameId` kapcsolja a játékhoz.
- `position` határozza meg a stabil megjelenítési sorrendet.
- `name` kerül a listára, eredménybe és pontnaplóba.

### TurnEntity (`turns`)

- Egy játékos egy körben rögzített eseménye.
- Megjelenítési sorrend: `roundNumber`, majd `createdAt`.
- A naplóban a játékos a `playerId` kapcsolaton keresztül jelenik meg.

### ScoreComponentEntity (`score_components`)

- A komponensek sorrendjét a `position` adja.
- `LINE`: normál 0, 1, 2, 3, 4, 5 vagy 12 érték; a 0 passzként jelenik meg.
- `END_BONUS`: külön +6 befejezési bónusz.
- `BGG_TOTAL`: importált játékos-végösszeg, nem normál körkomponens.

## Származtatott olvasási modellek

### HistoryItem

Nem perzisztált, UI-nak szánt nézet:

- `gameId`
- megjelenített dátum (`updatedAt`)
- forrás (`LOCAL`, `SERVER`, `BGG`)
- játékosnév és végösszeg párok
- állapot

### ScoreLogRow

Nem perzisztált, egy tárolt kör megjelenítési modellje:

- `turnId`
- `roundNumber`
- `playerName`
- rendezett normál komponensek
- `isPass`
- `hasEndBonus`
- opcionális `importedTotal`
- `turnTotal`
- lokalizált megjelenítési szöveg vagy strukturált mezők a UI számára

### ComponentFrequency

- játékosonkénti számlálók: `1`, `2`, `3`, `4`, `5`, `12`
- `passCount`
- `endBonusCount`
- a `BGG_TOTAL` nem növeli egyik normál számlálót sem

## Invariánsok

1. Egy normál kör összege a komponensek összege, beleértve az esetleges `END_BONUS` értéket.
2. A játékos végösszege a hozzá tartozó összes kör összege.
3. Az előfordulás-statisztika csak a megfelelő komponensfajtát számolja.
4. `END_BONUS` nem minősül 6-os normál vonalpontnak.
5. `BGG_TOTAL` önmagában végösszeg, és nem bizonyít ismert körszintű bontást.
6. Törölt játék nem jelenik meg az előzményekben.

## Migráció

Ehhez a funkcióhoz nem tervezett Room sémamigráció. Ha implementációkor mégis új perzisztált mező merül fel, külön migrációs terv, sémaexport és régi adatbázissal végzett teszt kötelező; destruktív migráció nem elfogadható.
