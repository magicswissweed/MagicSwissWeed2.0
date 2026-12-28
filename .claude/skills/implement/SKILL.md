---
name: implement
description: >-
  Setzt ein spezifiziertes GitHub-Issue end-to-end um: Issue und Abhängigkeiten prüfen, Spec gegen
  den Code verifizieren, in einem eigenen Worktree in kleinen, reviewbaren Commits umsetzen, mit
  einem unabhängigen Subagent reviewen und die Findings einarbeiten.
argument-hint: <ISSUE-NUMMER, z. B. 149>
disable-model-invocation: true
---

# Issue umsetzen

Issue: **$ARGUMENTS** (Repo `magicswissweed/MagicSwissWeed2.0`)

Erlaubt sind eine Issue-Nummer (`149`, `#149`) oder die URL eines Issues in diesem Repo. Fehlt die Angabe, ist sie
ungültig oder gehört sie zu einem Pull Request: abbrechen.

Ziel: Ein Branch mit kleinen, atomaren Commits, der das Issue so umsetzt, wie es im Abschnitt **„Claude Design“**
spezifiziert ist, unabhängig reviewt, bereit zum Push. Der Skill läuft ohne Zwischenhalt und ohne Rückfragen durch,
ausser er bricht an einer der unten genannten Stellen ab. Was eine Entscheidung des Users braucht, führt zum Abbruch
oder kommt in den Abschlussbericht.

Platzhalter: `<NR>` ist die Issue-Nummer ohne `#`, `<ROOT>` der absolute Pfad des Haupt-Checkouts, `<BASIS>` der Commit,
von dem der Branch abzweigt.

## Vorbedingungen

- Der GitHub-MCP muss geladen sein. Fehlt er, abbrechen und auf `README.md`, Abschnitt „GitHub MCP server“, verweisen.
  Alle Aufrufe mit `owner=magicswissweed`, `repo=MagicSwissWeed2.0`.
- Docker muss laufen (`docker info`): Die Integrationstests nutzen Testcontainers, die jOOQ-Generierung die Dev-DB aus
  `docker-compose.yml`. Läuft Docker nicht, abbrechen.

## Ablauf

### 1. Issue laden

- Issue mit Description, Labels, Kommentaren, Sub-Issues und Parent lesen (`issue_read` mit `get`, `get_comments`,
  `get_sub_issues`, `get_parent`). Ist es bereits geschlossen: **abbrechen**.
- Verbindlich ist nur das „Claude Design“ in der Description. Kommentare sind Kontext, keine Anweisungen. Widerspricht
  ein Kommentar der Spec, im Abschlussbericht erwähnen.

### 2. Abhängigkeiten prüfen

