package de.quizassistent.kahoot.core

/**Plattformunabhängige Datenmodelle, damit die Kernlogik auf der JVM testbar bleibt.*/

enum class Subject {
    MATH, GERMAN, ENGLISH, BIOLOGY, CHEMISTRY, PHYSICS, HISTORY, GEOGRAPHY,
    COMPUTER_SCIENCE, MUSIC, ART, SPORTS,
    FRENCH, CIVICS, ECONOMICS, TECHNOLOGY, RELIGION_ETHICS, GENERAL, UNKNOWN
}

enum class CaptureSource { ACCESSIBILITY, OCR, MERGED, UNKNOWN }

data class Bounds(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val centerX: Int get() = (left + right) / 2
    val centerY: Int get() = (top + bottom) / 2
    val width: Int get() = right - left
    val height: Int get() = bottom - top
}

/** Eine erkannte Textzeile mit optionaler Bildschirmposition (Accessibility oder OCR). */
data class RawTextLine(
    val text: String,
    val bounds: Bounds? = null,
    val source: CaptureSource = CaptureSource.UNKNOWN
)

/** OCR-Zeile mit Position; von ML Kit geliefert und in die gemeinsame Textliste überführt. */
data class OcrLine(val text: String, val bounds: Bounds?)

data class AnswerOption(
    val index: Int,
    val text: String,
    val bounds: Bounds? = null,
    val nodeId: String? = null
)

data class RecognizedQuestion(
    val text: String,
    val options: List<AnswerOption>,
    val subject: Subject,
    val source: CaptureSource,
    val rawLines: List<String> = emptyList(),
    val fingerprint: String = text.trim().lowercase(),
    /** Frage + Antwortoptionen in normalisierter Form; identifiziert eine konkrete Frage. */
    val identityKey: String = fingerprint
)

data class SolveResult(
    val optionIndex: Int?,
    val answer: String,
    val confidence: Float,
    val explanation: String,
    val engine: String,
    val durationMs: Long = 0L
)

enum class LogLevel { INFO, WARN, ERROR, SUCCESS }

data class ScanEvent(val timestampMs: Long, val level: LogLevel, val message: String)
