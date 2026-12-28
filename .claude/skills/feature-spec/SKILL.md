---
name: feature-spec
description: >-
  Spezifiziert ein GitHub-Issue zusammen mit dem User so weit, dass ein Agent
  es in einer neuen Session autonom und architekturkonform umsetzen kann, und ergänzt die
  Issue-Description um den Abschnitt "Claude Design".
argument-hint: <ISSUE-NUMMER, z. B. 149>
disable-model-invocation: true
---

# Feature-Spezifikation für ein GitHub-Issue

Issue: **$ARGUMENTS** (Repo `magicswissweed/MagicSwissWeed2.0`)

Erlaubt sind eine Issue-Nummer (`149`, `#149`) oder die URL eines Issues in diesem Repo. Fehlt die Angabe oder ist sie
ungültig, frag zuerst danach.

Ziel: Am Ende steht in der Issue-Description ein Abschnitt **„Claude Design“**, mit dem ein Agent ohne Rückfragen und
ohne Architekturverstoss umsetzen kann. Das Issue ist das **einzige Ergebnis**. Der Weg dahin ist ein Dialog mit dem
User, in dem jede offene Entscheidung geklärt wird.

## Ablauf

### 1. Issue lesen

- Issue inkl. Description, Labels, Kommentare, Sub-Issues und Parent lesen (GitHub-MCP, `issue_read` mit den Methoden
  `get`, `get_comments`, `get_sub_issues`, `get_parent`).
- Referenzierte (`#123`) und thematisch verwandte Issues lesen (`search_issues`), ebenso zugehörige Pull Requests
  (`search_pull_requests`, `pull_request_read`). Auch geschlossene berücksichtigen: Dort stehen oft frühere
  Entscheidungen.
- Ist die Nummer ein Pull Request oder das Issue geschlossen, beim User nachfragen.
- Bestehenden Issue-Text nie verändern; er bleibt über dem neuen Abschnitt stehen. Ist die Description leer oder sehr
  knapp, das Vorhaben im Dialog klären statt zu raten.

### 2. Code und Kontext verstehen

- Betroffenen Code selbst lesen: Einstiegspunkte, Datenfluss, bestehende Muster, Tests.
- Konventionen und Doku lesen, soweit relevant: `README.md`, `backend/README.md` (Schichten, API-Generierung),
  `frontend/README.md` (Services, Backend-Aufrufe), `docs/` sowie `CLAUDE.md`.
- Alles, was sich aus dem Code beantworten lässt, **selbst beantworten** statt den User zu fragen.
- Behauptungen über den Code verifizieren, bevor sie in die Spec gehen (Aufrufer, Sichtbarkeit, Zeilenzahlen,
  existierende Methoden). Annahmen, die sich als falsch erweisen, offen korrigieren.

### 3. Grillen: alle offenen Fragen klären

Rufe den Skill `grill-me` auf (Skill-Tool) und führe das Interview nach dessen Anleitung. Der „Plan“ ist dabei das
Vorhaben aus dem Issue. Weiter zu Schritt 4 erst, wenn keine Entscheidung mehr offen ist.

### 4. Refactorings abspalten

- Braucht die Umsetzung ein Refactoring (Klasse zu gross, Struktur unklar, fehlende Abstraktion), wird es **ein eigenes,
  vorgelagertes Issue**, nicht Teil des Feature-Issues. Ein Refactoring ändert kein Verhalten.
- Nur Änderungen vorschlagen, die wirklich Sinn machen; keine Umbauten auf Vorrat (z. B. „echte Clean Architecture“),
  wenn der User sie als out of scope sieht.
- Für jedes neue Issue dieselbe Spec-Qualität wie für das Haupt-Issue, vorher dem User zeigen.

### 5. Vorschlag zeigen

- Entwürfe **im Chat** zeigen. Nur wenn der User ausdrücklich eine Datei zum Review will, als temporären Entwurf nach
  `.local/<ISSUE-NUMMER>/` (git-ignoriert) und nach Abschluss mit User-OK löschen.
- Keine lokalen Analyse- oder Handoff-Dateien als Ablage für Ergebnisse: Was ein anderer Agent wissen muss, gehört ins
  Issue.
- Auf ausdrückliches OK warten, bevor irgendetwas auf GitHub geschrieben wird.

### 6. Issue ergänzen

- Description = bestehender Text unverändert + neuer Abschnitt `## Claude Design`. Gibt es den Abschnitt schon, wird er
  ersetzt, nicht ein zweites Mal angehängt.
- Neue Issues (Refactorings): Vorher mit `search_issues` prüfen, ob es schon eines gibt. Labels, Typ und Assignee mit
  dem User klären (Default: Assignee wie beim Haupt-Issue, Typ „Task“). Description mit kurzer Beschreibung +
  `## Claude Design`.
