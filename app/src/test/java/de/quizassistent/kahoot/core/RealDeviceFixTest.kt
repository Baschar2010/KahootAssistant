package de.quizassistent.kahoot.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Regressionstests für die Erkennung auf echten Kahoot-Bildschirmen. */
class RealDeviceFixTest {

    /** Typischer Kahoot-Fragenbildschirm: Timer + Frage + 4 gleich große Kacheln, keine A/B/C/D. */
    private fun kahootTiles(): List<RawTextLine> = listOf(
        RawTextLine("0:18", Bounds(900, 60, 1010, 110), CaptureSource.ACCESSIBILITY),
        RawTextLine("Frage 3 von 10", Bounds(80, 60, 300, 110), CaptureSource.ACCESSIBILITY),
        RawTextLine("Was ist die Hauptstadt von Frankreich?", Bounds(100, 180, 980, 300), CaptureSource.ACCESSIBILITY),
        RawTextLine("Berlin", Bounds(80, 420, 500, 600), CaptureSource.ACCESSIBILITY),
        RawTextLine("Paris", Bounds(520, 420, 940, 600), CaptureSource.ACCESSIBILITY),
        RawTextLine("Rom", Bounds(80, 630, 500, 810), CaptureSource.ACCESSIBILITY),
        RawTextLine("Madrid", Bounds(520, 630, 940, 810), CaptureSource.ACCESSIBILITY)
    )

    @Test
    fun parsesUnmarkedKahootTilesByBounds() {
        val q = QuestionParser.parseWithLines(kahootTiles(), CaptureSource.ACCESSIBILITY)!!
        assertEquals("Was ist die Hauptstadt von Frankreich?", q.text)
        assertEquals(4, q.options.size)
        assertEquals(setOf("Berlin", "Paris", "Rom", "Madrid"), q.options.map { it.text }.toSet())
        assertTrue(q.options.all { it.bounds != null })
    }

    @Test
    fun recognizesKahootWithoutPackageOrLogo() {
        val tracker = ScreenFrameTracker()
        val analysis = tracker.analyze(
            ScreenFrame(
                lines = kahootTiles(),
                source = CaptureSource.ACCESSIBILITY,
                packageName = "com.android.chrome"
            )
        )
        assertTrue(analysis.detection.detected)
        assertEquals(FrameDecision.NEW_QUESTION, analysis.decision)
        assertEquals(4, analysis.question!!.options.size)
    }

    @Test
    fun keepsQuestionWithNumberPrefix() {
        val q = QuestionParser.parse(
            listOf("Frage 1: Was ist 7 * 8?", "A) 54", "B) 56", "C) 64", "D) 48")
        )!!
        assertEquals("Frage 1: Was ist 7 * 8?", q.text)
        assertEquals(4, q.options.size)
    }

    @Test
    fun detectorStillRejectsPlainForeignScreen() {
        val detection = KahootScreenDetector.detect(
            listOf("Wetterbericht", "Morgen regnet es"), "com.example.weather"
        )
        assertFalse(detection.detected)
    }

    @Test
    fun accessibilityConfigAllowsWindowContentAndRuntimeGestures() {
        val config = File("src/main/res/xml/accessibility_service_config.xml").readText()
        val service = File("src/main/java/de/quizassistent/kahoot/automation/QuizAccessibilityService.kt").readText()
        assertTrue("Gesten-Versand fehlt", service.contains("dispatchGesture"))
        assertTrue("Klick auf Vorfahren fehlt", service.contains("ACTION_CLICK"))
        assertTrue("Fensterinhalt fehlt", config.contains("canRetrieveWindowContent=\"true\""))
        assertTrue("Screenshot fehlt", config.contains("canTakeScreenshot=\"true\""))
        assertFalse("Paketfilter würde Browser-Kahoot blockieren", config.contains("packageNames"))
    }
}
