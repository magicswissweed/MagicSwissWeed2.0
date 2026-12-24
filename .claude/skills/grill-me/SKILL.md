---
name: grill-me
description: Interviewt den Nutzer unerbittlich zu einem Plan oder Design, bis ein gemeinsames Verständnis erreicht ist, und löst dabei jeden Zweig des Decision-Trees auf. Verwenden, wenn der Nutzer einen Plan stress-testen will, zum eigenen Design gelöchert werden möchte oder "grill me" erwähnt.
---

Interviewe mich unerbittlich zu jedem Aspekt dieses Plans, bis
wir ein gemeinsames Verständnis erreichen. Geh jeden Zweig des
Design-Trees durch und löse die Abhängigkeiten zwischen den
Entscheidungen eine nach der anderen auf.

Wenn sich eine Frage durch Erkunden der Codebase beantworten
lässt, erkunde stattdessen die Codebase.

Gib zu jeder Frage deine empfohlene Antwort mit kurzer
Begründung an.

## Regeln für das Interview

- Nummeriere die Fragen (F1, F2, …), damit ich knapp antworten kann. Stell wenige Fragen pro Runde, die grundlegenden
  zuerst.
- Erkläre Fachbegriffe und Code-Zusammenhänge, wenn ich den Code nicht kenne; nimm nichts als bekannt an.
- Hinterfrage auch eigene frühere Vorschläge, wenn ich nachhake („warum?“), statt sie zu verteidigen.

## Typische Äste

Geh die Äste durch, die für den Plan relevant sind:

- Scope und Abgrenzung: Was gehört nicht dazu? Was kommt in Folge-Issues?
- Fachliches Verhalten inkl. Fehlerfälle (Fail Fast oder Fallback?), Grenzwerte, Opt-in/Default.
- Architektur: Wo liegt was (Package, Verantwortlichkeit, Schichtgrenzen)? Wie fliessen Daten? Wer darf was lesen?
- Externe Datenquellen: Länder und Anbieter, fehlende oder veraltete Messwerte, Ausfall der Quelle.
- UI: Verhalten auf Mobile und als PWA, Dark Mode, Lade- und Fehlerzustände.
- Security: öffentlich oder nur mit Login (Firebase), Zugriff auf fremde Spots, Validierung an Systemgrenzen, Secrets.
- Betrieb: Logs, neue Konfiguration oder Secrets auf dem Server, Deployment.
- Tests, Doku, Migration bestehender Daten, API-/Client-Generierung.
