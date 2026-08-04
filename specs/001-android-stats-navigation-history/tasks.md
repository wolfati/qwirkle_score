# Tasks: Statisztika, navigáció és offline előzmények

**Input**: [spec.md](spec.md), [plan.md](plan.md), [research.md](research.md), [data-model.md](data-model.md)  
**Tests**: A regresszióveszély miatt unit és instrumentációs tesztek kötelezők.

## Phase 1 – Alapok

- [ ] T001 Ellenőrizd a jelenlegi navigációs útvonalakat és rögzíts reprodukciós tesztet a hibás Statisztika-visszalépéshez az `app/src/androidTest/java/hu/afi/qwirklescore/MainActivityTest.java` fájlban.
- [ ] T002 [P] Add hozzá az új angol feliratokat az `app/src/main/res/values/strings.xml` fájlhoz.
- [ ] T003 [P] Add hozzá az új magyar feliratokat az `app/src/main/res/values-hu/strings.xml` fájlhoz.

## Phase 2 – Offline előzmények (User Story 1, P1)

- [ ] T004 [US1] Írj sikertelen repository teszteket a befejezett/nem törölt szűrésre és `updatedAt DESC` rendezésre az `app/src/test/java/hu/afi/qwirklescore/data/GameRepositoryTest.java` fájlban.
- [ ] T005 [US1] Adj célzott completed-games lekérdezést az `app/src/main/java/hu/afi/qwirklescore/data/GameDao.java` fájlhoz.
- [ ] T006 [US1] Adj `listCompletedGames()` műveletet az `app/src/main/java/hu/afi/qwirklescore/data/GameRepository.java` fájlhoz.
- [ ] T007 [P] [US1] Készíts Előzmények layoutot az `app/src/main/res/layout/fragment_history.xml` fájlban, listával és üres állapottal.
- [ ] T008 [US1] Készíts `HistoryFragment` osztályt az `app/src/main/java/hu/afi/qwirklescore/ui/HistoryFragment.java` fájlban.
- [ ] T009 [US1] Használd újra vagy specializáld a játéklista adapterét az előzmény metaadatainak megjelenítésére az `app/src/main/java/hu/afi/qwirklescore/ui/GameAdapter.java` vagy új `HistoryAdapter.java` fájlban.
- [ ] T010 [US1] Adj Előzmények belépési pontot az `app/src/main/res/layout/fragment_home.xml` és `app/src/main/java/hu/afi/qwirklescore/ui/HomeFragment.java` fájlokhoz.
- [ ] T011 [US1] Regisztráld az Előzmények navigációját az `app/src/main/java/hu/afi/qwirklescore/MainActivity.java` fájlban.
- [ ] T012 [US1] Adj instrumentációs tesztet az üres állapotra, a lista megnyitására és offline újranyitásra az `app/src/androidTest/java/hu/afi/qwirklescore/MainActivityTest.java` fájlban.

**Checkpoint**: A befejezett játékok repülő módban, újraindítás után megnyithatók.

## Phase 3 – Pontnapló és érthető statisztika (User Stories 2–3)

- [ ] T013 [US2] Írj prezentációs unit teszteket az ismételt komponensekre, passzra, +6 bónuszra, BGG végösszegre és végösszeg-egyezésre az `app/src/test/java/hu/afi/qwirklescore/ui/GamePresentationTest.java` fájlban.
- [ ] T014 [US3] Írj unit teszteket az 1–5/12 előfordulások, passzok és bónuszok játékosonkénti számlálására ugyanebben a tesztfájlban.
- [ ] T015 [US2] Vezess be strukturált pontnapló-prezentációt az `app/src/main/java/hu/afi/qwirklescore/ui/GamePresentation.java` fájlban.
- [ ] T016 [US3] Cseréld a magyarázat nélküli komponensszöveget lokalizálható, címkézett gyakorisági prezentációra az `app/src/main/java/hu/afi/qwirklescore/ui/GamePresentation.java` fájlban.
- [ ] T017 [P] [US2] Bővítsd a Statisztika elrendezést „Rögzített pontok” szakasszal az `app/src/main/res/layout/fragment_stats.xml` fájlban.
- [ ] T018 [US2] Kösd be a pontnaplót és az új gyakorisági nézetet az `app/src/main/java/hu/afi/qwirklescore/ui/StatsFragment.java` fájlban.
- [ ] T019 [US2] Ellenőrizd hosszú játék, hosszú nevek és képernyőolvasó esetén a görgetést és tartalomleírásokat.

**Checkpoint**: A részletből minden tárolt pont reprodukálható, a gyakoriság jelentése önmagában érthető.

## Phase 4 – Vissza navigáció (User Story 4, P1)

- [ ] T020 [US4] Egységesítsd a képernyő-vissza és rendszer-vissza kezelést az `app/src/main/java/hu/afi/qwirklescore/MainActivity.java`, `StatsFragment.java` és `ScoreboardFragment.java` fájlokban.
- [ ] T021 [US4] Javítsd a befejezés utáni navigációt úgy, hogy a lezárt `GameFragment` ne maradjon érvényes visszatérési cél az `app/src/main/java/hu/afi/qwirklescore/ui/GameFragment.java` és `MainActivity.java` fájlokban.
- [ ] T022 [US4] Őrizd meg a normál belépési kontextust az Előzmények → Statisztika és Eredménytábla → Statisztika útvonalakon.
- [ ] T023 [US4] Bővítsd az instrumentációs teszteket mindkét vissza műveletre, mindhárom belépési útvonalon az `app/src/androidTest/java/hu/afi/qwirklescore/MainActivityTest.java` fájlban.

**Checkpoint**: Nincs működésképtelen Vissza gomb, eltérő rendszer-vissza vagy Statisztika–Játék hurok.

## Phase 5 – Minőség és átadás

- [ ] T024 [P] Futtasd a magyar és angol felület kézi ellenőrzését a `quickstart.md` szerint.
- [ ] T025 [P] Futtasd a repülő mód + process restart elfogadási próbát a `quickstart.md` szerint.
- [ ] T026 Futtasd: `.\gradlew.bat testDebugUnitTest lintDebug assembleDebug`.
- [ ] T027 Futtasd elérhető Android eszközön/emulátoron: `.\gradlew.bat connectedDebugAndroidTest`.
- [ ] T028 Vesd össze az implementációt az összes FR és SC ponttal, és dokumentáld az esetleges eltéréseket a feature könyvtárban.

## Dependencies

- T004 → T005 → T006 → T008 → T012
- T002 és T003 → T008, T016, T018
- T013 → T015 → T018
- T014 → T016 → T018
- T001 → T020 → T021 → T023
- T008 és T011 → T022 → T023
- Minden implementációs feladat → T024–T028

## Parallel Opportunities

- T002 és T003 párhuzamosan végezhető.
- T004, T007 és T013–T014 egymástól függetlenül elkezdhető.
- T024 és T025 külön eszközön párhuzamosan ellenőrizhető.
