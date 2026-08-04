# Quickstart: kézi elfogadási ellenőrzés

## Előkészítés

1. Telepítsd a debug APK-t tiszta alkalmazásadattal.
2. Hozz létre két játékost: Anna és Béla.
3. Rögzítsd sorban:
   - Anna: `2+3+3` → 8 pont
   - Béla: passz → 0 pont
   - Anna: `12` → 12 pont
   - Béla: `5`, majd Befejezés → 11 pont a +6 bónusszal
4. Ellenőrizd, hogy a játék befejezett állapotú.

## Statisztika és pontnapló

- Az eredmény Anna 20, Béla 11.
- A rögzített pontok között pontosan látszik:
  - Anna, 1. kör: `2 + 3 + 3 = 8`
  - Béla, 1. kör: `Passz (0 pont)`
  - Anna, 2. kör: `12 = 12`
  - Béla, 2. kör: `5 + 6 befejezési bónusz = 11`
- A komponensgyakoriság Annánál: 2 → 1, 3 → 2, 12 → 1.
- A komponensgyakoriság Bélánál: 5 → 1, passz → 1, befejezési bónusz → 1.
- A képernyő elmagyarázza, hogy a számok előfordulásokat jelentenek.

## Előzmények offline

1. Kapcsold be a repülő módot.
2. Zárd be teljesen, majd indítsd újra az alkalmazást.
3. Nyisd meg az Előzményeket.
4. A tesztjáték legyen látható és megnyitható, minden fenti adattal.

## Vissza navigáció

1. Előzmények → játék részlete → képernyő Vissza: Előzmények.
2. Előzmények → játék részlete → Android rendszer Vissza: Előzmények.
3. Aktív játék → Eredménytábla → Statisztika → Vissza: Eredménytábla.
4. Játék befejezése → Statisztika → Vissza: játéklista vagy Előzmények; a pontfelvitel nem jelenik meg újra.
5. Ismételd meg gombos és gesztusos rendszer-navigációval, ha az eszköz támogatja.

## Automatizált ellenőrzés

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
.\gradlew.bat connectedDebugAndroidTest
```

A `connectedDebugAndroidTest` futtatásához elindított emulátor vagy csatlakoztatott eszköz szükséges.