- Vorgelagerte Issues zuerst erstellen, damit ihre Nummern im Haupt-Issue referenziert werden können.
- Abhängigkeiten eintragen (siehe GitHub-Konventionen) und überholte Verweise im „Claude Design“ entfernen.
- Nach dem Schreiben das Issue nochmals lesen und prüfen, dass der ursprüngliche Text vollständig und der neue Abschnitt
  korrekt ist.

### 7. Langlebiges festhalten

- In committete Doku (READMEs, `docs/`, `CLAUDE.md`) gehört nur, was über das Issue hinaus gilt. Notizen zu einem
  einzelnen Issue gehören ins Issue.
- Wenn die Umsetzung solche Doku ändern soll, steht das als Aufgabe im Claude Design (Abschnitt „Doku“), statt dass du
  es jetzt schreibst.

## Inhalt und Ebene des „Claude Design“

**Keinen Code, keine Signaturen, keinen Pseudocode.** Agenten unterscheiden nicht zwischen harter Anforderung und
Beispiel und übernehmen Code 1:1, auch wenn sie eine bessere Lösung fänden.

Festlegen (verbindlich):

- Ziel, Scope und Abgrenzung (was explizit nicht).
- Fachliche Entscheidungen inkl. Fehlerverhalten und Grenzwerten.
- Architektur-Entscheidungen: Konzepte und Namen zentraler Typen, Packages, Verantwortlichkeiten, Datenfluss,
  Lebenszyklus, Regeln (z. B. „als Methodenparameter, nicht über Konstruktor“ mit Begründung).
- Security-Regeln, auch für Folge-Issues.
- Doku-Aufgaben und Akzeptanzkriterien (Verhalten und abzudeckende Testfälle, nicht Testaufbau).

Offen lassen:

- Signaturen, Klassennamen ausser den zentralen, Klassenschnitt innerhalb eines Packages, Hilfsmethoden, Testaufbau,
  UI-Details.

Architekturregeln wenn möglich **im Code erzwingen** (z. B. Typen, Sichtbarkeit, Tests) statt sie nur zu dokumentieren.

### Vorlage

```markdown
## Claude Design

_Erarbeitet am <Datum> im Spezifikations-Dialog. Bei Widerspruch zum Issue-Text oben gilt dieser Abschnitt.
Setzt #<Nummer> voraus._

_Lesart: „Verbindliche Vorgaben“ sind fachliche und Architektur-Entscheidungen und dürfen nicht abweichend umgesetzt
werden. Alles andere (Signaturen, Klassenschnitt innerhalb eines Packages, Hilfsmethoden, Testaufbau, UI-Details)
entscheidest du selbst. Findest du für eine Vorgabe eine klar bessere Lösung, setze die Vorgabe um und beschreibe die
Alternative im PR._

### Ziel und Abgrenzung

### Verbindliche Vorgaben

### Security-Regeln (falls relevant)

### Doku

### Akzeptanzkriterien
```

## GitHub-Konventionen

- Alle MCP-Aufrufe mit `owner=magicswissweed`, `repo=MagicSwissWeed2.0`. Das Git-Remote `origin` kann noch auf einen
  alten Repo-Namen zeigen; nicht davon ableiten.
- **Abhängigkeiten:** Der GitHub-MCP kann „blocked by“ nicht setzen. Abhängigkeiten deshalb im Kopf des „Claude Design“
  festhalten („Setzt #123 voraus.“; ohne Abhängigkeit den Satz weglassen). GitHub verlinkt die Issues dadurch
  gegenseitig. Dem User am Schluss sagen, welche „blocked by“-Beziehungen er bei Bedarf im UI setzen kann.
- **Sub-Issues** (`sub_issue_write`) nur für echte Teilaufgaben eines grösseren Issues, nicht für Abhängigkeiten.
  `sub_issue_id` ist die interne ID des Issues, nicht seine Nummer.
- **Schreiben:** `issue_write` mit `method=update` ersetzt die ganze Description. Das Issue direkt vorher nochmals lesen,
  den bestehenden Text wörtlich übernehmen (inkl. `<img>`-Tags und Links) und den neuen Abschnitt anhängen. Nur `body`
  senden, damit Titel, Labels und Assignees unverändert bleiben.
- **Markdown:** `#123` und `@name` werden automatisch verlinkt, und `@name` benachrichtigt die Person. Annotationen wie
  `@Transactional` und Platzhalter wie `<name>` deshalb immer in Backticks setzen.
- Keine Secrets, Zugangsdaten oder Serverdetails ins Issue schreiben.
- Ist der GitHub-MCP nicht verfügbar oder fehlen Rechte, dem User das melden (Setup: `README.md`, Abschnitt „GitHub MCP
  server“) und nicht auf einen anderen Weg ausweichen.
