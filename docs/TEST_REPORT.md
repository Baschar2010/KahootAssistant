# Testbericht (tatsächlich durchgeführt)

Datum: 23.12.2026, ergänzt 26.12.2026 · Umgebung: Windows, OpenJDK (Gradle 8.11.1 Wrapper),
Android SDK 34/35/36, AGP 8.9.1, Kotlin 2.1.20 · Abschnitte 1–6: Version 1.2.0 (versionCode 3);
Abschnitt 7: **aktuell Version 1.3.0 (versionCode 4)**.

## 1. Unit-Tests (JVM) — durchgeführt

Befehl:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease --no-daemon
```

Ergebnis: **BUILD SUCCESSFUL**, 57 Tests, 0 Fehler, 0 Exceptions, 0 Übersprungen.

| Testsuite | Tests | Fehler |
|---|---:|---:|
| `ExpressionEvaluatorTest` | 7 | 0 |
| `QuestionParserTest` | 6 | 0 |
| `RecognitionPipelineTest` | 10 | 0 |
| `SelfTestRunnerTest` | 2 | 0 |
| `AnswerMatcherTest` | 4 | 0 |
| `AnswerCacheTest` | 3 | 0 |
| `SolverEngineTest` | 7 | 0 |
| `UnknownQuestionTest` | 3 | 0 |
| `KnowledgeBaseTest` | 14 | 0 |
| `PerformanceTest` | 1 | 0 |

Abgedeckt: Rechenausdrücke und Operatorrangfolge; Parser für `A)`, `(C)`, `1.`, `A -`, Bullets,
mehrzeilige Optionen, Timer-Rauschen und deutsche Pluralformen; Kahoot-Erkennung über Paket und
Text; Frame-Tracker für Timer, Optionsänderung und schnellen Fragenwechsel; Accessibility/OCR-Fusion;
expliziter Selbsttest; Antwortabgleich inklusive Tippfehler; Cache; Solver für Mathematik und
Wissen; umformulierte und unbekannte Fragen; QA der gesamten Faktenbasis (IDs, Duplikate, Felder,
Fachverteilung über alle 17 Schulfächer, Fachkorrektheit, Suchgeschwindigkeit).

Berichte: `app/build/test-results/testDebugUnitTest/*.xml`,
`app/build/reports/tests/testDebugUnitTest/index.html`.

## 2. Geschwindigkeit — durchgeführt (JVM, keine Gerätezeit)

| Messung | Ergebnis |
|---|---|
| Wissenssuche über gesamte Basis | **0,1637 ms pro Anfrage** (n=1000, Treffer=1000) |
| Solver-Durchschnitt | **0,167 ms pro Frage** (n=100) |
| Tracker/Erkennung | **1,2330 ms pro Frame** (n=400) |
| Erkennungslogik im Selbsttest | **0,7537 ms pro Frame** (n=300, JVM) |
| Expliziter Selbsttest | **241 ms** für 11 Schritte (JVM) |

Der Selbsttest meldete unter anderem: Matheaufgabe 36 mit 95 % Sicherheit, Wissensfrage Paris
mit 92 %, unklare Frage „Keine belastbare Lösung“ mit 0 %, Timer-Update `UNCHANGED` bei Sequenz 1,
schneller Fragenwechsel `NEW_QUESTION` bei Sequenz 2.

Verbesserungen gegenüber 1.1.0: Der Accessibility-Text wird nur noch einmal geparst und direkt an
den Tracker übergeben (früher zweiter Clean-/Parse-Durchlauf); OCR läuft nur bei fehlender
vollständiger Frage und neuem Frame; unveränderte Frames lösen keine Suche aus; Lösungen werden
nach `identityKey` zwischengespeichert. Die Suchzeit blieb trotz Vergrößerung der Datenbasis von
1.558 auf 2.849 Fakten im Bereich von 0,16 ms. Die Frame-Messung schwankt auf der JVM je nach
Auslastung (0,75–1,23 ms); beide Werte liegen deutlich unter dem 2-ms-Testlimit.

**OCR-, Bildschirm- und Antipp-Latenz wurden nicht gemessen.**

## 3. Build & APK-Verifikation — durchgeführt

- `assembleDebug`: erfolgreich
- `assembleRelease`: erfolgreich (inkl. `lintVitalRelease`)
- `aapt dump badging` auf der Release-APK:

```
package: name='de.quizassistent.kahoot' versionCode='3' versionName='1.2.0'
sdkVersion:'26' targetSdkVersion:'35' compileSdkVersion:'35'
uses-permission: SYSTEM_ALERT_WINDOW, FOREGROUND_SERVICE,
  FOREGROUND_SERVICE_MEDIA_PROJECTION, POST_NOTIFICATIONS, VIBRATE,
  DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION
```

Keine `INTERNET`- und keine `ACCESS_NETWORK_STATE`-Berechtigung (transitiv deklarierte
Berechtigungen der ML-Kit-Abhängigkeit werden per `tools:node="remove"` entfernt).

| APK | Größe |
|---|---:|
| `outputs/quiz-assistant-debug.apk` | 49.919.389 Bytes |
| `outputs/quiz-assistant-release.apk` | 48.103.579 Bytes |

## 4. Fakten-QA — durchgeführt

- Fakten gesamt: **2.849**
- Verteilung: Deutsch 828, Chemie 478, Biologie 413, Mathematik 131, Physik 117,
  Informatik 110, Geschichte 89, Geografie 96, Französisch 80, Englisch 72,
  Gemeinschaftskunde 70, Wirtschaft 70, Technik 70, Religion/Ethik 70, Musik 54,
  Kunst 48, Sport 43, Allgemeinwissen 10.
- Eindeutige IDs, **0** doppelte Fragen/Antworten, **0** doppelte Fach/Kategorie/Frage-Tripel,
  alle Fragen mit `?`, alle Erklärungen ≥ 15 Zeichen, alle Einträge mit ≥ 2 Suchbegriffen,
  alle 17 Schulfächer mit ≥ 40 Fakten.
- Stichprobenkorrektheit und Antwortabgleich über alle Fakten: erfolgreich.

## 5. Gefundene Fehler und behoben

1. Drei ursprüngliche Parser-Kompilierfehler (`markerOf`, `stripMarker`, Char-Typ) behoben.
2. JVM-Signaturkonflikt durch überladene `parse(...)`: neue Variante `parseWithLines(...)`.
3. `KnowledgeBase.kt` hatte nach dem Edit eine überzählige Klammer → Kompilierfehler, behoben.
4. Timer-Zeilen wie `0:09` wurden durch ASCII-Normalisierung nicht gefiltert und lösten eine
   Optionsänderung aus → Rauschen wird jetzt auch auf der Originalzeile geprüft.
5. Fachserkennung erkannte Pluralformen nicht (`Chromosom` ≠ `Chromosomen`) → Flexionsendungen
   berücksichtigt.
6. Synonyme wurden als eigenständige Treffer gezählt; vage Fragen erzeugten scheinbar sichere
   Antworten → Abdeckung wird jetzt pro ursprünglichem Fragebegriff gezählt, Stoppwörter ergänzt.
7. 57 doppelte Fakten aus parallelen Ergänzungsblöcken automatisch entfernt; ein Platzhalter-
   Fehlalarm in einer Mathematik-Antwort korrigiert.
8. Neue Subject-Werte, Erkennungsklassen, UI-Status/Selbsttest und alle Faktenblöcke
   (inkl. Englisch) in `KnowledgeData` eingebunden.

## 6. Nicht durchgeführt (ehrlich)

`adb devices` lieferte eine leere Liste. Daher wurden **nicht** ausgeführt:

- App-Start auf dem Redmi Note 14 Pro
- Aktivierung des Accessibility-Dienstes und echtes Auslesen von Knoten
- MediaProjection-Zustimmung und echte Frame-Erkennung
- OCR-Genauigkeit auf echten Kahoot-Screenshots
- Bildanalyse komplexer Grafiken/Diagramme auf Hardware
- Echte Antipp-Latenz und Trefferquote gegen eine konkrete Kahoot-Version
- Laufzeit-Speicherverbrauch, Akkuverhalten, MIUI-Sonderfälle

Die Instrumented Smoke Tests sind im Quellcode vorhanden, wurden aber nicht auf einem Gerät
ausgeführt. Es werden keine Gerätetestergebnisse erfunden.

## 7. Realgeräte-Fix 1.3.0 — durchgeführt am 26.12.2026

Befehl: `.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease --no-daemon`
Ergebnis: **BUILD SUCCESSFUL**, **62 JVM-Tests, 0 Fehler** (5 neue Tests in `RealDeviceFixTest`).

Neue gemessene Werte (JVM, keine Gerätezeit):

| Messung | 1.2.0 | 1.3.0 |
|---|---:|---:|
| Wissenssuche | 0,1637 ms | **0,1072 ms** (n=1000) |
| Solver | 0,167 ms | **0,088 ms** (n=100) |
| Erkennung/Tracker | 1,2330 ms | **0,8081 ms** (n=400) |

`aapt dump badging` (Release): `versionCode='4' versionName='1.3.0'`, `sdkVersion='26'`,
`targetSdkVersion='35'`, keine `INTERNET`-Berechtigung.

Neu abgedeckt: unmarkierte 2×2-Antwortkacheln über Bounds, Kahoot-Erkennung ohne Paketnamen
und ohne Logo-Text, Fragen mit `„Frage 1: …“`-Präfix, Accessibility-Konfiguration
(`canRetrieveWindowContent`, `canTakeScreenshot`, kein Paketfilter) sowie Klick-/Gestenpfad
im Quelltext. Details: [`FIX_1_3_0.md`](FIX_1_3_0.md).

**Weiterhin nicht durchgeführt:** Gerätetest. `adb devices` war erneut leer; Accessibility-
Knotentexte einer realen Kahoot-Version, MIUI-Eigenheiten und echte Antipp-Trefferquote
bleiben ungemessen. Die Ursachenanalyse stützt sich auf Codeprüfung und JVM-Regressionstests.
