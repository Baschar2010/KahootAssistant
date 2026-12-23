package de.quizassistent.kahoot.core

/**
 * Führt Accessibility-Text und OCR-Zeilen zusammen.
 *
 * Accessibility bleibt bevorzugt, weil dort echte klickbare Knoten und Bounds vorhanden sind.
 * OCR ergänzt nur Zeilen, die dort fehlen (z. B. Text in Bildern, Tabellen oder Grafiken).
 * Doppelte Zeilen werden anhand der normalisierten ASCII-Form entfernt.
 */
object ScreenTextMerger {

    fun merge(accessibility: List<RawTextLine>, ocr: List<OcrLine>): List<RawTextLine> {
        val merged = accessibility.toMutableList()
        val seen = accessibility.map { TextNormalizer.ascii(it.text) }.toMutableSet()
        for (line in ocr) {
            val key = TextNormalizer.ascii(line.text)
            if (key.isNotEmpty() && key !in seen) {
                seen.add(key)
                merged.add(RawTextLine(line.text, line.bounds, CaptureSource.OCR))
            }
        }
        return merged
    }
}
