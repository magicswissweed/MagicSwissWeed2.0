# MagicSwissWeed

Setup und Start: `README.md`. Details: `backend/README.md`, `frontend/README.md`, `docs/`.

## Konventionen

- **Schichten im Backend:** `ApiController` → `ApiService` → `Dao` (Interface, implementiert vom `Repository` mit jOOQ).
- **API-Änderungen** beginnen in `backend/src/main/resources/api/`, in der Datei des Bereichs (Regeln:
  `backend/README.md`). Danach Backend- und Frontend-Code generieren (`openApiGenerateSpring` und
  `openApiGenerateReact`, immer beide) und einchecken. Backend und Frontend gemeinsam deployen.
- **DB-Änderungen** brauchen eine neue Flyway-Migration in `backend/src/main/resources/db/migration/` und neu
  generierten, eingecheckten jOOQ-Code (`generateJooq`). Bestehende Migrationen nie ändern.
- **Generierten Code** (`backend/src/generated/`, `frontend/src/gen/`) nie von Hand ändern.
- **Externe Datenquellen** liegen pro Anbieter unter `com.aa.msw.source`. Sample- und Forecast-Fetcher haben dort je ein
  Interface, eine `Impl` und einen `Mock` für Tests.
- **Neue Kommentare** sollten wenn immer möglich verhindert werden und durch klare Namensgebung bei Variablen und
  Methoden ersetzt werden. Falls es den Code verständlicher macht, Teile des Codes auslagern in eigene Variable oder
  Methode mit klarem Namen.
