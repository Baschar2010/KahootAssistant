# Automatische Erkennung ab Version 1.2.0

## Ablauf

1. **Kahoot-Erkennung** (`KahootScreenDetector`): Vordergrund-Paketname ist ein starkes Signal;
   ohne Paketnamen werden typische Oberflächestexte (`Kahoot!`, `Leaderboard`, `Rangliste`,
   `Punktestand`, `Nächste Frage`, …) gewichtet. Fremde Apps werden bewusst ausgeschlossen.
2. **Textfusion** (`ScreenTextMerger`): Accessibility-Knoten bleiben bevorzugt, weil sie echte
   Klickziele und Bildschirmpositionen liefern. On-Device-OCR ergänzt nur Zeilen, die dort fehlen
   (Bildtext, Tabellen, Grafiken). Doppelte Zeilen werden über die ASCII-Normalform entfernt.
3. **Parser** (`QuestionParser`): Erkennt `A)`, `(C)`, `1.`, `A -`, Bullets/Sonderzeichen,
   mehrzeilige Antworten, Tippfehler-tolerant normalisierte Umlaute und Fachbegriffe inklusive
   deutscher Flexionsendungen (`Chromosom` → `Chromosomen`). Timer, Pin, Fragezähler und
   Kahoot-UI-Text werden als Rauschen verworfen.
4. **Änderungsverarbeitung** (`ScreenFrameTracker`): Die Identität einer Frage besteht aus dem
   normalisierten Fragetext **plus** den sortierten Antwortoptionen. Reine Timer-Updates oder
   wiederholte Accessibility-Events gelten als `UNCHANGED`. Echte Änderungen erhöhen `sequence`;
   asynchrone Screenshot-/OCR-Ergebnisse mit veralteter Sequenz werden verworfen.
5. **Lösung** (`SolverEngine`): Mathematik wird lokal berechnet. Für Wissensfragen werden nur
   Kandidaten aus dem Fragetext gebildet; bei Ambiguität dürfen die Antwortoptionen einen bereits
   gefundenen Kandidaten präzisieren, aber niemals eine neue Antwort erfinden. Ohne belastbaren
   Treffer erscheint „Keine belastbare Lösung“.

## Geschwindigkeit

- Accessibility-Text wird pro Scanjob nur **einmal** geparst und direkt an den Tracker übergeben;
  der frühere zweite Clean-/Parse-Durchlauf entfällt.
- OCR läuft nur, wenn Accessibility keine vollständige Frage liefert, das Frame neu ist und nicht
  bereits für dasselbe Frame verarbeitet wurde. Frames älter als 1,5 s werden verworfen.
- Ein unveränderter Fragestand löst keine neue Suche aus; zusätzlich zwischenspeichert `AnswerCache` Lösungen
  nach `identityKey`.
- Gemessen werden `recognitionMs`, `ocrMs`, Frame-Alter und Sequenz; die Werte erscheinen in der
  App-Anzeige. Reale Gerätezeiten (OCR, Antippen, RAM, Akku) können ohne verbundenes Gerät nicht
  gemessen werden und werden nicht behauptet.

## Selbsttest

Der Button **Selbsttest** in der App führt `SelfTestRunner.run()` aus. Er nutzt synthetische
Frames (`SampleScreens`) und exakt dieselbe Parser-/Tracker-/Solver-Logik wie der Live-Betrieb,
ruft aber **keinen** Accessibility-Dienst auf und löst **kein** Antippen aus. Geprüft werden
Paket- und Texterkennung, Optionen inklusive Bounds, Timer-Unterdrückung, schneller Fragenwechsel,
OCR-Bildtext, Auswertung ohne Frage, zwei korrekte Lösungen, eine unklare Frage und die
Erkennungsgeschwindigkeit.

## Grenzen

- Bilder, komplexe Tabellen und Grafiken können nur soweit ausgelesen werden, wie ML-Kit-Text
  erkennt; die inhaltliche Interpretation von Diagrammwerten ist nicht implementiert.
- OCR-Genauigkeit hängt von Schriftgröße, Kontrast und Sprachdaten ab; sehr kleine oder
  stilisierte Schrift kann verloren gehen.
- Die Wissensbasis ist bewusst endlich. Unbekannte Fragen führen zu keiner Antwort.