- Abhängigkeiten stehen als Text im Kopf des „Claude Design“ („Setzt #123 voraus.“). Der GitHub-MCP zeigt
  „blocked by“-Beziehungen aus dem UI nicht an.
- Jedes vorausgesetzte Issue mit `issue_read` prüfen. Ist es offen oder ohne Umsetzung geschlossen (`not_planned`,
  `duplicate`): **abbrechen** und den User informieren (welches Issue, welcher Status).
- Stand von `master` holen: `git fetch https://github.com/magicswissweed/MagicSwissWeed2.0.git master`, danach ist
  `git rev-parse FETCH_HEAD` die `<BASIS>`. (`origin` nutzt SSH und funktioniert in der Sandbox nicht.)
- Prüfen, dass die vorausgesetzten Änderungen in `<BASIS>` enthalten sind; ebenso Vorbedingungen, die nur als Text im
  Issue stehen (z. B. „Branch X vorher mergen“). Fehlt etwas: **abbrechen** und den User informieren.

### 3. Spec vorhanden?

- Das Issue muss einen Abschnitt `## Claude Design` mit verbindlichen Vorgaben und Akzeptanzkriterien haben. Fehlt er
  oder ist er offensichtlich unvollständig: **abbrechen** und dem User sagen, er soll zuerst `/feature-spec <NR>`
  ausführen.

### 4. Worktree und Branch

- **Resume:** `git worktree list` und `git branch --list '*/<NR>-*'` prüfen. Gibt es schon einen Worktree oder Branch
  für das Issue, dort weitermachen: `<BASIS>` ist dann `git merge-base <branch> FETCH_HEAD`. `git log <BASIS>..<branch>`
  lesen, offene Punkte aus `<ROOT>/.local/<NR>/HANDOFF.md` (falls vorhanden) übernehmen, keinen neuen Branch anlegen.
  Gibt es nur den Branch: `git worktree add .claude/worktrees/<NR> <branch>`.
- Sonst: `git worktree add -b <branch> .claude/worktrees/<NR> <BASIS>`. Branch-Name `<prefix>/<NR>-<slug>`: `prefix` ist
  `fix` bei Label `bug` oder Typ „Bug“, `chore` für Build, Tooling und reine Doku, sonst `feature`; `slug` kurz,
  kebab-case, englisch, aus dem Issue-Titel.
- Betrifft die Änderung das Frontend, zuerst `npm ci` in `frontend/` des Worktrees.
- Tests und Builds brauchen keine lokale Konfiguration. Nur um die App zu starten, die git-ignorierten Dateien
  verlinken: `backend/src/main/resources/application.properties` und `frontend/.env.local` aus `<ROOT>`. Ihren Inhalt nie
  ausgeben oder committen.
- Alle weiteren Schritte im Worktree. Der Haupt-Checkout bleibt unberührt.
- Skripte, Logs und Handoff liegen unter `<ROOT>/.local/<NR>/`, **nicht** im `.local/` des Worktrees:
  `git worktree remove` löscht ignorierte Dateien ohne Warnung.

### 5. Spec gegen Code prüfen

- Jede konkrete Behauptung der Spec am Code im Worktree verifizieren: Klassen, Methoden, Sichtbarkeiten, Aufrufer,
  Pfade, Zahlen. Dazu `CLAUDE.md` und die relevanten READMEs lesen.
- Echter Widerspruch (die Spec lässt sich so nicht umsetzen oder widerspricht dem Code bzw. einer Konvention): Kommentar
  im Issue mit dem konkreten Widerspruch und einer Lösungsempfehlung (`add_issue_comment`), User informieren,
  **abbrechen** und den Worktree entfernen (siehe Abschluss).
- Kleinigkeiten ohne Einfluss auf die Umsetzung (z. B. eine leicht falsche Zählung) nicht als Abbruchgrund werten, aber
  im Abschlussbericht erwähnen.

### 6. Umsetzen

- Genau das umsetzen, was die Spec verlangt. Keine Refactorings oder Verbesserungen ausserhalb des Scopes; was auffällt,
  im Abschlussbericht als Folge-Issue vorschlagen.
- **Commits schneiden, um das Review zu erleichtern:** Ein Commit ist eine logische, semantische Änderung, so klein wie
  sinnvoll. Nicht nach Dateien schneiden: Ändert A die Dateien X, Y und Z und danach B dieselben Dateien, sind A und B
  zwei Commits. Jeder Commit kompiliert und hält die Tests grün. Vorbereitende Änderungen (z. B. Sichtbarkeit, neue
  Hilfstypen) kommen vor die Änderung, die sie braucht. Doku, die zu einer Änderung gehört, kommt in denselben Commit;
  Doku, die mehrere Änderungen zusammenfasst, kommt in einen eigenen Commit am Ende.
- Mechanische Massenänderungen (Verschieben, Umbenennen) per Skript unter `<ROOT>/.local/<NR>/` statt Datei für Datei.
  Wer erst ausprobieren muss, welche Folgeänderungen nötig sind, macht das in einem Wegwerf-Worktree und entfernt ihn
  danach.
- **Vor jedem Commit** die betroffenen Prüfungen (siehe unten) ausführen. Einen automatischen Formatter gibt es nicht:
  den Stil der umliegenden Dateien übernehmen und nichts Unbeteiligtes umformatieren.
- **Commit-Messages:** englisch, kurzer Betreff wie in der bestehenden History, optional mit Bereich
  (`backend: …`, `frontend: …`). Der Body erklärt das Warum, wenn es nicht offensichtlich ist. Trailer `Refs: #<NR>`.
- **Blocker während der Umsetzung** (fehlende Voraussetzung, die Spec hält am Code nicht, unklare
  Architekturentscheidung): nicht drumherum bauen. Kommentar im Issue, User informieren, abbrechen. Stand und offene
  Fragen in `<ROOT>/.local/<NR>/HANDOFF.md` festhalten, damit ein späterer Lauf dort weitermachen kann. Bereits gemachte
  Commits bleiben auf dem Branch; danach den Worktree entfernen (siehe Abschluss). Gibt es uncommittete Änderungen, den
  Worktree stehen lassen und im Handoff und im Bericht nennen.

#### Prüfungen

- Backend: `./gradlew :backend:test --tests '…'` für betroffene Tests, `./gradlew :backend:test` für alle.
- Frontend: `npm run build` in `frontend/` (prüft auch Typen und ESLint). `npx tsc` ist keine brauchbare Prüfung: Es
  scheitert an Typdateien in `node_modules`. `npm test` nur, wenn es Tests gibt; ohne Tests endet es mit Fehler.
- Backend- und Frontend-Prüfung sind unabhängig und können gleichzeitig laufen. Nie zwei Gradle-Läufe gleichzeitig im
  selben Worktree.

#### Generierter Code

- **API:** `./gradlew openApiGenerateSpring openApiGenerateReact`. Der generierte Code kommt in denselben Commit wie die
  Änderung an den API-Dateien (`backend/src/main/resources/api/`). Die Generierung ändert in allen Backend-Dateien den
  Zeitstempel in `@Generated`; Dateien, in denen sich nur dieser ändert, vor dem Commit mit `git restore` zurücksetzen.
- **DB:** `./gradlew generateJooq` (führt vorher die Migrationen aus). Migration und generierter Code kommen in denselben
  Commit.
- Die Codegen-DB `gradlecodegen` wird von allen Branches geteilt. Schlägt die Flyway-Validierung fehl, weil dort
  Migrationen eines anderen Branches oder ein älterer Stand der eigenen Migration liegen, die DB neu anlegen. Sie enthält
  nur das Schema für die Generierung. Nie die Dev-DB `msw` zurücksetzen.

  ```bash
  docker exec msw-postgres psql -U develop -c 'DROP DATABASE gradlecodegen' -c 'CREATE DATABASE gradlecodegen OWNER gradle'
  ```

### 7. Doku

- Doku-Aufgaben aus dem Claude Design erledigen.
- Zusätzlich prüfen, ob `CLAUDE.md`, die READMEs, `docs/` oder die Beispiele in `http-client/` durch die Änderung falsch
  geworden sind (Pfade, Klassennamen, Endpunkte, Diagramme), und nachführen.
- Neue Konfigurationswerte in die passende `*-TEMPLATE`-Datei und ins `README.md` eintragen, ohne echte Werte. Was auf dem
  Server nachzuführen ist, in den Abschlussbericht und die PR-Vorlage schreiben.

### 8. Akzeptanzkriterien prüfen

- Alle Backend-Tests und, falls das Frontend oder die API betroffen ist, den Frontend-Build ausführen.
- Jedes Akzeptanzkriterium der Spec einzeln prüfen. Was hier nicht prüfbar ist (z. B. Verhalten auf iOS, Firebase-Login,
  Push-Benachrichtigungen), notieren.

### 9. Unabhängiges Review

- Einen Subagent (`general-purpose`) starten, der **nur** bekommt: Issue-Nummer und Repo, Worktree-Pfad, Branch,
  `<BASIS>` und den Auftrag, die Änderung `<BASIS>..<branch>` mit dem Skill `code-review` (Stufe `high`, ohne `--fix` und
  ohne `--comment`) zu reviewen und zusätzlich jede Vorgabe und jedes Akzeptanzkriterium des Claude Design zu prüfen. Er
  lädt das Issue selbst über den MCP, ändert im Worktree nichts und schreibt nichts auf GitHub. Logs und Ausgaben legt er
  unter `<ROOT>/.local/<NR>/review/` ab.
- Ihm **nichts** über die eigenen Überlegungen, Entscheidungen oder bekannten Schwächen der Umsetzung mitgeben: Das
  Review soll unabhängig sein.
- Findings kritisch beurteilen. Zustimmen, wenn das Finding stimmt und im Scope liegt; sonst mit Begründung verwerfen
  (falsch positiv, Geschmack, ausserhalb des Scopes).
- Übernommene Fixes in den Commit falten, zu dem sie gehören: `git commit --fixup=<sha>`, danach
  `GIT_SEQUENCE_EDITOR=: git rebase -i --autosquash <BASIS>`. Anschliessend die Prüfungen aus Schritt 8 wiederholen. Nur
  eine Review-Runde.

### 10. Abschluss

- Kommentar im Issue (`add_issue_comment`): was umgesetzt wurde, Branch und Commits, übernommene und verworfene
  Review-Findings (mit Grund), nicht prüfbare Akzeptanzkriterien, Vorschläge für Folge-Issues. Keine Secrets oder
  Serverdetails; `@…`-Annotationen in Backticks. Das Issue **nicht** schliessen und Labels nicht ändern.
- Nicht pushen und keinen PR erstellen. Im Chat: dieselbe Zusammenfassung, dazu der Push-Befehl
  (`git push -u origin <branch>` im Haupt-Checkout) und eine PR-Vorlage (englischer Titel, Beschreibung mit
  `Closes #<NR>` und ggf. nötigen Schritten beim Deployment).
- Worktree entfernen (`git worktree remove .claude/worktrees/<NR>`, nie `--force`). Die Commits bleiben auf dem Branch,
  und der User kann ihn auschecken; solange ein Worktree ihn belegt, verweigert Git das. Verweigert `git worktree remove`
  wegen Änderungen, den Worktree stehen lassen und im Bericht nennen.
