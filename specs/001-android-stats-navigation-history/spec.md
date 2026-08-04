# Feature Specification: Statisztika, navigáció és offline előzmények

**Feature Branch**: `001-android-stats-navigation-history`  
**Created**: 2026-08-04  
**Status**: Draft  
**Input**: Android APK visszajelzés: a pontfelvétel megfelelő; a Pontkomponensek jelentése legyen egyértelmű, a rögzített pontok legyenek pontosan visszanézhetők, a képernyőn lévő és az Android rendszer Vissza gombja működjön, továbbá legyen offline játékelőzmény.

## User Scenarios & Testing

### User Story 1 – Korábbi játékok offline visszanézése (Priority: P1)

Játékosként internetkapcsolat és bejelentkezés nélkül is meg akarom találni a korábban befejezett játékaimat, hogy visszanézhessem az eredményt és a rögzített pontokat.

**Why this priority**: Ez biztosítja, hogy a pontozó ne csak az aktuális játék közben, hanem később is használható feljegyzés legyen.

**Independent Test**: Repülő módban indítsunk és fejezzünk be egy játékot, indítsuk újra az alkalmazást, nyissuk meg az Előzményeket, majd ugyanazt a játékot és annak pontnaplóját.

**Acceptance Scenarios**:

1. **Given** legalább egy helyben tárolt befejezett játék van, **When** a felhasználó megnyitja az Előzményeket, **Then** a játék internetkapcsolat és fiók nélkül is látható.
2. **Given** több befejezett játék van, **When** megnyílik az Előzmények, **Then** azok befejezési vagy utolsó módosítási idő szerint, legújabb elöl jelennek meg.
3. **Given** egy előzmény látható, **When** a felhasználó megnyitja, **Then** eléri az eredményt, a játékosokat, az összpontokat és a teljes pontnaplót.
4. **Given** nincs befejezett játék, **When** megnyílik az Előzmények, **Then** egyértelmű üres állapot jelenik meg, nem hiba vagy végtelen betöltés.
5. **Given** az eszköz offline, **When** a felhasználó böngészi az előzményeket, **Then** nincs bejelentkezési vagy hálózati akadály, és minden helyi adat olvasható.

---

### User Story 2 – A rögzített pontok pontos ellenőrzése (Priority: P1)

Játékosként a statisztikán belül körönként és játékosonként pontosan látni akarom, mit rögzítettem, hogy az összpontszámot ellenőrizni tudjam.

**Why this priority**: Az összesített eredmény önmagában nem teszi auditálhatóvá az adatbevitelt.

**Independent Test**: Rögzítsünk egy `2+3+3` kört, egy passzt és egy `5+12` kört befejezési bónusszal; a pontnaplóban minden tétel, komponens és számított körösszeg egyezzen a bevitt értékekkel.

**Acceptance Scenarios**:

1. **Given** egy játék több rögzített körrel, **When** megnyílik a részletes eredmény, **Then** minden körnél látható a kör száma, a játékos neve, a komponensek eredeti sorrendje és a körösszeg.
2. **Given** egy kör `2+3+3`, **When** megjelenik a pontnapló, **Then** `2 + 3 + 3 = 8` formában vagy ezzel azonosan egyértelmű módon látható.
3. **Given** passz történt, **When** megjelenik a pontnapló, **Then** „Passz (0 pont)” látható, nem egy magyarázat nélküli nulla.
4. **Given** a játékos megkapta a befejezési bónuszt, **When** megjelenik az érintett kör, **Then** a +6 bónusz elkülönül a lerakás pontkomponenseitől, és a körösszeg tartalmazza azt.
5. **Given** BGG-ből importált játék csak játékosonkénti végösszeget tartalmaz, **When** megnyílik a részlet, **Then** „Importált végösszeg” látható, és a felület nem állítja, hogy ismeri a hiányzó köröket vagy komponenseket.
6. **Given** a pontnaplóban szereplő tételek, **When** játékosonként összeadjuk őket, **Then** az eredmény pontosan megegyezik a kijelzett játékos-végösszeggel.

---

### User Story 3 – A Pontkomponensek érthető statisztikája (Priority: P2)

Játékosként érteni akarom, hogy a Pontkomponensek táblázat számai mit jelentenek, hogy ne keverjem össze az előfordulások számát a megszerzett pontokkal.

**Why this priority**: A jelenlegi adatok hasznosak, de címke és magyarázat nélkül félreérthetők.

**Independent Test**: Egy `2+3+3` bevitel után a magyarázatból és a táblázatból legyen egyértelmű, hogy a 2-es egyszer, a 3-as kétszer fordult elő, és ez nem 1 illetve 2 pontot jelent.

