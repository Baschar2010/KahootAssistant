# Entwicklungsbericht

## 1. Auftrag und Einordnung

Ziel war eine Android-App, die einen Kahoot-Bildschirm automatisch erkennt, Fragen löst und
die Bedienung automatisiert. Nach Klarstellung des Verwendungszwecks (ausschließlich private
Spiele mit Freunden/Familie, keine Prüfungen, Noten oder öffentlichen Wettbewerbe) wurde das
Projekt umgesetzt. Die Nutzung bleibt bewusst auf sideloadbare private Runden beschränkt;
Hinweise zu Nutzungsbedingungen und Play-Store-Richtlinien sind dokumentiert.

## 2. Analysephase

Recherche über die offizielle Android-API-Referenz und die Google-Entwicklerdokumentation
(`AccessibilityService`, `MediaProjection`, ML Kit Text Recognition v2, LiteRT-LM).
Die Web-Suche war in der Umgebung nicht verfügbar (HTTP 402), deshalb wurden direkt
Dokumentationsquellen abgerufen. Lokal vorhanden: JDK 21, Android SDK 34/35/36, ADB,
Gradle-Distributionen. **Kein Gerät verbunden** — daher wurde der Wert auf echte
JVM-Tests und einen verifizierbaren APK-Build gelegt.

## 3. Technologievergleich und Entscheidungen

| Thema | Optionen | Entscheidung | Grund |
|---|---|---|---|
| Bildschirmtext | Accessibility-Knoten / OCR / Screenshot | **Kombination, Knoten zuerst** | Knoten sind am schnellsten und brauchen kein Bild; OCR ist Fallback bei unzureichender Semantik. |
| Screenshot | `takeScreenshot()` API 30+ / MediaProjection / `screencap` (Root/ADB) | **beide offiziellen Wege** | `takeScreenshot` ohne Extra-Dialog nach Aktiverung, MediaProjection als zuverlässiger Fallback. Root/ADB ausgeschlossen. |
| OCR | ML Kit gebündelt / ML Kit unbundled / Tesseract | **ML Kit gebündelt** | Kein API-Key, sofort verfügbar, bessere Genauigkeit; Modell wird fest eingebunden statt zur Laufzeit geladen. |
| Antwort-KI | Cloud-LLM (API-Key/Kosten) / Gemini Nano / LiteRT-LM / Regeln+Wissen | **Regeln + Offline-Wissen, `LocalSolver`-Hook** | Erfüllt "kostenlos, kein Schlüssel" strikt. Ein 2B-Modell ist auf der Zielhardware im Quiz-Zeitbudget zu langsam. Die Option bleibt erweiterbar. |
| Automatisierung | Accessibility `ACTION_CLICK` / Gesten / ADB-Input | **Accessibility, Geste als Fallback** | Offizieller Weg, keine Root-Rechte, nötige Zustimmung liegt beim Nutzer. |
| UI | Jetpack Compose / XML + ViewBinding | **XML + ViewBinding, Material 3** | Geringeres Build-Risiko in dieser Umgebung, dennoch modernes DayNight-Design. |

## 4. Umsetzung

Das Projekt wurde als Kotlin/Android-Gradle-Projekt mit klarer Pakettrennung aufgebaut:
pure-Kotlin-Kernlogik (`core`, `solver`) für testbare Algorithmen, Android-Schicht
(`capture`, `recognition`, `automation`, `scan`, `overlay`, `ui`) für die Plattformintegration.
Zentrale Steuerung ist ein `AssistantController` auf einem eigenen `HandlerThread`, der
schedulert, dedupliziert, cachet und den UI-Zustand veröffentlicht.

## 5. Eigene Verbesserungen

- **Zwei unabhängige Bildquellen** (Accessibility-Screenshot und MediaProjection) mit
  automatischem Fallback; pro Scan höchstens ein Screenshot (`captureInFlight`).
- **Rauschen-Filter** für Kahoot-UI-Elemente ("Kahoot!", "Frage x von y", Timer-Werte).
- **Gewichtete Fachserkennung**: allgemeine Einleitungen wie "Was ist …" zählen wenig,
  fachliche Begriffe ("Hauptstadt", "Mitochondrium") viel.
- **Sicherheitsgatter**: bei fehlender belastbarer Lösung wird kein Klick ausgelöst.
- **Antwort-Cache** mit 45 s TTL und 64 Einträgen gegen Mehrfachberechnung.
- **Fingerprint-Deduplizierung** und Doppelklick-Schutz pro Frage.
- **Frame-Drosselung** (130 ms) und Downscaling (900 px) für OCR-Performance.
- **Zeitmessung und Speicheranzeige** direkt in der UI.
- **Live-Protokoll** mit Severity statt stiller Fehler.

## 6. Iterationen / tatsächlich behobene Fehler

Mehrere echte Build- und Testfehler wurden gefunden und korrigiert: nicht existierende
Dependency-Version, fehlender XML-Namespace, falsche Android-API-Signaturen
(`Display`, `boundsInScreen`, Executor statt Handler, `RESULT_OK`, Lambda-Return,
Foreground-Service-Typ, `layoutInflater`), Typkonflikte, zwei fehlerhafte Parser-Tests
(leere Symbole als Fach-Treffer, zu schwache Gewichtung). Details im
[Testbericht](TEST_REPORT.md).

## 7. Ergebnisse

- 1.2.0: 57 JVM-Unit-Tests, alle grün; 2.849 geprüfte Fakten in 17 Schulfächern.
- Wissenssuche 0,1637 ms/Anfrage (n=1000); Solver 0,167 ms/Frage (n=100, JVM).
- Neue Erkennungskette (Detektor, Textfusion, Parser, Frame-Tracker) und expliziter Selbsttest.
- Debug- und Release-APK erfolgreich gebaut; Manifest mit `aapt` verifiziert;
  keine INTERNET-Berechtigung.
- Gerätetests konnten nicht ausgeführt werden (kein ADB-Gerät) — siehe
  [Einschränkungen](LIMITATIONS.md).

## 8. Kosten

Sämtliche eingesetzte Bibliotheken sind frei nutzbar: AndroidX, Material Components,
ML Kit (gebündelt), JUnit. Keine API-Keys, keine Abonnements, keine Kreditkarte,
keine Netzwerkaufrufe in der App. Die APK lässt sich kostenlos bauen und installieren.

## 9. Sinnvolle nächste Schritte

1. Auf Hardware testen und die OCR-Erkennung an echten Kahoot-Screenshots calibrieren.
2. Ein kleines, quantisiertes LiteRT-LM-Modell als optionalen `LocalSolver` einbinden
   und die Antwortzeit messen — nur wenn es unter das Zeitbudget passt.
3. Bounds-basierte Option-Erkennung aus dem Accessibility-Baum robuster machen.
4. Bei Bedarf eine eigene Test-Kahoot-Umgebung bauen, um Antipp-Latenz reproduzierbar zu messen.
