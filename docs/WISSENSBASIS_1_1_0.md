# Offline-Wissensbasis 1.1.0 — Umfang, Quellen, QA und Grenzen

Stand: 19.12.2026 · Version `1.1.0` (versionCode `2`) · Getestet auf JVM, nicht auf einem Android-Gerät.

## 1. Ergebnis auf einen Blick

| Kennzahl | Vorher (1.0.0) | Jetzt (1.1.0) |
|---|---:|---:|
| Fakten gesamt | 53 | **1.558** |
| Deutsch | 0 (nur Suchbegriffe) | **706** |
| Chemie | 0 (nur Suchbegriffe) | **447** |
| Biologie | 0 (nur Suchbegriffe) | **368** |
| Weitere Fächer | 53 | 37 |
| Unit-Tests | 27 | **40** |
| Wissenssuche | lineare Suche über 53 Einträge | **0,1116 ms/Anfrage** (n=1000, 1000 Treffer) |
| Solver-Durchschnitt | 0,414 ms/Frage | **0,234 ms/Frage** (n=100) |
| INTERNET-Berechtigung | nein | **nein** |
| Release-APK | 47.840.779 Bytes | 47.922.699 Bytes |

Die Zahlen stammen aus `KnowledgeBaseTest` und `PerformanceTest`
(`app/build/test-results/testDebugUnitTest/*.xml`), nicht aus Schätzungen.

## 2. Fakten je Fach (exakt)

| Fach | Fakten | Anteil |
|---|---:|---:|
| GERMAN | 706 | 45,3 % |
| CHEMISTRY | 447 | 28,7 % |
| BIOLOGY | 368 | 23,6 % |
| GEOGRAPHY | 13 | 0,8 % |
| PHYSICS | 7 | 0,4 % |
| HISTORY | 6 | 0,4 % |
| ENGLISH | 5 | 0,3 % |
| GENERAL | 4 | 0,3 % |
| MATH | 2 | 0,1 % |
| **Gesamt** | **1.558** | **100 %** |

Anforderungen: Deutsch ≥ 350 ✅ · Chemie ≥ 350 ✅ · Biologie ≥ 300 ✅ · Gesamt ≥ 1.000 ✅.

### Aufteilung nach Themen

- **Deutsch (706):** 146 Zeitformen-Fakten (73 unregelmäßige Verben × Präteritum/Perfekt),
  189 Fremdwörter mit Bedeutung, 256 Synonym-/Sinnexplikationen (128 Paare × zwei Frageformen)
  sowie 115 redaktionelle Fakten zu Rechtschreibung, Zeichensetzung, Wortarten, Satzgliedern,
  Satzbau, Aktiv/Passiv, Grammatik, Literatur und Sprachverständnis.
- **Chemie (447):** 236 automatisch aus dem Periodensystem abgeleitete Fakten
  (118 Elemente × Elementsymbol/Protonenzahl) plus 211 kuratierte Fakten zu Atomen und Molekülen,
  Bindungen, Säuren/Basen, pH, Reaktionsgleichungen, Redox, Salzen, Stoffgemischen,
  organischer Chemie, Formeln, Elektrochemie, Aggregatzuständen, Laborsicherheit und Mol/Konzentration.
- **Biologie (368):** Zellen und Organellen, Genetik, menschlicher Körper, Immunsystem,
  Stoffwechsel und Ernährung, Fotosynthese, Zellatmung, Evolution, Ökologie, Pflanzen und Tiere.
- **Weitere Fächer (37):** die bewahrten alten Fakten zu Hauptstädten, Kontinenten, Flüssen,
  physikalischen Einheiten, Weltkriegen, Wiedervereinigung, unregelmäßigen englischen Verben,
  Pluralformen, Regenbogen, Planeten, Woche/Jahr und Dreiecksgeometrie.

## 3. Datenformat und Qualitätsregeln

Jeder Eintrag ist eine `KnowledgeFact` mit:

- stabiler ID `F0001` … `F1558` (deterministisch aus der Reihenfolge),
- Fach, Kategorie, eindeutiger Frage, korrekter Antwort,
- verständlicher Erklärung (mindestens 15 Zeichen) und
- mindestens zwei kleingeschriebenen, doppelfreien Suchbegriffen.

