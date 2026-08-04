# Implementation Plan: Statisztika, navigáció és offline előzmények

**Branch**: `001-android-stats-navigation-history` | **Date**: 2026-08-04 | **Spec**: [spec.md](spec.md)

## Summary

A meglévő Room-adatokra építve külön offline Előzmények képernyő készül a befejezett játékokhoz. A Statisztika képernyő magyarázott gyakorisági statisztikát és teljes, körönkénti pontnaplót kap. A fragment-navigációt egységes, visszalépési kontextust megőrző megoldás rendezi, hogy a képernyőgomb és az Android rendszer vissza művelete azonos eredményt adjon.

## Technical Context

**Language/Version**: Java 17  
**Primary Dependencies**: AndroidX AppCompat/Fragment, Material 3, RecyclerView, Room 2.8.3, View Binding  
**Storage**: Helyi Room SQLite adatbázis; opcionális meglévő szerveres szinkron  
**Testing**: JUnit 4, Robolectric, AndroidX Test, Espresso, Room testing  
**Target Platform**: Android API 23–36  
**Project Type**: Natív Android kliens Java + XML Views; a szerver nem változik  
**Performance Goals**: 100 helyi játék listája és egy 500 körös játék részlete felhasználó számára azonnalinak érződően jelenjen meg  
**Constraints**: Offline-first; nincs kötelező bejelentkezés; meglévő adatok megőrzése; magyar és angol felület  
**Scale/Scope**: 1 új listaútvonal, 1 kibővített részletképernyő, közös navigációs javítás, célzott unit és instrumentációs tesztek

## Constitution Check

A projektben jelenleg nincs `.specify/memory/constitution.md`. E terv ezért a repó látható elveit tekinti kapunak:

- **Offline-first**: PASS – az Előzmények elsődlegesen Room-adatból olvas.
- **Meglévő adatok védelme**: PASS – sémaváltás várhatóan nem szükséges.
- **Lokalizáció**: PASS – minden új felirat `values` és `values-hu` erőforrásba kerül.
- **Tesztelhetőség**: PASS – repository/presentation unit és navigációs instrumentációs tesztek készülnek.
- **Szerver kompatibilitás**: PASS – API-szerződés módosítása nem szükséges.

## Project Structure

### Documentation (this feature)

```text
specs/001-android-stats-navigation-history/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── tasks.md
```

### Source Code (affected areas)

```text
app/src/main/java/hu/afi/qwirklescore/
├── MainActivity.java
├── data/
│   ├── GameDao.java
│   ├── GameDetails.java
│   └── GameRepository.java
└── ui/
    ├── HomeFragment.java
    ├── HistoryFragment.java             # új
    ├── HistoryAdapter.java              # új vagy a GameAdapter célzott újrahasználata
    ├── StatsFragment.java
    └── GamePresentation.java

app/src/main/res/
├── layout/fragment_home.xml
├── layout/fragment_history.xml          # új
├── layout/fragment_stats.xml
├── layout/item_game.xml                 # lehet újrahasználni
├── values/strings.xml
└── values-hu/strings.xml

app/src/test/java/hu/afi/qwirklescore/
├── data/GameRepositoryTest.java
└── ui/GamePresentationTest.java         # új

app/src/androidTest/java/hu/afi/qwirklescore/
└── MainActivityTest.java
```

**Structure Decision**: A kliens meglévő rétegeit és Java/XML Views megoldását kell folytatni. Új architekturális keretrendszer bevezetése ehhez a javításhoz nem indokolt.

## Design

### 1. Offline előzmény-lekérdezés

- A DAO kapjon külön lekérdezést a `COMPLETED`, nem törölt játékokra, `updatedAt DESC` rendezéssel.
- A repository adjon szemantikusan egyértelmű `listCompletedGames()` műveletet.
- A kezdőképernyőn külön „Előzmények” belépési pont legyen; a folyamatban lévő játékok maradjanak közvetlenül folytathatók.
- Az Előzmények lista kizárólag a helyi adatbázis eredményére várjon; szinkronhiba ne blokkolja.

### 2. Pontnapló és komponensstatisztika

- A prezentációs réteg állítson elő strukturált, tesztelhető sorokat, ne a Fragmentben épüljön üzleti logika.
- A pontnapló időrendje: körszám, azon belül a tárolt eseménysorrend.
- Normál komponensek: például `2 + 3 + 3 = 8`.
- Passz: `Passz (0 pont)` / `Pass (0 points)`.
- Befejezés: például `5 + 12 + 6 befejezési bónusz = 23`.
- BGG_TOTAL: `Importált végösszeg: 83`, körszintű részletek állítása nélkül.
- A gyakorisági rész táblázatszerű, képernyőolvasóval is érthető címkéket kap; a passz és bónusz külön összesítés.

### 3. Navigáció

- Egyetlen Activity marad, fragment back stackkel.
- Minden nem gyökér képernyő ugyanazt a visszalépési műveletet használja; a saját Vissza gomb delegáljon az Activity rendszer-vissza kezelésére.
- Befejezéskor a pontfelviteli cél kerüljön ki a visszaútból, vagy a Statisztika olyan explicit visszatérési célt kapjon, amely a játéklistára/előzményekhez visz.
- A Statisztika normál megnyitásakor a back stack őrizze az eredeti képernyőt.
- Forgatás és process recreation után az Android FragmentManager állapota maradjon a forrás igazsága; ne épüljön kézzel párhuzamos navigációs állapot.

## Verification Strategy

1. Repository unit teszt: csak befejezett, nem törölt játékok; helyes rendezés.
2. Prezentációs unit teszt: ismételt komponens, passz, bónusz, importált végösszeg, végösszeg-egyezés.
3. Instrumentációs teszt: Előzmények → Statisztika → UI Vissza és rendszer Vissza.
4. Instrumentációs teszt: Játék befejezése → Statisztika → Vissza, hurok nélkül.
5. Kézi smoke teszt repülő módban és alkalmazás-újraindítás után.
6. `testDebugUnitTest`, `connectedDebugAndroidTest` (elérhető emulátoron), `lintDebug`, `assembleDebug`.

## Risks and Mitigations

- **Régi back stack elemek visszanyitják a befejezett játékot**: befejezési tranzakció célzott back-stack takarítása és navigációs teszt.
- **Nagy pontnapló túlzsúfolja a Statisztikát**: elkülönített, görgethető szekció és újrahasznosítható listasorok.
- **BGG-import félrevezető részleteket mutat**: a `BGG_TOTAL` külön ága és explicit „csak végösszeg” szöveg.
- **Szöveg-összefűzés rontja a lokalizációt**: formázott string resource-ok használata.
- **A lista és a részlet összege eltér**: ugyanazon domain-összesítő használata és invariáns teszt.

## Complexity Tracking

Nincs indokolt eltérés a fenti kapuktól. Adatbázis-migrációt csak akkor szabad hozzáadni, ha implementáció közben bizonyíthatóan hiányzó perzisztált mező szükséges.
