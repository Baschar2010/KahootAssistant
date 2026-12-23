# Architektur

## Überblick

```
[Accessibility-Service] --Text+Bounds-->  \
[MediaProjection + ImageReader] --Bitmap--> AssistantController --parse--> QuestionParser
[takeScreenshot (API 30+)] --Bitmap----->  /                         |
                                                                     v
                                              AnswerCache -> SolverEngine
                                                     |        (Math | Wissen | LocalSolver)
                                                     v
                                                SolveResult
                                                     |
                                  UI (Live-Anzeige) + optionaler Tap
```

## Pakete

| Paket | Verantwortung |
|---|---|
| `core` | Plattformunabhängige Modelle, Textnormalisierung, QuestionParser, Prefs, Log |
| `solver` | ExpressionEvaluator, MathSolver, KnowledgeBase, AnswerMatcher, SolverEngine, AnswerCache, `LocalSolver` |
| `recognition` | `OcrEngine` (ML Kit, on-device, `Tasks.await` mit 3 s Timeout) |
| `capture` | `CapturePermissionActivity`, `ScreenCaptureManager`, `ScreenCaptureService` (MediaProjection/ImageReader) |
| `automation` | `QuizAccessibilityService`: Textauslesen, `ACTION_CLICK`, `dispatchGesture`, `takeScreenshot` |
| `scan` | `AssistantController`: Scan-Loop, Deduplizierung, Cache, State publishing |
| `overlay` | `FloatingAssistantService`: verschiebbarer Start/Stopp-Knopf |
| `ui` | `MainActivity`: Material-3-Oberfläche, Berechtigungen, Einstellungen, Protokoll |

## Threads

- **Main/UI:** Activity, Overlay-View, Accessibility-Callbacks, `AppLog`-Listener.
- **`quiz-scan` (HandlerThread):** Scan-Loop, OCR, Parsen, Lösen, Cache, Tap-Auslösung.
  Der Loop schedulert sich selbst mit `scanIntervalMs` (250/400/700 ms).
- **`quiz-capture` (HandlerThread):** `ImageReader`-Callbacks, Bitmap-Kopie und Downscaling
  auf 900 px Breite. Frames werden auf 130 ms gedrosselt.

## Datenfluss & Schutz gegen Doppelarbeit

1. Text kommt bevorzugt aus dem Accessibility-Baum (kein Bild, keine OCR-Kosten).
2. Nur wenn < 3 Zeilen vorliegen, wird OCR auf den neuesten Frame bzw. einen
   Accessibility-Screenshot angewendet. Pro Scan maximal ein Screenshot (`captureInFlight`).
3. `QuestionParser` bereinigt UI-Rauschen, erkennt A)–D)-Marker und Fachgebiet.
4. `fingerprint` (normalisierter Fragetext) verhindert, dass dieselbe Frage erneut gelöst wird.
5. `AnswerCache` (45 s TTL, 64 Einträge) speichert Lösungen.
6. Es wird nur getippt, wenn `optionIndex != null`, `confidence >= minConfidence`,
   AutoTap aktiv ist und die Frage noch nicht getippt wurde.

## Fehlerbehandlung

- Jeder externe Schritt ist in `try/catch` gekapselt; Fehler landen im Live-Protokoll statt
  die App zu beenden.
- `Tasks.await` hat einen 3-Sekunden-Timeout; OCR liefert bei Fehler eine leere Liste.
- `takeScreenshot` meldet Fehlercodes; der Controller fällt auf MediaProjection zurück.
- Der Accessibility-Service wird ausschließlich vom Nutzer in den Systemeinstellungen aktiviert.
