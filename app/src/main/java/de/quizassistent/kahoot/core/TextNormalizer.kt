package de.quizassistent.kahoot.core

import java.text.Normalizer
import java.util.Locale

object TextNormalizer {

    private val umlauts = mapOf(
        'ä' to "ae", 'ö' to "oe", 'ü' to "ue", 'ß' to "ss",
        'á' to "a", 'é' to "e", 'í' to "i", 'ó' to "o", 'ú' to "u",
        'à' to "a", 'è' to "e", 'ì' to "i", 'ò' to "o", 'ù' to "u",
        'ç' to "c", 'ñ' to "n"
    )

    /** NFKC + typografische Zeichen + Umlaute -> ASCII-Vergleichsform.*/
    fun ascii(value: String): String {
        val nfc = Normalizer.normalize(value, Normalizer.Form.NFKC)
        val sb = StringBuilder()
        for (ch in nfc.lowercase(Locale.ROOT)) {
            val mapped = umlauts[ch]
            if (mapped != null) {
                sb.append(mapped)
            } else if (ch.isLetterOrDigit()) {
                sb.append(ch)
            } else {
                sb.append(' ')
            }
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    /** Nur für die Anzeige: fasst Whitespace zusammen, behält Umlaute und Satzzeichen.*/
    fun display(value: String): String =
        value.replace('\u00A0', ' ').replace(Regex("\\s+"), " ").trim()

    private val markerPatterns = listOf(
        Regex("^\\s*[\\p{P}\\p{S}\\s]*[\\[\\(]?([A-Da-d1-4])[\\)\\]]?\\s*[\\.\\:\\)]\\s*"),
        Regex("^\\s*[\\p{P}\\p{S}\\s]*([A-Da-d])\\s+[-–—]\\s*")
    )

    private fun markerMatch(line: String): MatchResult? {
        val t = display(line)
        return markerPatterns.firstNotNullOfOrNull { it.find(t) }
    }

    /** Entfernt A)/B)/1./(C)/Bullet-Marker usw. und liefert den eigentlichen Antworttext. */
    fun stripMarker(line: String): String {
        val t = display(line)
        val m = markerMatch(t) ?: return t
        return t.substring(m.range.last + 1).trim()
    }

    fun markerOf(line: String): Char? =
        markerMatch(line)?.groupValues?.get(1)?.firstOrNull()?.uppercaseChar()

    fun tokens(value: String): Set<String> =
        ascii(value).split(' ').filter { it.length >= 3 }.toSet()

    /** Erste Zahl im Text, akzeptiert Komma und Punkt als Dezimaltrennzeichen.*/
    fun firstNumber(value: String): Double? {
        val m = Regex("[-+]?\\d+(?:[\\.,]\\d+)?").find(value) ?: return null
        return m.value.replace(',', '.').toDoubleOrNull()
    }

    fun allNumbers(value: String): List<Double> =
        Regex("[-+]?\\d+(?:[\\.,]\\d+)?").findAll(value)
            .mapNotNull { it.value.replace(',', '.').toDoubleOrNull() }.toList()
}
