package de.quizassistent.kahoot.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** JVM-Tests für die neue, ohne Nutzer-Screenshot arbeitende Erkennungskette. */
class RecognitionPipelineTest {

    private fun line(text: String, source: CaptureSource = CaptureSource.OCR): RawTextLine =
        RawTextLine(text, Bounds(10, 20, 310, 60), source)

    private fun frame(
        question: String,
        options: List<String>,
        version: Long,
        packageName: String? = "com.kahoot.kahoot"
    ): ScreenFrame = ScreenFrame(
        lines = listOf(line("Kahoot!"), line(question)) + options.map { line(it) },
        source = CaptureSource.ACCESSIBILITY,
        packageName = packageName,
        frameVersion = version
    )

    @Test
    fun detectorTrustsKahootPackage() {
        val detection = KahootScreenDetector.detect(listOf("Beliebiger Text"), "COM.KAHOOT.KAHOOT")
        assertTrue(detection.detected)
        assertTrue(detection.byPackage)
        assertEquals(100, detection.score)
    }

    @Test
    fun detectorFindsKahootTextWithoutPackage() {
        val detection = KahootScreenDetector.detect(
            listOf("Kahoot!", "Rangliste", "Punktestand"), null
        )
        assertTrue(detection.detected)
        assertFalse(detection.byPackage)
        assertTrue(detection.score >= 3)
    }

    @Test
    fun detectorRejectsForeignScreen() {
        val detection = KahootScreenDetector.detect(
            listOf("Wetterbericht", "Morgen regnet es"), "com.example.weather"
        )
        assertFalse(detection.detected)
    }

    @Test
    fun parserAcceptsBracketsBulletsNumbersAndDashes() {
        val q = QuestionParser.parseWithLines(
            listOf(
                line("Welche Zahl ist eine Primzahl?"),
                line("(A) 4"),
                line("■ B) 7"),
                line("3. 9"),
                line("D - 12")
            ),
            CaptureSource.OCR
        )!!
        assertEquals(4, q.options.size)
        assertEquals("4", q.options[0].text)
        assertEquals("7", q.options[1].text)
        assertEquals("9", q.options[2].text)
        assertEquals("12", q.options[3].text)
        assertTrue(q.options.all { it.bounds != null })
    }

    @Test
    fun parserJoinsWrappedOptionLines() {
        val q = QuestionParser.parseWithLines(
            listOf(
                line("Welcher Planet ist der größte?"),
                line("A) Jupiter"),
                line("und seine Monde"),
                line("B) Saturn"),
                line("C) Mars"),
                line("D) Venus")
            ),
            CaptureSource.OCR
        )!!
        assertEquals(4, q.options.size)
        assertEquals("Jupiter und seine Monde", q.options[0].text)
    }

    @Test
    fun identityIgnoresUiNoiseButChangesWithOptions() {
        val clean = QuestionParser.parseWithLines(
            listOf(line("Was ist 12 * 3?"), line("A) 6"), line("B) 36"), line("C) 24"), line("D) 3"))
        )!!
        val withUi = QuestionParser.parseWithLines(
            listOf(line("Kahoot!"), line("Frage 2 von 5"), line("Was ist 12 * 3?"),
                line("A) 6"), line("B) 36"), line("C) 24"), line("D) 3"))
        )!!
        val changed = QuestionParser.parseWithLines(
            listOf(line("Was ist 12 * 3?"), line("A) 6"), line("B) 36"), line("C) 24"), line("D) 4"))
        )!!
        assertEquals(clean.identityKey, withUi.identityKey)
        assertFalse(clean.identityKey == changed.identityKey)
        assertEquals(clean.fingerprint, changed.fingerprint)
    }

    @Test
    fun trackerIgnoresTimerAndDetectsFastQuestionChange() {
        val tracker = ScreenFrameTracker()
        val first = frame("Was ist 12 * 3?", listOf("A) 6", "B) 36", "C) 24", "D) 3"), 1)
        assertEquals(FrameDecision.NEW_QUESTION, tracker.analyze(first).decision)
        assertEquals(1L, tracker.currentSequence)

        val timerOnly = first.copy(
            lines = first.lines + line("0:09"),
            frameVersion = 2
        )
        val unchanged = tracker.analyze(timerOnly)
        assertEquals(FrameDecision.UNCHANGED, unchanged.decision)
        assertEquals(1L, unchanged.sequence)

        val next = frame("Wie viele Chromosomen hat eine menschliche Koerperzelle?",
            listOf("A) 23", "B) 46", "C) 22", "D) 48"), 3)
        val result = tracker.analyze(next)
        assertEquals(FrameDecision.NEW_QUESTION, result.decision)
        assertEquals(2L, result.sequence)
        assertEquals(Subject.BIOLOGY, result.question!!.subject)
    }

    @Test
    fun trackerDetectsOptionChangeAndResetsOnForeignApp() {
        val tracker = ScreenFrameTracker()
        tracker.analyze(frame("Was ist 2+2?", listOf("A) 3", "B) 4", "C) 5", "D) 6"), 1))
        val changed = tracker.analyze(
            frame("Was ist 2+2?", listOf("A) 3", "B) 4", "C) 5", "D) 7"), 2)
        )
        assertEquals(FrameDecision.OPTIONS_CHANGED, changed.decision)
        assertEquals(2L, changed.sequence)

        val foreign = tracker.analyze(ScreenFrame(
            lines = listOf(line("Wetterbericht", CaptureSource.ACCESSIBILITY)),
            source = CaptureSource.ACCESSIBILITY,
            packageName = "com.example.weather",
            frameVersion = 3
        ))
        assertEquals(FrameDecision.NOT_KAHOOT, foreign.decision)
        assertEquals(0L, tracker.currentSequence)
    }

    @Test
    fun mergerKeepsAccessibilityAndAddsOnlyMissingOcrLines() {
        val access = listOf(
            RawTextLine("Kahoot!", Bounds(0, 0, 100, 20), CaptureSource.ACCESSIBILITY),
            RawTextLine("A) Berlin", Bounds(0, 100, 100, 140), CaptureSource.ACCESSIBILITY)
        )
        val ocr = listOf(
            OcrLine("a) Berlin", Bounds(200, 100, 300, 140)),
            OcrLine("B) Paris", Bounds(200, 150, 300, 190))
        )
        val merged = ScreenTextMerger.merge(access, ocr)
        assertEquals(3, merged.size)
        assertEquals("Kahoot!", merged[0].text)
        assertEquals(CaptureSource.ACCESSIBILITY, merged[1].source)
        assertEquals("B) Paris", merged[2].text)
        assertEquals(CaptureSource.OCR, merged[2].source)
        assertNotNull(merged[2].bounds)
    }

    @Test
    fun recognitionStaysWellBelowFrameBudget() {
        val tracker = ScreenFrameTracker()
        val frames = listOf(
            frame("Was ist 12 * 3?", listOf("A) 6", "B) 36", "C) 24", "D) 3"), 1),
            frame("Was ist die Hauptstadt von Frankreich?",
                listOf("A) Berlin", "B) Paris", "C) Rom", "D) Madrid"), 2)
        )
        repeat(5) { tracker.analyze(frames[it % frames.size]) }
        val started = System.nanoTime()
        val rounds = 400
        repeat(rounds) { tracker.analyze(frames[it % frames.size]) }
        val avg = (System.nanoTime() - started) / 1_000_000.0 / rounds
        println("Erkennung: ${"%.4f".format(avg)} ms pro Frame (n=$rounds)")
        assertTrue("Durchschnitt ${"%.4f".format(avg)} ms pro Frame", avg < 2.0)
    }
}
