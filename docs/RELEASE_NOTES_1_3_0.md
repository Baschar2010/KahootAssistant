## Behoben: „Erkennt Kahoot nicht / tippt nicht / macht nichts“

- **Einrichtung sichtbar:** Orangene Anleitung direkt im Statusfeld; Bildschirmzugriff aktivieren → Scan startet automatisch.
- **Erkennung robuster:** Kahoot wird auch im Browser und ohne Logo-Text anhand der Fragenstruktur und gleich großer Antwortkacheln erkannt; bis zu 1.200 Accessibility-Knoten aus allen sichtbaren Fenstern, kein Paketnamefilter.
- **Antippen repariert:** `ACTION_CLICK` auf klickbaren Vorfahren (React-Native-Kacheln) plus `dispatchGesture` auf dem Hauptthread; OCR-Koordinaten aus skalierten Aufnahmen auf Displaygröße zurückgerechnet.
- **AutoTap:** Mit aktiviertem Bildschirmzugriff eingeschaltet und im Statusfeld jederzeit abschaltbar; Protokoll meldet, wenn eine Antwort gefunden wurde, aber AutoTap aus ist.
- **Fragenparser:** Behält „Frage 1: …“ und erkennt Antwortkacheln ohne A/B/C/D-Marker über ihre Position.

## Verifikation (ehrlich)

- 62 JVM-Tests, 0 Fehler (davon 5 neue Regressionstests).
- Erkennung 0,8081 ms/Frame, Solver 0,088 ms/Frage, Wissenssuche 0,1072 ms/Anfrage (JVM).
- API 26–35, keine `INTERNET`-Berechtigung, vollständig offline.
- **Kein Gerätetest:** `adb devices` war leer. Die echte Kahoot-UI und Tap-Trefferquote auf Hardware konnten nicht gemessen werden.

Details: [`docs/FIX_1_3_0.md`](https://github.com/Baschar2010/KahootAssistant/blob/main/docs/FIX_1_3_0.md),
[`docs/TEST_REPORT.md`](https://github.com/Baschar2010/KahootAssistant/blob/main/docs/TEST_REPORT.md).
