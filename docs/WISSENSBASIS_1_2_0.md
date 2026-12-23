# Offline-Wissensbasis 1.2.0 — Umfang, Quellen, QA und Grenzen

Stand: 23.12.2026 · Version `1.2.0` (versionCode `3`) · Getestet auf JVM, nicht auf einem Android-Gerät.

## 1. Ergebnis auf einen Blick

| Kennzahl | 1.1.0 | 1.2.0 |
|---|---:|---:|
| Fakten gesamt | 1.558 | **2.849** |
| Schulfächer | 9 | **17 + Allgemeinwissen** |
| Deutsch | 706 | **828** |
| Chemie | 447 | **478** |
| Biologie | 368 | **413** |
| Weitere Fächer | 37 | **1.130** |
| Unit-Tests | 40 | **57** |
| Wissenssuche | 0,1116 ms/Anfrage | **0,1637 ms/Anfrage** (n=1000, 1000 Treffer) |
| Solver-Durchschnitt | 0,234 ms/Frage | **0,167 ms/Frage** (n=100) |
| INTERNET-Berechtigung | nein | **nein** |
| Release-APK | 47.922.699 Bytes | **48.103.579 Bytes** |

Die Zahlen stammen aus `KnowledgeBaseTest`, `PerformanceTest`, `RecognitionPipelineTest` und
`SelfTestRunnerTest` (`app/build/test-results/testDebugUnitTest/*.xml`), nicht aus Schätzungen.

## 2. Fakten je Fach (exakt aus dem Testlauf)

| Fach | Fakten | Anteil |
|---|---:|---:|
| GERMAN | 828 | 29,1 % |
| CHEMISTRY | 478 | 16,8 % |
| BIOLOGY | 413 | 14,5 % |
| MATH | 131 | 4,6 % |
| PHYSICS | 117 | 4,1 % |
| COMPUTER_SCIENCE | 110 | 3,9 % |
| GEOGRAPHY | 96 | 3,4 % |
| HISTORY | 89 | 3,1 % |
| FRENCH | 80 | 2,8 % |
| ENGLISH | 72 | 2,5 % |
| CIVICS | 70 | 2,5 % |
| ECONOMICS | 70 | 2,5 % |
| TECHNOLOGY | 70 | 2,5 % |
| RELIGION_ETHICS | 70 | 2,5 % |
| MUSIC | 54 | 1,9 % |
| ART | 48 | 1,7 % |
| SPORTS | 43 | 1,5 % |
| GENERAL | 10 | 0,4 % |
| **Gesamt** | **2.849** | **100 %** |

Anforderungen: Deutsch ≥ 350 ✅ · Chemie ≥ 350 ✅ · Biologie ≥ 300 ✅ · Gesamt ≥ 1.000 ✅ ·
alle 17 Schulfächer ≥ 40 ✅.

Detaillierte Themen und ehrlicher Abdeckungsstatus:
[`LEHRPLAN_ABDECKUNG_10_RBW.md`](LEHRPLAN_ABDECKUNG_10_RBW.md).

## 3. Datenformat und Qualitätsregeln

Jeder Eintrag ist eine `KnowledgeFact` mit:

- stabiler ID `F0001` … `F2849` (deterministisch aus der Reihenfolge),
- Fach, Kategorie, eindeutiger Frage, korrekter Antwort,
- verständlicher Erklärung (mindestens 15 Zeichen) und
- mindestens zwei kleingeschriebenen, doppelfreien Suchbegriffen.

Automatisiert geprüft (`KnowledgeBaseTest`, 14 Tests):

1. Gesamtzahl und Fächer-Mindestzahlen inklusive aller 17 Schulfächer.
2. Eindeutige IDs.
3. Keine doppelten `(Fach, Frage, Antwort)`-Tripel.
4. Keine doppelten `(Fach, Kategorie, Frage)`-Tripel.
5. Vollständige Felder, Frage mit `?`, keine Platzhalter.
6. Neun harte Faktenstichproben (z. B. Hauptstadt Frankreich = Paris,
   Elementsymbol Gold = Au, 46 Chromosomen menschlicher Körperzellen,
   Präteritum von „gehen“ = ging, Mauerfall = 1989).
7. Antwortabgleich über **alle** 2.849 Fakten mit drei Distraktoren: ≥ 90 % Trefferquote.
8. Synonymerkennung (`Auto ≈ Kraftwagen`, `Substantiv ≈ Nomen`, `DNA ≈ Erbsubstanz`)
   und Ablehnung unsinniger Paare.
9. Zahlenvergleich inkl. Tippfehler (`Parris` → `Paris`, `36` gegen `24/15`).
10. Vage Fragen liefern **keinen** Treffer („Was ist das?“, leerer Text, Unsinnsfrage).
11. Umformulierte Fragen finden den bekannten Fakt; unbekannte Fragen bleiben still.
12. Suche über alle 2.849 Fakten: 1.000 Anfragen, 1.000 Treffer, 0,1637 ms/Anfrage.

## 4. Such- und Antwortlogik

- **Invertierter Index:** Token → Fact-IDs, einmalig lazy aufgebaut; Stoppwörter werden entfernt,
  seltene Begriffe erhalten höheres Gewicht (IDF). Umlaute werden nach ASCII normalisiert,
  daher funktionieren „Präteritum“ und „prateritum“ gleichermaßen.
- **Synonyme:** `Synonyms.kt` enthält ~130 Gruppen. Suchbegriffe werden um Synonyme mit
  halbem Gewicht erweitert, der Antwortvergleich nutzt dieselben Gruppen.
- **Abdeckungsregel:** Ein Kandidat muss den Großteil der ursprünglichen, bedeutungstragenden
  Fragebegriffe abdecken; Synonyme zählen nicht als zusätzliche eigenständige Wörter.
  Dadurch erzeugen einzelne häufige Wörter keine Fehlsicherheit.
