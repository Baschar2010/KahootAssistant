# Implementierte Funktionen

## Oberfläche

- [x] Native Android-App, Kotlin, Material 3
- [x] Light / Dark / System-Design (umschaltbar)
- [x] Start- und Stoppfunktion
- [x] Schwebender, verschiebbarer Assistentenknopf mit Start/Stopp und Schließen
- [x] Live-Anzeige: Frage, Optionen, Antwortvorschlag, Sicherheit, Engine, Quelle,
      Latenz, Speicher, Scan-Zahl
- [x] Live-Protokoll mit Zeitstempel und Severity
- [x] Einstellungen: AutoTap, Scan-Intervall, Bildquelle, Darstellung, Mindest-Sicherheit*
- [x] Cache leeren

\* `minConfidence` ist in `Prefs` gespeichert und wird vom Solver verwendet; die UI bietet
derzeit keine eigene Zahleneingabe, der Standardwert beträgt 0,55.

## Erkennung

- [x] Textauslesen über Accessibility-Knoten inklusive Bildschirmkoordinaten
- [x] Automatischer Screenshot über `takeScreenshot()` (API 30+) als Fallback
- [x] MediaProjection mit `ImageReader`, Frame-Drosselung und Downscaling
- [x] On-Device-OCR mit ML Kit (Latin Script, gebündelt, ohne Netzwerk)
- [x] Bereinigung von Kahoot-UI-Rauschen ("Kahoot!", "Frage x von y", Timer)
- [x] Erkennung von A)–D)-Markern und unmarkierten Optionen
- [x] Fachserkennung für 18 Fächer inklusive Flexionsformen
- [x] Keine manuelle Screenshot-Aktion pro Frage (nach einmaliger Freigabe)

## Lösung

- [x] Sicherer Ausdrucksauswerter (kein `eval`): + − × ÷ ^ %, Klammern, Funktionen,
      Konstanten, implizite Multiplikation, Dezimalkomma
- [x] Prozentrechnung und einfache Textaufgaben
- [x] Offline-Faktenbasis mit tausenden geprüften Einträgen für alle Realschulfächer
      (Details: [`WISSENSBASIS_1_2_0.md`](WISSENSBASIS_1_2_0.md))
- [x] Antwortabgleich mit Zahlen-Toleranz, Umlaut-Normalisierung, Levenshtein und Jaccard
- [x] Sicherheitswert statt blindem Raten; keine Antwort bei zu geringer Sicherheit
- [x] Antwort-Cache gegen Mehrfachberechnung
- [x] Erweiterungspunkt `LocalSolver` für echtes lokales LLM

## Automatisierung

- [x] `AccessibilityNodeInfo.performAction(ACTION_CLICK)` mit Text Treffer
- [x] Fallback: `dispatchGesture` auf die Mitte der erkannten Option
- [x] Doppelklick-Schutz pro Frage
- [x] Standardmäßig deaktiviert, nur nach Nutzerfreigabe aktiv

## Qualität & Betrieb

- [x] Alle JVM-Unit-Tests grün (siehe [`TEST_REPORT.md`](TEST_REPORT.md))
- [x] Instrumented Smoke Tests (Quellcode vorhanden, Gerät nicht verfügbar)
- [x] Vordergrunddienste mit Benachrichtigung
- [x] Keine INTERNET-Berechtigung im Manifest
- [x] Kostenlos, kein API-Key, keine Abos
- [x] Installierbare Debug- und Release-APK
