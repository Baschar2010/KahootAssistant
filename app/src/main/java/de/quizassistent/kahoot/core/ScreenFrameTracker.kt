package de.quizassistent.kahoot.core

/**
 * Ein einzelner Bildschirm-Frame aus Accessibility, OCR oder beiden Quellen.
 * `frameVersion` ändert sich nur, wenn tatsächlich ein neues Bild eingegangen ist.
 */
data class ScreenFrame(
    val lines: List<RawTextLine>,
    val source: CaptureSource = CaptureSource.UNKNOWN,
    val packageName: String? = null,
    val timestampMs: Long = System.currentTimeMillis(),
    val frameVersion: Long = 0L
)

enum class FrameDecision { NOT_KAHOOT, NO_QUESTION, UNCHANGED, OPTIONS_CHANGED, NEW_QUESTION }

data class FrameAnalysis(
    val decision: FrameDecision,
    val question: RecognizedQuestion?,
    val detection: KahootScreenDetector.Detection,
    val screenKey: String,
    val sequence: Long,
    val reason: String
)

/**
 * Erkennt neue Fragen ohne jeden Screenshot durch den Nutzer und verhindert, dass
 * Timer-Updates oder wiederholte Accessibility-Events dieselbe Frage erneut lösen.
 *
 * Die Identität besteht aus Frage UND Antwortoptionen. Bei einem schnellen Fragenwechsel
 * erhöht sich `sequence`; asynchrone OCR-Ergebnisse mit einer alten Sequenz werden verworfen.
 */
class ScreenFrameTracker {

    private var lastScreenKey = ""
    private var lastIdentityKey = ""
    private var lastQuestion: RecognizedQuestion? = null
    private var sequence = 0L

    val currentSequence: Long get() = sequence

    private companion object {
        val TIMER_OR_QUIZ = Regex(
            "^\\d{1,2}:\\d{2}$|^(frage|question|antwort|answer|zeit|time|punkte|points|spieler|players)\\b",
            RegexOption.IGNORE_CASE
        )
    }

    fun analyze(frame: ScreenFrame, preParsed: RecognizedQuestion? = null): FrameAnalysis {
        val texts = frame.lines.map { it.text }
        val parsed = preParsed ?: QuestionParser.parseWithLines(frame.lines, frame.source)
        val structured = parsed != null && parsed.options.size >= 2 &&
            parsed.text.length >= 8 &&
            (parsed.options.size >= 3 || texts.any { TIMER_OR_QUIZ.matches(TextNormalizer.display(it)) })
        val detection = KahootScreenDetector.detect(texts, frame.packageName, structured)
        if (!detection.detected) {
            reset()
            return FrameAnalysis(FrameDecision.NOT_KAHOOT, null, detection, "", sequence, detection.reason)
        }

        // Nur semantisch relevante Zeilen; Timer und Kahoot-UI-Rauschen zählen nicht.
        val screenKey = (parsed?.rawLines ?: emptyList()).joinToString("|") { TextNormalizer.ascii(it) }
        if (screenKey == lastScreenKey && lastQuestion != null) {
            return FrameAnalysis(
                FrameDecision.UNCHANGED, lastQuestion, detection, screenKey, sequence,
                "Unveränderter Fragestand"
            )
        }
        lastScreenKey = screenKey

        if (parsed == null || parsed.options.size < 2) {
            lastIdentityKey = ""
            lastQuestion = null
            return FrameAnalysis(
                FrameDecision.NO_QUESTION, null, detection, screenKey, sequence,
                "Kahoot sichtbar, aber keine vollständige Frage mit Antworten"
            )
        }

        val decision: FrameDecision
        val reason: String
        if (parsed.identityKey == lastIdentityKey) {
            decision = FrameDecision.UNCHANGED
            reason = "Gleicher Frageninhalt, nur Oberfläche geändert"
        } else {
            val sameQuestion = lastQuestion?.fingerprint == parsed.fingerprint
            decision = if (sameQuestion) FrameDecision.OPTIONS_CHANGED else FrameDecision.NEW_QUESTION
            reason = if (sameQuestion) "Antwortoptionen geändert" else "Neue Frage erkannt"
            lastIdentityKey = parsed.identityKey
            sequence++
        }
        lastQuestion = parsed
        return FrameAnalysis(decision, parsed, detection, screenKey, sequence, reason)
    }

    fun reset() {
        lastScreenKey = ""
        lastIdentityKey = ""
        lastQuestion = null
        sequence = 0L
    }
}
