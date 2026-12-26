# Quiz Assistant für Kahoot (privater Einsatz)

Eine native Android-App (Kotlin, API 26–35), die den sichtbaren Quiz-Bildschirm automatisch ausliest,
Fragen erkennt, Antworten berechnet und auf Wunsch per Accessibility-Service antippt.

**Zweck:** ausschließlich private Spiele mit Freunden und Familie zum Ausprobieren der Technik.
**Nicht** für Klassenarbeiten, Prüfungen, Noten oder öffentliche Wettbewerbe. Bitte beachte die
Nutzungsbedingungen von Kahoot — Automatisierung fremder Apps ist dort üblicherweise nicht erlaubt.
Die App wird deshalb als sideloadbare APK angeboten, nicht im Play Store.

## Schnellstart

1. `outputs/quiz-assistant-release.apk` auf das Gerät kopieren und installieren
   (siehe [`docs/INSTALLATION.md`](docs/INSTALLATION.md) für Redmi Note 14 Pro / MIUI).
   Alternative: die veröffentlichte Release-APK unter
   [GitHub Releases](https://github.com/Baschar2010/KahootAssistant/releases/tag/v1.3.0) herunterladen.
2. App öffnen. Oben im Statusfeld steht bei Bedarf eine orangene Einrichtungsanleitung:
   - **Bildschirmzugriff → Öffnen** antippen und „Quiz Assistant (Bildschirmlesen)“ **EIN**schalten.
     Danach startet die Erkennung automatisch (auch nach einem App-Neustart).
   - **Automatisches Antippen** ist mit aktivem Bildschirmzugriff eingeschaltet und lässt sich
     im Statusfeld jederzeit ausschalten.
   - **Benachrichtigungen** erteilen; **Schwebender Knopf** (Overlay) und **Bildschirmaufnahme**
     sind optional (Fallback für Geräte, die Accessibility-Text oder -Screenshots einschränken).
3. **Start** drücken (nur nötig, falls der Dienst gestoppt wurde). Die Anzeige zeigt erkannte Frage,
   Optionen, Vorschlag, Sicherheit, Quelle, Dauer, Sequenz und Speicherverbrauch.
4. **Selbsttest** führt einen synthetischen Probelauf ohne Accessibility-Aufruf und ohne Antippen aus.
5. Automatisches Antippen ist nach aktiviertem Bildschirmzugriff **ein** und im Statusfeld
   abschaltbar. Das Live-Protokoll meldet ausdrücklich, wenn eine Antwort gefunden wurde,
   aber AutoTap aus ist.

## Technik

- **Texterkennung:** Accessibility-Knoten (schnellster Weg) → On-Device-OCR (ML Kit, gebündelt)
  → Accessibility-Screenshot (API 30+) als Fallback. Keine manuelle Screenshot-Aktion pro Frage.
- **Erkennungskette (1.3.0):** `KahootScreenDetector`, `ScreenTextMerger`, `QuestionParser`,
  `ScreenFrameTracker` — Timerunterdrückung, Optionsänderung, Sequenz-Guard gegen veraltete
  OCR-Ergebnisse, deutsche Flexionsformen; erkennt Kahoot auch im Browser und ohne Logo-Text
  anhand der Fragenstruktur und gleich großer Antwortkacheln (Bounds-Muster).
  Details: [`docs/FIX_1_3_0.md`](docs/FIX_1_3_0.md).
- **Lösung:** Shunting-Yard-Ausdrucksauswerter für Mathematik und eine Offline-Faktenbasis mit
  **2.849 geprüften Fakten** in **17 Schulfächern + Allgemeinwissen**, indexbasiert mit Synonymen
  und Ambiguitätserkennung. Optionaler `LocalSolver`-Hook für ein echtes lokales LLM.
  Keine Cloud-API, kein API-Key, keine Kosten.
  Details: [`docs/WISSENSBASIS_1_2_0.md`](docs/WISSENSBASIS_1_2_0.md),
  [`docs/LEHRPLAN_ABDECKUNG_10_RBW.md`](docs/LEHRPLAN_ABDECKUNG_10_RBW.md).
- **Bedienung:** `AccessibilityNodeInfo.performAction(ACTION_CLICK)` mit Fallback auf
  `dispatchGesture` — nur nach expliziter Freigabe.
- **UI:** Material 3, Light/Dark/System, schwebender Start/Stopp-Knopf, Live-Protokoll.

## Build

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease --no-daemon
```

Ergebnis: **62 JVM-Tests, 0 Fehler**; APKs in `outputs/`, JUnit-XML in `app/build/test-results/`.

## Dokumentation

| Datei | Inhalt |
|---|---|
| [`docs/WISSENSBASIS_1_2_0.md`](docs/WISSENSBASIS_1_2_0.md) | Faktenzahlen, Quellen, QA, Offline-Grenzen |
| [`docs/LEHRPLAN_ABDECKUNG_10_RBW.md`](docs/LEHRPLAN_ABDECKUNG_10_RBW.md) | Fächer, Themen und ehrlicher Abdeckungsstatus |
| [`docs/ERKENNUNG_1_2_0.md`](docs/ERKENNUNG_1_2_0.md) | Erkennungskette, Selbsttest, Geschwindigkeit |
| [`docs/FIX_1_3_0.md`](docs/FIX_1_3_0.md) | Behebung der Realgeräte-Symptome (Erkennung/Autotap) |
| [`docs/TEST_REPORT.md`](docs/TEST_REPORT.md) | Tatsächlich durchgeführte Tests und Messwerte |
| [`docs/TECHNICAL_ANALYSIS.md`](docs/TECHNICAL_ANALYSIS.md) | Machbarkeit und Grenzen pro Funktion |
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Architektur, Threads, Datenfluss |
| [`docs/FEATURES.md`](docs/FEATURES.md) | Vollständige Funktionsliste |
| [`docs/LIMITATIONS.md`](docs/LIMITATIONS.md) | Bekannte Einschränkungen |
| [`docs/ENTWICKLUNGSBERICHT.md`](docs/ENTWICKLUNGSBERICHT.md) | Entscheidungen und Verlauf |
| [`docs/INSTALLATION.md`](docs/INSTALLATION.md) | Installation auf dem Redmi Note 14 Pro |

## Kosten

Alle verwendeten Bibliotheken und Modelle sind kostenlos und benötigen keine Registrierung,
keine Kreditkarte und kein Abonnement. Die App hat **keine INTERNET-Berechtigung**; alle
Erkennung und Lösungsfindung läuft lokal auf dem Gerät.
