package de.quizassistent.kahoot.scan

import de.quizassistent.kahoot.core.Bounds
import de.quizassistent.kahoot.core.CaptureSource
import de.quizassistent.kahoot.core.RawTextLine
import de.quizassistent.kahoot.core.ScreenFrame

/**
 * Synthetische Kahoot-Frames für den expliziten Selbsttest.
 *
 * Diese Frames dienen ausschließlich der Prüfung der Erkennung. Es gibt keine Verbindung zu
 * einem echten Kahoot-Spiel und keine automatische Antwortabgabe.
 */
object SampleScreens {

    private fun a(text: String, left: Int = 40, top: Int = 300): RawTextLine =
        RawTextLine(text, Bounds(left, top, left + 620, top + 90), CaptureSource.ACCESSIBILITY)

    private fun o(text: String, left: Int = 40, top: Int = 300): RawTextLine =
        RawTextLine(text, Bounds(left, top, left + 620, top + 90), CaptureSource.OCR)

    /** Normaler Fall: Accessibility liefert Frage und Optionen inklusive Bounds. */
    val mathQuestion = ScreenFrame(
        lines = listOf(
            a("Kahoot!", 40, 40),
            a("Frage 3 von 10", 40, 90),
            a("Was ist 12 * 3?", 40, 180),
            a("A) 12", 60, 340),
            a("B) 36", 60, 450),
            a("C) 24", 60, 560),
            a("D) 6", 60, 670)
        ),
        source = CaptureSource.ACCESSIBILITY,
        packageName = "com.kahoot.kahoot",
        frameVersion = 1L
    )

    /** Nur der Timer hat sich geändert – darf keine neue Frage auslösen. */
    val mathQuestionTimerChanged = mathQuestion.copy(
        lines = mathQuestion.lines + a("0:09", 900, 40),
        frameVersion = 2L
    )

    /** Text stammt aus einem Bild: OCR liefert Positionen, kein Accessibility-Knoten. */
    val imageQuestion = ScreenFrame(
        lines = listOf(
            o("Kahoot!", 40, 40),
            o("Was ist die Hauptstadt von Frankreich?", 40, 180),
            o("■ A) Berlin", 60, 340),
            o("■ B) Paris", 60, 450),
            o("■ C) Rom", 60, 560),
            o("■ D) Madrid", 60, 670)
        ),
        source = CaptureSource.OCR,
        packageName = null,
        frameVersion = 3L
    )

    /** Schneller Fragenwechsel mit derselben Optionenstruktur. */
    val nextQuestion = ScreenFrame(
        lines = listOf(
            a("Kahoot!", 40, 40),
            a("Frage 4 von 10", 40, 90),
            a("Wie viele Chromosomen hat eine menschliche Koerperzelle?", 40, 180),
            a("A) 23", 60, 340),
            a("B) 46", 60, 450),
            a("C) 22", 60, 560),
            a("D) 48", 60, 670)
        ),
        source = CaptureSource.ACCESSIBILITY,
        packageName = "com.kahoot.kahoot",
        frameVersion = 4L
    )

    /** Auswertung: Kahoot ist sichtbar, aber es gibt keine beantwortbare Frage. */
    val leaderboard = ScreenFrame(
        lines = listOf(
            a("Kahoot!", 40, 40),
            a("Leaderboard", 40, 140),
            a("Rangliste", 40, 220),
            a("Punktestand", 40, 300)
        ),
        source = CaptureSource.ACCESSIBILITY,
        packageName = "com.kahoot.kahoot",
        frameVersion = 5L
    )

    /** Fremde App: darf nicht als Kahoot erkannt werden. */
    val unrelatedApp = ScreenFrame(
        lines = listOf(a("Wetterbericht", 40, 80), a("Morgen regnet es", 40, 160)),
        source = CaptureSource.ACCESSIBILITY,
        packageName = "com.example.weather",
        frameVersion = 6L
    )

    /** Zwei Fragen im Wechsel für die Geschwindigkeitsmessung. */
    val speedFrames: List<ScreenFrame> = listOf(mathQuestion, imageQuestion)
}
