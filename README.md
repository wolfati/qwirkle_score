# Qwirkle Score

![CI](https://github.com/wolfati/qwirkle_score/actions/workflows/ci.yml/badge.svg)

Offline-first, nem hivatalos Qwirkle-pontozó Androidra. A kliens natív Java és XML Views alapú, a választható többkészülékes szinkront Java Spring Boot és PostgreSQL szolgálja ki.

## Funkciók

- 2–6 játékos, több párhuzamosan félbehagyható játék.
- Gyors komponensalapú pontozás: 1–5, 12, passz és +6 befejezési bónusz.
- Automatikus offline mentés, eredményszerkesztés, előzmények, megosztás és statisztika.
- Magyar és angol felület, világos és sötét téma.
- Opcionális e-mailes fiók és konfliktusbiztos szerveres szinkron.
- BGG-játékalkalmak importja; szabályos kézi átadás a BGG Log Play felületének.

## Követelmények

- Android Studio API 36 SDK-val és JDK 17-tel.
- A szerverhez Docker Desktop, vagy JDK 17 + PostgreSQL 17.
- Éles BGG-importhoz jóváhagyott `BGG_APPLICATION_TOKEN`.

## Android build

Windows PowerShellben:

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

Az APK helye: `app/build/outputs/apk/debug/app-debug.apk`.

Az emulátor debug buildje alapból a `http://10.0.2.2:8080` szervert használja. Más fejlesztői szerver:

```powershell
.\gradlew.bat assembleDebug -PdebugSyncBaseUrl=https://dev.example.com
```

Release szerver beállítása:

```powershell
.\gradlew.bat assembleRelease -PsyncBaseUrl=https://sync.example.com
```

A release manifest tiltja a titkosítatlan HTTP-t. Az application ID `hu.afi.qwirklescore`; a debug változat az elkülönítés miatt `.debug` utótagot kap.

## Szerver indítása

Hozz létre egy legalább 32 bájtos titkot, majd buildeld és indítsd a konténereket:

```powershell
$env:JWT_SECRET='csereld-le-egy-hosszu-veletlen-eles-titokra-123456'
$env:BGG_APPLICATION_TOKEN='a-jovahagyott-bgg-token'
.\gradlew.bat :server:clean :server:test :server:bootJar --build-cache
docker compose up --build
```

Az API a `http://localhost:8080`, a health check a `http://localhost:8080/actuator/health` címen érhető el. A PostgreSQL-adatokat a `qwirkle_pgdata` Docker volume tartja meg.

Éles környezetben kötelező:

- erős, egyedi `JWT_SECRET`;
- HTTPS reverse proxy;
- saját adatbázis-jelszó;
- rendszeres PostgreSQL-mentés;
- a BGG token kizárólag szerveroldali secretként történő tárolása.

## API

| Metódus | Útvonal | Leírás |
|---|---|---|
| `POST` | `/api/v1/auth/register` | E-mailes fiók létrehozása |
| `POST` | `/api/v1/auth/login` | Bejelentkezés |
| `POST` | `/api/v1/auth/refresh` | Refresh token forgatása |
| `POST` | `/api/v1/auth/logout` | Refresh token visszavonása |
| `POST` | `/api/v1/sync/push` | Helyi játékverziók idempotens feltöltése |
| `GET` | `/api/v1/sync/pull?cursor=…` | Növekményes változásletöltés |
| `GET` | `/api/v1/bgg/plays?username=…` | Qwirkle-játékok gyorsítótárazott BGG-importja |

## GitHub Actions

A `.github/workflows/ci.yml` minden pull requestnél, a `main` ágra történő pushnál és kézi indításkor fut.

- Android: unit teszt, lint és debug APK build.
- A `main` sikeres buildje a `continuous` prerelease-ben közvetlenül letölthető, telepíthető `qwirkle-score-debug.apk` fájlt frissíti: [APK letöltése](https://github.com/wolfati/qwirkle_score/releases/download/continuous/qwirkle-score-debug.apk).
- Backend: Gradle-alapú unit/integrációs teszt, Flyway-validáció, Docker Compose-validáció és image build.
- A Gradle dependency- és build cache az Android- és backend-jobban is engedélyezett.
- A BGG-tesztek mockolt XML-t használnak. Az opcionális kézi smoke checkhez `BGG_APPLICATION_TOKEN` repository secret adható meg.

## Védjegy és BGG

Qwirkle Score is an unofficial scoring companion. QWIRKLE is a registered trademark of MindWare Corporation. This project is not affiliated with, endorsed by, or sponsored by MindWare.

A BoardGameGeek XML API használatakor be kell tartani a [BGG API feltételeit](https://boardgamegeek.com/using_the_xml_api), és publikus alkalmazásban fel kell tüntetni a „Powered by BoardGameGeek” hivatkozást. A hivatalos API jelenleg nem támogat új játékalkalom írását, ezért az alkalmazás nem használ dokumentálatlan feltöltési végpontot.
