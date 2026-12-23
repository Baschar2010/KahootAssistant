package de.quizassistent.kahoot.scan

import de.quizassistent.kahoot.core.CaptureSource
import de.quizassistent.kahoot.core.FrameDecision
import de.quizassistent.kahoot.core.KahootScreenDetector
import de.quizassistent.kahoot.core.QuestionParser
import de.quizassistent.kahoot.core.ScreenFrameTracker
import de.quizassistent.kahoot.solver.SolverEngine

data class SelfTestStep(
    val name: String,
    val passed: Boolean,
    val detail: String,
    val elapsedMs: Long
)

data class SelfTestReport(
    val steps: List<SelfTestStep>,
    val totalMs: Long
) {
    val passed: Boolean get() = steps.all { it.passed }
    val summary: String get() = if (passed) "Selbsttest bestanden" else "Selbsttest fehlgeschlagen"
}

/**
 * Reproduzierbarer Offline-Selbsttest mit synthetischen Kahoot-Frames.
 *
 * Er nutzt exakt dieselbe Parser-, Tracker- und Solver-Logik wie der Live-Betrieb,
 * ruft aber bewusst keinen Accessibility-Dienst auf und löst keine Berührung aus.
 */
object SelfTestRunner {

    fun run(): SelfTestReport {
        val totalStarted = System.nanoTime()
        val steps = mutableListOf<SelfTestStep>()

        fun check(name: String, block: () -> Pair<Boolean, String>) {
            val started = System.nanoTime()
            val (ok, detail) = try {
                block()
            } catch (e: Exception) {
                false to "Ausnahme: ${e.message}"
            }
            steps += SelfTestStep(name, ok, detail, (System.nanoTime() - started) / 1_000_000L)
        }

        check("Kahoot-Prozess wird erkannt") {
            val d = KahootScreenDetector.detect(
                SampleScreens.mathQuestion.lines.map { it.text },
                SampleScreens.mathQuestion.packageName
            )
            d.detected to d.reason
        }

        check("Fremde App wird nicht als Kahoot erkannt") {
            val d = KahootScreenDetector.detect(
                SampleScreens.unrelatedApp.lines.map { it.text },
                SampleScreens.unrelatedApp.packageName
            )
            !d.detected to d.reason
        }

        check("Frage und vier Optionen inklusive Position gelesen") {
            val q = QuestionParser.parseWithLines(SampleScreens.mathQuestion.lines, CaptureSource.ACCESSIBILITY)
            val ok = q != null && q.text.contains("12 * 3") && q.options.size == 4 &&
                q.options[1].text == "36" && q.options[1].bounds != null
            ok to "Frage=${q?.text}, Optionen=${q?.options?.map { it.text }}"
        }

        check("Timer-Update gilt als unverändert") {
            val tracker = ScreenFrameTracker()
            tracker.analyze(SampleScreens.mathQuestion)
            val before = tracker.currentSequence
            val second = tracker.analyze(SampleScreens.mathQuestionTimerChanged)
            (second.decision == FrameDecision.UNCHANGED && tracker.currentSequence == before) to
                "${second.decision}, Sequenz $before -> ${tracker.currentSequence}"
        }

        check("Schneller Fragenwechsel erhöht die Sequenz") {
            val tracker = ScreenFrameTracker()
            tracker.analyze(SampleScreens.mathQuestion)
            val next = tracker.analyze(SampleScreens.nextQuestion)
            (next.decision == FrameDecision.NEW_QUESTION && next.sequence == 2L) to
                "${next.decision}, Sequenz ${next.sequence}"
        }

        check("Bildtext via OCR inklusive Bounds gelesen") {
            val q = QuestionParser.parseWithLines(SampleScreens.imageQuestion.lines, CaptureSource.OCR)
            val ok = q != null && q.options.size == 4 && q.options[1].text == "Paris" &&
                q.options[1].bounds != null
            ok to "Optionen=${q?.options?.map { it.text }}"
        }

        check("Auswertung erzeugt keine Antwort") {
            val tracker = ScreenFrameTracker()
            tracker.analyze(SampleScreens.mathQuestion)
            val board = tracker.analyze(SampleScreens.leaderboard)
            (board.decision == FrameDecision.NO_QUESTION && board.question == null) to
                "${board.decision}, ${board.reason}"
        }

        check("Matheaufgabe korrekt gelöst") {
            val q = QuestionParser.parseWithLines(SampleScreens.mathQuestion.lines, CaptureSource.ACCESSIBILITY)!!
            val r = SolverEngine().solve(q, 0.55f)
            (r.answer == "36" && r.optionIndex == 1) to
                "${r.answer} (%.0f %%), Option ${r.optionIndex}".format(r.confidence * 100)
        }

        check("Wissensfrage korrekt gelöst") {
            val q = QuestionParser.parseWithLines(SampleScreens.imageQuestion.lines, CaptureSource.OCR)!!
            val r = SolverEngine().solve(q, 0.55f)
            (r.answer == "Paris" && r.optionIndex == 1) to
                "${r.answer} (%.0f %%), Option ${r.optionIndex}".format(r.confidence * 100)
        }

        check("Unklare Frage bleibt ohne Antwort") {
            val q = QuestionParser.parse(
                listOf("Was ist das?", "A) Berlin", "B) Paris", "C) Rom", "D) Madrid")
            )!!
            val r = SolverEngine().solve(q, 0.55f)
            (r.answer == "Keine belastbare Lösung" && r.optionIndex == null) to
                "${r.answer}, Sicherheit ${r.confidence}"
        }

        check("Erkennungslogik schnell genug") {
            val tracker = ScreenFrameTracker()
            val frames = SampleScreens.speedFrames
            repeat(5) { tracker.analyze(frames[it % frames.size]) }
            val started = System.nanoTime()
            val rounds = 300
            repeat(rounds) { tracker.analyze(frames[it % frames.size]) }
            val avg = (System.nanoTime() - started) / 1_000_000.0 / rounds
            (avg < 2.0) to "${"%.4f".format(avg)} ms pro Frame (n=$rounds, JVM)"
        }

        val totalMs = (System.nanoTime() - totalStarted) / 1_000_000L
        return SelfTestReport(steps, totalMs)
    }
}