- **Ambiguität:** Liegt der Abstand zum zweitbesten Kandidaten unter 0,07, wird der Treffer
  als ambig markiert und vom Solver verworfen.
- **Question-only-Suche:** Es wird nur der erkannte Fragetext durchsucht, nie der Text der
  Antwortoptionen. Distraktoren können daher keine falsche Faktenzuordnung auslösen.
- **Sicherheit:** Mathematik ≥ 0,90 bei eindeutigem Optionsabstand; Wissensbasis maximal 0,92;
  bei knappen Optionsabständen wird die Sicherheit zusätzlich gedämpft. Ohne belastbaren
  Treffer erscheint „Keine belastbare Lösung“ mit Sicherheit 0 — **nie eine erfundene Antwort**.

## 5. Quellen und Erstellungsweise

Es wurden **keine externen Dienste, keine Cloud-API, keine kostenpflichtigen Datenbanken
und keine Downloads** verwendet. Die Fakten wurden redaktionell aus gesichertem Standardwissen
in Kotlin-Quelldateien unter `app/src/main/java/de/quizassistent/kahoot/solver/` erstellt:

- **Basistabellen (1.1.0):** Periodensystem (118 Elemente), unregelmäßige Verben, Fremdwörter,
  Synonyme, Chemie/Biologie/Deutsch sowie der bewahrte Altbestand.
- **Ergänzungsblöcke (1.2.0):** `AdditionalFacts.kt` (210), `Grade10EconomicsTechFacts.kt` (205),
  `Grade10LanguagesEthicsFacts.kt` (190), `Grade10HumanitiesFacts.kt` (220),
  `Grade10GermanMathFacts.kt` (245), `Grade10ScienceFacts.kt` (218 → 161 nach Duplikatbereinigung),
  `Grade10EnglishFacts.kt` (60). 57 doppelte Einträge aus parallelen Blöcken wurden entfernt.

Es wurde **keine externe Quelle im Internet nachgeladen oder zitiert**; die Angabe „Quellen“
bedeutet hier die fachliche Herkunft aus Standardwissen, nicht eine bibliografische Prüfung
einzelner Sätze. Für Prüfungssituationen sind die Fakten ausdrücklich **nicht** gedacht.

## 6. Was jetzt tatsächlich offline funktioniert

1. **Mathematik:** Ausdrücke mit `+ - * / ^ %`, Klammern, `sqrt/sin/cos/tan/abs/ln/log/round`,
   `pi`, `e`, implizite Multiplikation, Prozent- und Textaufgaben. Sicherer Parser, kein `eval`.
2. **Deutsch:** Zeitformen, Fremdwörter, Synonyme, Rechtschreibung, Zeichensetzung, Wortarten,
   Satzglieder, Satzbau, Aktiv/Passiv, Konjunktiv/Imperativ, Literatur, Erörterung, Gedichte.
3. **Englisch & Französisch:** Zeiten, Modalverben, Passiv, indirekte Rede, Bedingungssätze,
   Vokabeln, Übersetzung, französische Artikel/Adjektive/Pronomen und Zeitformen.
4. **Naturwissenschaften:** Biologie (Zellen, Genetik, Immunsystem, Evolution, Ökologie, Mensch),
   Chemie (Elemente, Bindungen, Säuren/Basen, Redox, organische Chemie, Mol, Labor),
   Physik (Mechanik, Elektrizität, Optik, Wellen, Wärmelehre).
5. **Gesellschaft & Technik:** Geschichte, Geografie, Gemeinschaftskunde, Wirtschaft,
   Informatik, Technik, Religion/Ethik, Musik, Kunst, Sport.
6. **Antwortwahl:** Vergleich mit erkannten Optionen inkl. Tippfehlern, Synonymen und Zahlen.
7. **Eingabe:** Accessibility-Knoten → gebündelte On-Device-OCR → Screenshot-Fallback (API 30+),
   nun mit Kahoot-Detektor, Textfusion, Sequenz-Guard und Timerunterdrückung.
8. **Ausgabe:** Anzeige von Vorschlag, Sicherheit, Quelle, Dauer, Sequenz und Speicher;
   automatisches Antippen nur nach ausdrücklicher Freischaltung; expliziter Selbsttest.

**Nicht möglich/offline nicht garantiert:** beliebige aktuelle Ereignisse, sehr ungewöhnliche
Formulierungen außerhalb der Index-Begriffe, Bilder/Rätsel ohne Text, mehrere gleich gut
passende Fakten (bewusst keine Antwort), längere eigene Schülertexte und formale Beweise,
sowie alles, was ein lokales LLM oder eine Cloud-KI bisher geleistet hätte (der Hook bleibt
optional und leer).

## 7. Bekannte Einschränkungen

- Die Biologie-Tabelle nutzt teilweise transliterierte Schreibweisen; die Suche ist
  umlautunabhängig, die optische Darstellung ist es nicht.
- Die Wissensbasis ist bewusst **statisch**; es gibt kein Lernen aus früheren Spielrunden.
- Ein am Gerät gemessener RAM-/Akkuverbrauch liegt nicht vor (`adb devices` war leer).
- Die Namen „KahootAssistant“ und „Quiz Assistant“ bezeichnen dasselbe Projekt; die App
  wird ausschließlich für private, nichtkommerzielle Versuche angeboten.

## 8. Reproduktion

```powershell
cd C:\Users\BAHAA\Documents\Codex\2026-10-26\KahootAssistant
.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease --no-daemon
```

Danach: `outputs/quiz-assistant-debug.apk`, `outputs/quiz-assistant-release.apk`,
`app/build/test-results/testDebugUnitTest/*.xml`.
