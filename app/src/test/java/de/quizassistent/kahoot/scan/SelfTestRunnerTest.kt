package de.quizassistent.kahoot.scan

import org.junit.Assert.assertTrue
import org.junit.Test

/** Prüft den expliziten Selbsttest: reinJVM, synthetische Frames, ohne Antipp-Aktion. */
class SelfTestRunnerTest {

    @Test
    fun selfTestPassesWithSyntheticFrames() {
        val report = SelfTestRunner.run()
        println(report.summary + " in " + report.totalMs + " ms")
        for (step in report.steps) {
            println("${step.name}: ${step.detail} (${step.elapsedMs} ms)")
        }
        assertTrue("Nur ${report.steps.size} Schritte", report.steps.size >= 11)
        for (step in report.steps) {
            assertTrue("${step.name}: ${step.detail}", step.passed)
        }
        assertTrue(report.summary, report.passed)
    }

    @Test
    fun selfTestReportsMeasuredDurations() {
        val report = SelfTestRunner.run()
        assertTrue(report.totalMs >= 0L)
        val speedStep = report.steps.firstOrNull { it.name.contains("schnell") }
        assertTrue("Geschwindigkeitsschritt fehlt", speedStep != null)
        assertTrue("Dauer nicht gemessen: ${speedStep!!.detail}", speedStep.elapsedMs >= 0L)
    }
}