**Acceptance Scenarios**:

1. **Given** megnyílik a Statisztika, **When** a felhasználó a Pontkomponensek részhez ér, **Then** rövid magyarázat közli: a táblázat az egyes rögzíthető értékek előfordulásainak számát mutatja játékosonként.
2. **Given** egy `2+3+3` kör, **When** a statisztika elkészül, **Then** az adott játékos 2-es gyakorisága eggyel, a 3-as gyakorisága kettővel nő.
3. **Given** egy 12 pontos Qwirkle-komponens, **When** a statisztika elkészül, **Then** az a 12-es érték egy előfordulásaként szerepel.
4. **Given** passz vagy befejezési bónusz történt, **When** a Pontkomponensek rész megjelenik, **Then** ezek külön, szövegesen azonosított sorban vagy összegzésben szerepelnek; a +6 nem jelenhet meg normál 6 pontos vonalként.
5. **Given** magyar vagy angol alkalmazásnyelv, **When** a statisztika megnyílik, **Then** a címkék és magyarázatok az alkalmazás nyelvén jelennek meg.

---

### User Story 4 – Következetes Vissza navigáció (Priority: P1)

Felhasználóként a képernyő Vissza gombjával és az Android rendszer vissza műveletével is az előző értelmes képernyőre akarok jutni, hogy ne ragadjak a Statisztikán és ne kerüljek navigációs hurokba.

**Why this priority**: A hibás alapnavigáció akadályozza az alkalmazás használatát.

**Independent Test**: Nyissuk meg a statisztikát az előzményekből, az eredménytábláról és egy játék befejezése után; mindkét vissza művelet minden útvonalon ugyanoda vezessen, ismételt Statisztika képernyő nélkül.

**Acceptance Scenarios**:

1. **Given** a Statisztika az Előzményekből nyílt meg, **When** a képernyő Vissza gombját megnyomják, **Then** az Előzmények jelenik meg, ugyanazzal a listapozícióval, ha az még helyreállítható.
2. **Given** ugyanez a helyzet, **When** az Android rendszer vissza műveletét használják (gomb vagy gesztus), **Then** ugyanaz történik, mint a képernyő Vissza gombjánál.
3. **Given** a Statisztika az Eredménytábláról nyílt meg, **When** bármely vissza művelet történik, **Then** az Eredménytábla jelenik meg.
4. **Given** egy játékot éppen befejeztek, **When** a Statisztikáról visszalépnek, **Then** a felhasználó a játéklistára vagy az Előzményekre jut; a már befejezett játék pontfelvevő képernyője nem nyílik meg újra.
5. **Given** a kezdőképernyő a navigációs gyökér, **When** az Android rendszer vissza művelete történik, **Then** a rendszer szokásos alkalmazáselhagyási viselkedése érvényesül, nem jön létre új kezdőképernyő-példány.

### Edge Cases

- Egy játék döntetlennel végződik.
- A játékos neve hosszú, ékezetes vagy a többi játékoséval vizuálisan hasonló.
- A játék sok körből áll; a pontnapló görgethető és nem vágja le a tartalmat.
- Egy kör több azonos komponenst tartalmaz.
- A játék csak passzokat, illetve nulla pontos kört is tartalmaz.
- Az alkalmazás folyamatát a rendszer bezárja, majd a felhasználó offline újraindítja.
- Szinkronizált és csak helyi játékok együtt szerepelnek; egy helyi játék egyszer jelenik meg.
- Törölt játék nem jelenik meg az előzményekben.
- Sérült vagy hiányzó játékazonosító esetén a részletképernyő biztonságosan visszatér a listára és érthető hibaüzenetet ad.

## Requirements

### Functional Requirements

