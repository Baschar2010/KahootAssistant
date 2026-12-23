# Technische Analyse: Funktion für Funktion

Geprüft gegen offizielle Android/Google-Dokumentation (API-Referenz `AccessibilityService`,
ML Kit Text Recognition v2, MediaProjection, LiteRT-LM) und die Hardwaregrenzen des
Redmi Note 14 Pro (MediaTek Dimensity 7300 Ultra, 8–12 GB RAM, Android 14/15).

| Funktion | Machbar | Verwendete API / Bibliothek | Reale Grenze |
|---|---|---|---|
| Fragen & Optionen ohne manuelle Screenshots | **Ja** | `AccessibilityService`, `rootInActiveWindow`, `AccessibilityNodeInfo.getText()` | Nur wenn die Ziel-App ihre Texte in die Accessibility-Hierarchie legt. Bei Kahoot hängt das von der App-Version ab (Flutter/React-Native-Semantik). Mit `canRetrieveWindowContent=true` nötig. |
| Screenshot automatisch, ohne Nutzeraktion pro Frage | **Bedingt ja** | `takeScreenshot()` (API 30+, `canTakeScreenshot="true"`) oder `MediaProjection` | `takeScreenshot` kann je nach OEM/ROM `ERROR_TAKE_SCREENSHOT_*` liefern; secure Windows sind leer. MediaProjection verlangt **einmalig pro Sitzung** ein Bestätigungsdialog und zeigt ein Dauer-Indikator. Beides ist in der App implementiert. |
| Texterkennung (OCR) | **Ja** | ML Kit Text Recognition v2, gebündelt (`com.google.mlkit:text-recognition:16.0.1`) | On-Device, Latin Script, kein API-Key. Ca. 4 MB pro Architektur plus native `.so` → APK ~48 MB. Erkennung von Umlauten/Zahlen gut, stark stilisierte Kahoot-Schrift kann Fehler erzeugen. |
| Bilderkennung (allgemeine Bilder, nicht nur Text) | **Nein** | — | Ein belastbares lokales Vision-Language-Modell passt nicht in das Zeitbudget einer Kahoot-Frage und ist auf diesem Gerät nicht zuverlässig frei verfügbar. Es wird nur Text in Bildern via OCR analysiert. |
| Mathematik lösen | **Ja** | Eigener Shunting-Yard-Parser | Deckt + − × ÷ ^ %, Klammern, Wurzeln, Trigonometrie, Prozent, Textaufgaben ab. Keine Variablengleichungen, keine Bruchrechnung als Struktur, keine Diagramme. |
| Schulwissen (alle Realschulfächer) | **Teilweise** | Statische Offline-Faktenbasis (siehe `WISSENSBASIS_1_2_0.md`) + Fachserkennung | Gute Treffer bei bekannten Standardfragen, keine Generalisierung. Kein Vollwissen. |
| "Echte KI" ohne API-Key | **Bedingt** | LiteRT-LM / MediaPipe LLM Inference (Gemma 2B o.ä.) | Technisch möglich, aber auf der Zielhardware für eine ~20 s-Frage zu langsam und qualitativ unzureichend für Freitext. Die App definiert deshalb ein `LocalSolver`-Interface; eine echte Implementierung ist **nicht** enthalten. |
| Antwort finden & Option wählen | **Ja** | Normalisierung, Levenshtein, Jaccard, Zahlentoleranz | Bei Synonymen oder umformulierten Antworten sinkt die Sicherheit; unterhalb `minConfidence` wird bewusst nicht getippt. |
| Schnelle Bedienung | **Ja** | `performAction(ACTION_CLICK)`, Fallback `dispatchGesture` | Funktioniert nur bei aktiviertem Accessibility-Service. Klick auf Knoten ist zuverlässiger als Koordinaten-Geste. Typische Latenz hängt vom UI-Baum ab. |
| Geschwindigkeit (Solver) | **Ja, gemessen** | JVM-Test mit 100 Durchläufen | 0,414 ms pro Lösung im JVM-Test. OCR/Bildschirm-Latenz auf dem Gerät **nicht** gemessen. |
| Speicherverbrauch | **Teilweise** | `ActivityManager.MemoryInfo` (Anzeige in der App) | APK 47,8 MB (Release). Laufzeit-Speicher wurde nicht auf Hardware gemessen. Bitmap-Decache ist begrenzt, aber nicht explizit freigegeben nach jedem Frame. |
| Kostenlos & kein API-Key | **Ja** | Alle Dependencies Open Source / frei, keine Cloud-Calls | Keine INTERNET-Berechtigung im Manifest. Keine versteckten Kosten. |
| Recht / Play Store | **Eingeschränkt** | Sideload-APK | Kahoot-Nutzungsbedingungen untersagen Automatisierung typischerweise. Google Play lehnt Accessibility-Services ab, die nicht der Barrierefreiheit dienen. Nutzung nur in privaten, einvernehmlichen Runden auf eigene Verantwortung. |

## Fazit der Analyse

Der Kern der ursprünglichen Idee ist technisch umsetzbar: **automatische Erkennung ohne manuelle
Screenshot-Aktion** und **schnelle Bedienung** funktionieren über offizielle Android-Schnittstellen.
Die Grenze liegt bei der *Qualität* der Antwort: ohne kostenpflichtige Cloud-KI bleibt ein
hybrides System aus Ausdruckauswertung + kleiner Wissensbasis + optionalem lokalen LLM.
Genau diese Grenze ist in der App sichtbar gemacht (Sicherheitswert, Engine-Name), statt sie
zu verschweigen.
