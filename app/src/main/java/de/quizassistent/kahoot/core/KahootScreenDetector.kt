package de.quizassistent.kahoot.core

import java.util.Locale

/**
 * Erkennt, ob gerade eine Kahoot-Oberfläche sichtbar ist.
 *
 * Der Paketname ist ein starkes Signal. Falls er nicht verfügbar ist (z. B. bei reinen
 * OCR-Frames), werden typische Oberflächestexte gewichtet. Reine JVM-Logik, keine Android-API.
 */
object KahootScreenDetector {

    data class Detection(
        val detected: Boolean,
        val score: Int,
        val reason: String,
        val byPackage: Boolean = false
    )

    private val PACKAGES = setOf(
        "com.kahoot.kahoot",
        "com.kahoot.kahoot.game",
        "com.kahoot.kahoot.app",
        "com.kahoot.it"
    )

    private val TEXT_MARKERS = listOf(
        "kahoot" to 3,
        "leaderboard" to 2,
        "getting answers" to 2,
        "warten auf andere spieler" to 2,
        "nächste frage" to 2,
        "next question" to 2,
        "auswertung" to 2,
        "rangliste" to 2,
        "punktestand" to 1,
        "join at" to 1,
        "game pin" to 3,
        "kahoot.it" to 5,
        "nickname" to 2,
        "spitzname" to 2,
        "spiel-pin" to 3,
        "pin" to 1,
        "question" to 1,
        "frage" to 1
    )

    private val QUIZ_UI = Regex(
        "^\\d{1,2}:\\d{2}$|^(frage|question|antwort|answer|zeit|time|punkte|points|spieler|players)\\b",
        RegexOption.IGNORE_CASE
    )

    fun isKahootPackage(packageName: String?): Boolean {
        val value = packageName?.lowercase(Locale.ROOT)?.trim() ?: return false
        return value in PACKAGES || value.contains("kahoot")
    }

    /**
     * `structuredQuestion` ist true, wenn eine vollständige Frage mit mindestens
     * zwei Antwortoptionen geparst wurde. Auf manchen Geräten (Kahoot im Browser,
     * ROMs mit eingeschränkter Paketmeldung) fehlt sowohl Paketname als auch Logo-Text;
     * dann erkennt die Fragenstruktur plus Quiz-Oberfläche die Kahoot-Ansicht trotzdem.
     */
    fun detect(
        lines: List<String>,
        packageName: String? = null,
        structuredQuestion: Boolean = false
    ): Detection {
        if (isKahootPackage(packageName)) {
            return Detection(true, 100, "Kahoot-Prozess im Vordergrund", true)
        }
        val joined = TextNormalizer.ascii(lines.joinToString(" "))
        var score = 0
        for ((marker, weight) in TEXT_MARKERS) {
            if (TextNormalizer.ascii(marker) in joined) score += weight
        }
        if (score >= 3) {
            return Detection(true, score, "Kahoot-Oberfläche anhand von Text erkannt ($score)")
        }
        if (structuredQuestion && (score >= 1 || lines.any { QUIZ_UI.containsMatchIn(TextNormalizer.display(it)) })) {
            return Detection(true, score + 3, "Fragenbildschirm mit Antwortoptionen erkannt")
        }
        return Detection(false, score, "Keine Kahoot-Oberfläche erkannt")
    }
}