Automatisiert geprüft (`KnowledgeBaseTest`):

1. Gesamtzahl und Fächer-Mindestzahlen.
2. Eindeutige IDs.
3. Keine doppelten `(Fach, Frage, Antwort)`-Tripel.
4. Keine doppelten `(Fach, Kategorie, Frage)`-Tripel.
5. Vollständige Felder, Frage mit `?`, keine Platzhalter.
6. Neun harte Faktenstichproben (z. B. Hauptstadt Frankreich = Paris,
   Elementsymbol Gold = Au, 46 Chromosomen menschlicher Körperzellen,
   Präteritum von „gehen“ = ging, Mauerfall = 1989).
7. Antwortabgleich über **alle** 1.558 Fakten mit drei Distraktoren: **100 %** Trefferquote.
8. Synonymerkennung (`Auto ≈ Kraftwagen`, `Substantiv ≈ Nomen`, `DNA ≈ Erbsubstanz`)
   und Ablehnung unsinniger Paare.
9. Zahlenvergleich inkl. Tippfehler (`Parris` → `Paris`, `36` gegen `24/15`).
10. Vage Fragen liefern **keinen** Treffer („Was ist das?“, leerer Text, Unsinnsfrage).
11. Suche über alle 1.558 Fakten: 1.000 Anfragen in angenähert 112 ms, 1.000 Treffer.

## 4. Such- und Antwortlogik

- **Invertierter Index:** Token → Fact-IDs, einmalig lazy aufgebaut; Stoppwörter werden entfernt,
  seltene Begriffe erhalten höheres Gewicht (IDF). Umlaute werden nach ASCII normalisiert,
  daher funktionieren „Präteritum“ und „prateritum“ gleichermaßen.
- **Synonyme:** `Synonyms.kt` enthält ~130 Gruppen. Suchbegriffe werden um Synonyme mit
  halbem Gewicht erweitert, der Antwortvergleich nutzt dieselben Gruppen.
- **Keine Sättigung:** Die Relevanz ist die gewichtete Token-Abdeckung, nicht ein gekappter
  Rohscore. Sonst würden viele Hauptstadt-Fragen denselben Wert 1,0 erhalten.
- **Ambiguität:** Liegt der Abstand zum zweitbesten Kandidaten unter 0,07, wird der Treffer
  als ambig markiert und vom Solver verworfen.
- ** question-only-Suche:** Es wird nur der erkannte Fragetext durchsucht, nie der Text der
  Antwortoptionen. Distraktoren können daher keine falsche Faktenzuordnung auslösen.
- **Sicherheit:** Mathematik ≥ 0,90 bei eindeutigem Optionsabstand; Wissensbasis maximal 0,92;
  bei knappen Optionsabständen wird die Sicherheit zusätzlich gedämpft. Ohne belastbaren
  Treffer erscheint „Keine belastbare Lösung“ mit Sicherheit 0 — **nie eine erfundene Antwort**.

## 5. Quellen und Erstellungsweise

Es wurden **keine externen Dienste, keine Cloud-API, keine kostenpflichtigen Datenbanken
und keine Downloads** verwendet. Die Fakten wurden redaktionell aus gesichertem Standardwissen
erstellt:

- **Periodensystem:** die 118 anerkannten Elemente mit Ordnungszahl, Symbol und deutschem Namen
  (deterministisch aus einer Tabelle erzeugt).
- **Chemie/Physik/Mathematik:** etablierte Schul- und Standardformeln (z. B. `c1·V1 = c2·V2`,
  SI-Einheiten, Shunting-Yard-Auswerter), bereits im Projekt vorhanden und jetzt als Fakten
  ausformuliert.
- **Biologie/Deutsch:** allgemein gesicherte Lehrplan-Inhalte (Zellbiologie, Genetik, Immunologie,
  Ökologie, Grammatik, Rechtschreibung, Literatur). Fachbegriffe wurden bewusst in der
  ASCII-freundlichen Schreibweise der Tabelle (`Koerperzelle`, `Gaerung`) ergänzt; die Suche
  normalisiert beide Varianten auf dieselbe Form.
