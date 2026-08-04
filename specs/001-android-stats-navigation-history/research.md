# Research: Statisztika, navigáció és offline előzmények

## Meglévő viselkedés

- A `GameRepository.listGames()` már Room-adatbázisból olvas, és aktív, illetve befejezett játékokat együtt ad vissza.
- A `GameDao.listGames()` kiszűri a törölt elemeket, az aktívakat előre, majd `updatedAt DESC` szerint rendezi.
- A `GamePresentation.componentStats()` az 1, 2, 3, 4, 5 és 12 értékű `LINE` komponensek darabszámát számolja játékosonként. Nem mutat körösszeget, passzt, befejezési bónuszt vagy importált végösszeget.
- A részletes körpontok már tárolva vannak: `TurnEntity` + sorrendezett `ScoreComponentEntity` rekordok.
- A Statisztika képernyő saját Vissza gombja közvetlenül `popBackStack()`-et hív; a rendszer vissza útvonala a FragmentManager állapotától függ.
- Befejezéskor a Játék képernyő fölé új Statisztika kerül. Emiatt visszalépéskor egy már befejezett játék képernyője maradhat a veremben, ami hibás vagy hurkoló útvonalat eredményezhet.

## Döntések

### D1 – Külön Előzmények képernyő

**Decision**: A befejezett játékok külön, kezdőképernyőről elérhető nézetet kapnak.

**Rationale**: Bár a jelenlegi vegyes játéklista technikailag megőrzi a játékokat, nem ad egyértelmű mentális modellt az aktív játékok folytatása és a lezárt játékok visszanézése között.

**Alternative rejected**: Csak „Befejezve” címke a meglévő vegyes listán. Ez nem teljesíti egyértelműen a külön history iránti igényt.

### D2 – A Room a helyi előzmények elsődleges forrása

**Decision**: Az előzményképernyő közvetlenül a Room repository-ból olvas; a szinkron csak háttérben egészítheti ki az adatokat.

**Rationale**: A repó eleve offline-first, és a szükséges adatok már helyben vannak. Ez teljesíti a fiók- és hálózatfüggetlenséget.

### D3 – Két külön fogalom a Statisztikán

**Decision**: A „Pontértékek előfordulása” gyakorisági összesítés és a „Rögzített pontok” eseménynapló külön szekció.

**Rationale**: Az egyik elemzési nézet, a másik auditnapló. Összevonásuk továbbra is félreérthető lenne.

### D4 – A vissza művelet közös kezelése

**Decision**: A képernyő saját gombja ugyanazt az Activity back-dispatch mechanizmust használja, mint a rendszer gombja/gesztusa.

**Rationale**: Így egyetlen navigációs szabályt kell tesztelni, és nem térhet el a két viselkedés.

### D5 – Befejezés után nincs visszaút a pontfelvitelhez

**Decision**: A befejezési navigáció eltávolítja vagy átugorja a befejezett játék pontfelviteli képernyőjét.

**Rationale**: A befejezett játék állapota már nem szerkeszthető a pontfelviteli képernyőn; visszanyitása érvénytelen állapotot és hurkot okozhat.

## Nem igényel további tisztázást

- Az előzmények a befejezett játékokra vonatkoznak.
- A normál pontkomponens-gyakoriság az előfordulások darabszáma.
- A passz nulla pont, a befejezési bónusz külön +6, a BGG-import pedig csak végösszeg lehet.
- A magyar és angol lokalizáció a meglévő terméktulajdonság része.