- **FR-001**: A rendszernek külön, a kezdőképernyőről egyértelműen elérhető „Előzmények” nézetet KELL biztosítania.
- **FR-002**: Az Előzményeknek alapértelmezetten a nem törölt, befejezett játékokat KELL megjelenítenie, legújabb módosítás szerint csökkenő sorrendben.
- **FR-003**: A helyileg már eltárolt befejezett játékoknak alkalmazás-újraindítás és hálózatvesztés után is elérhetőknek KELL maradniuk.
- **FR-004**: Az előzmények olvasásához NEM KELLHET fiók, bejelentkezés vagy működő szerverkapcsolat.
- **FR-005**: Egy előzménylista-elemnek legalább a dátumot, a játékosokat, a végösszegeket és a játék állapotát KELL mutatnia.
- **FR-006**: Egy befejezett játék részletének minden tárolt kört és annak játékosát, körszámát, időrendhelyes komponenseit és körösszegét KELL mutatnia.
- **FR-007**: A passzt és a +6 befejezési bónuszt a normál pontkomponensektől eltérő, egyértelmű címkével KELL megjeleníteni.
- **FR-008**: A megjelenített körökből számolt játékos-végösszegnek meg KELL egyeznie az eredmény és a játéklista végösszegével.
- **FR-009**: A Pontkomponensek részt előfordulás-statisztikaként KELL megnevezni vagy közvetlenül így KELL magyarázni.
- **FR-010**: A statisztikának az 1, 2, 3, 4, 5 és 12 normál komponensek játékosonkénti előfordulását KELL mutatnia, továbbá a passzokat és befejezési bónuszokat félreérthetetlenül elkülönítve KELL összesítenie.
- **FR-011**: BGG-import esetén a rendszernek meg KELL különböztetnie az importált végösszeget a ténylegesen ismert körszintű pontoktól.
- **FR-012**: A képernyőn lévő Vissza és az Android rendszer vissza műveletének azonos navigációs eredményt KELL adnia.
- **FR-013**: A navigációnak meg KELL őriznie a belépési kontextust: előzményrészletből az Előzményekbe, eredménytábláról az Eredménytáblára kell visszatérni.
- **FR-014**: Befejezett játékból visszalépve a rendszer NEM mutathat újra aktív pontfelviteli képernyőt, és NEM hozhat létre Statisztika–Játék navigációs hurkot.
- **FR-015**: A felület új szövegeit magyarul és angolul is biztosítani KELL.
- **FR-016**: A meglévő pontfelvételi szabályokat és a már tárolt játékadatokat változatlanul meg KELL őrizni.
- **FR-017**: Az előzményből indított törlés előtt megerősítést KELL kérni; törlés után az elem nem jelenhet meg a helyi előzményben.

### Key Entities

- **Játék**: Azonosító, állapot, forrás, létrehozási és módosítási idő, aktuális kör, játékosok, esetleges befejezési bónusz és törlési jelző.
- **Játékos**: Egy játék résztvevője, stabil sorrenddel és névvel.
- **Körbejegyzés**: Egy játékos egy adott körben rögzített pontozási eseménye, időbélyeggel.
- **Pontkomponens**: A körbejegyzés rendezett eleme; normál vonalérték, befejezési bónusz vagy importált végösszeg.
- **Előzménylista-elem**: A helyben tárolt befejezett játék olvasási nézete, amelyből a részletes eredmény megnyitható.

## Assumptions

- Az „előzmények” a befejezett játékokat jelenti; a folyamatban lévő játékok továbbra is a kezdőképernyőn folytathatók.
- A meglévő Room-adatbázis a helyi, offline hiteles adatforrás; a szerveres szinkron opcionális kiegészítés.
- A már tárolt adatséma elegendő a kért részletekhez, ezért a funkció önmagában nem igényel adatvesztéssel járó migrációt.
- A statisztikai gyakoriság egy komponens előfordulásainak számát jelenti, nem az értékek összegét és nem a körök számát.
- A specifikáció nem változtat a Qwirkle pontozási szabályain vagy a pontfelvétel jelenlegi működésén.

## Success Criteria

### Measurable Outcomes

- **SC-001**: A tesztelők 100%-ban meg tudnak nyitni egy korábban befejezett helyi játékot repülő módban, alkalmazás-újraindítás után.
- **SC-002**: Az előkészített tesztjátékok 100%-ánál a pontnapló összege megegyezik a kijelzett játékos-végösszegekkel.
- **SC-003**: A meghatározott összes navigációs útvonalon a képernyő és a rendszer Vissza művelete ugyanarra a célképernyőre jut, hurok és működésképtelen gomb nélkül.
- **SC-004**: Öt használhatósági tesztelőből legalább négy külső magyarázat nélkül helyesen meg tudja mondani, mit jelent egy Pontkomponensek cella.
- **SC-005**: Magyar és angol nyelven nincs hiányzó vagy technikai kulcsként megjelenő új feliratszöveg.

## Out of Scope

- A pontfelviteli gombok és pontszabályok újratervezése.
- Felhőfiók vagy szerverkapcsolat kötelezővé tétele.
- BGG-ből nem elérhető körszintű adatok kitalálása vagy visszakövetkeztetése.
- Törölt játékok lomtára vagy visszaállítása.
- Új megosztási formátum és új grafikonfajta.