- **Altbestand:** die 53 alten Einträge wurden in `GeneralFacts.kt` inhaltlich erhalten und
  teilweise umformuliert, statt sie zu verlieren.

Es wurde **keine externe Quelle im Internet nachgeladen oder zitiert**; die Angabe „Quellen“
bedeutet hier die fachliche Herkunft aus Standardwissen, nicht eine bibliografische Prüfung
einzelner Sätze. Für Prüfungssituationen sind die Fakten ausdrücklich **nicht** gedacht.

## 6. Was jetzt tatsächlich offline funktioniert

1. **Mathematik:** Ausdrücke mit `+ - * / ^ %`, Klammern, `sqrt/sin/cos/tan/abs/ln/log/round`,
   `pi`, `e`, implizite Multiplikation, Prozent- und Textaufgaben. Sicherer Parser, kein `eval`.
2. **Deutsch:** Zeitformen u. a. für 73 unregelmäßige Verben, Fremdwörter, Synonyme,
   Rechtschreibung (dass/das, wieder/wider, seit/seid), Zeichensetzung, Wortarten, Satzglieder,
   Verbstellung, Aktiv/Passiv, Konjunktiv/Imperativ, Literaturformen und Autoren.
3. **Chemie:** Elemente/Symbole/Protonenzahlen, Atombau, Bindungen, Säuren/Basen, pH,
   Reaktionsgleichungen, Redox, Salze, Trennverfahren, organische Chemie, Formeln,
   Elektrochemie, Mol und Konzentration, Laborsicherheit.
4. **Biologie:** Organellen, Genetik, Mensch/Organe, Immunsystem, Stoffwechsel, Fotosynthese,
   Zellatmung, Evolution, Ökologie, Pflanzen, Tiere.
5. **Allgemein:** Hauptstädte, Kontinente, Physik-Einheiten, historische Jahreszahlen,
   Englisch, Plural, Geometrie.
6. **Antwortwahl:** Vergleich mit erkannten Optionen inkl. Tippfehlern, Synonymen und Zahlen.
7. **Eingabe:** Accessibility-Knoten → gebündelte On-Device-OCR → Screenshot-Fallback (API 30+).
8. **Ausgabe:** Anzeige von Vorschlag, Sicherheit, Quelle, Dauer und Speicher; automatisches
   Antippen nur nach ausdrücklicher Freischaltung.

**Nicht möglich/offline nicht garantiert:** beliebige aktuelle Ereignisse, sehr ungewöhnliche
Formulierungen außerhalb der Index-Begriffe, Bilder/Rätsel ohne Text, mehrere gleich gut
passende Fakten (bewusst keine Antwort), OSHA-/Prüfungsrelevanz, sowie alles, was ein
lokales LLM oder eine Cloud-KI bisher geleistet hätte (der Hook bleibt optional und leer).

## 7. Bekannte Einschränkungen

- Die Biologie-Tabelle nutzt transliterierte Schreibweisen; die Anzeige zeigt diese genau so.
  Die Suche ist umlautunabhängig, die optische Darstellung ist es nicht.
- Die Wissensbasis ist bewusst **statisch**; es gibt kein Lernen aus früheren Spielrunden.
- Ein am Gerät gemessener RAM-/Akkuverbrauch liegt nicht vor (`adb devices` war leer).
  Der Index wird jedoch nur einmal erzeugt und danach unverändert gehalten; die Release-APK
  ist nur um ca. 82 KB gewachsen.
- Die Namen „KahootAssistant“ und „Quiz Assistant“ bezeichnen dasselbe Projekt; die App
  wird ausschließlich für private, nichtkommerzielle Versuche angeboten.

## 8. Reproduktion

```powershell
cd C:\Users\BAHAA\Documents\Codex\2026-10-26\KahootAssistant
.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease --no-daemon
```

Danach: `outputs/quiz-assistant-debug.apk`, `outputs/quiz-assistant-release.apk`,
`app/build/test-results/testDebugUnitTest/*.xml`.
