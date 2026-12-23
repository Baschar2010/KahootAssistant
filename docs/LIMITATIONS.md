# Bekannte Einschränkungen

## Fachlich

1. **Kein allgemeines KI-Modell enthalten.** Die Antwortfindung nutzt einen mathematischen
   Auswerter und eine kleine statische Faktenbasis. Ein echtes lokales LLM wäre frei verfügbar
   (LiteRT-LM/Gemma), aber auf dem Redmi Note 14 Pro zu langsam und im Zeitbudget einer
   Kahoot-Frage nicht zuverlässig genug. Der `LocalSolver`-Hook ist vorbereitet, aber leer.
2. **Keine allgemeine Bilderkennung.** Bilder werden ausschließlich per OCR auf Text geprüft;
   Diagramme, Graphen, Bilderrätsel und chemische Strukturformeln werden nicht verstanden.
3. **Begrenztes Wissen.** Die statische Offline-Basis umfasst tausende geprüfte Fakten,
   aber nicht den ganzen Schulstoff und keine formalen Lehrplanzuordnungen. Bei unbekannten
   Fragen gibt die App bewusst keine Antwort mit hoher Sicherheit aus.
4. **Keine Variablengleichungen**, keine komplexe Bruch-/Einheitenrechnung, keine Analysis.
5. **Fachserkennung ist heuristisch** und kann bei mehrdeutigen Fragen daneben liegen.
6. **Antippen ist UI-abhängig.** Wenn Kahoot Antworten nicht als Accessibility-Knoten
  exponiert, greift die Koordinaten-Geste — die nur stimmt, wenn die erkannten Bounds
   den echten Buttons entsprechen.

## Technisch

7. **Gerätetests fehlen.** In der Entwicklungsumgebung war kein Android-Gerät per ADB
   verbunden. OCR-Genauigkeit, echte Bildschirm-Latenz, Speicherverbrauch zur Laufzeit und
   die Kompatibilität mit der konkreten Kahoot-Version sind **nicht** auf Hardware geprüft.
8. **MediaProjection verlangt eine Zustimmung pro Sitzung** und zeigt ein Aufnahme-Indikator.
   Es gibt keine "völlig unsichtbare" Bildschirmaufnahme ohne Root/ADB.
9. **`takeScreenshot()` kann von OEM-ROMs eingeschränkt werden**; secure Windows liefern
   schwarze Bilder. Die App loggt dann einen Fehler und nutzt MediaProjection.
10. **Speicher:** Der Release-APK ist ~47,8 MB groß, weil ML Kit das OCR-Modell und native
    Bibliotheken fest bindet. Bitmaps werden nicht nach jedem Frame explizit recycled.
11. **MIUI/Battery Optimization:** Ohne Ausnahme von der Akku-Optimierung kann Android
    Hintergrunddienste und Overlay beenden (siehe Installationsanleitung).

## Rechtlich / Nutzung

12. Kahoot untersagt Automatisierung in der Regel in seinen Nutzungsbedingungen. Die App
    ist ausschließlich für private, einvernehmliche Runden gedacht. Eine Nutzung für
    Prüfungen, Noten oder öffentliche Wettbewerbe ist ausdrücklich nicht vorgesehen.
13. Die APK ist mit dem Debug-Schlüssel signiert (Sideload). Für eine Play-Veröffentlichung
    wären ein eigener Release-Key, ein anderes Paket und eine Barrierefreiheits-Begründung
    nötig — vorgesehen ist das nicht.
