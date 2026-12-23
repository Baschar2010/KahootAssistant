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
        "pin" to 1,
        "question" to 1,
        "frage" to 1
    )

    fun isKahootPackage(packageName: String?): Boolean {
        val value = packageName?.lowercase(Locale.ROOT)?.trim() ?: return false
        return value in PACKAGES || value.contains("kahoot")
    }

    fun detect(lines: List<String>, packageName: String? = null): Detection {
        if (isKahootPackage(packageName)) {
            return Detection(true, 100, "Kahoot-Prozess im Vordergrund", true)
        }
        val joined = TextNormalizer.ascii(lines.joinToString(" "))
        var score = 0
        for ((marker, weight) in TEXT_MARKERS) {
            if (TextNormalizer.ascii(marker) in joined) score += weight
        }
        return if (score >= 3) {
            Detection(true, score, "Kahoot-Oberfläche anhand von Text erkannt ($score)")
        } else {
            Detection(false, score, "Keine Kahoot-Oberfläche erkannt")
        }
    }
}
