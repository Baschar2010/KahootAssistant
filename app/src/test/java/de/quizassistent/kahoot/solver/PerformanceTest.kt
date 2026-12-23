package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.AnswerOption
import de.quizassistent.kahoot.core.CaptureSource
import de.quizassistent.kahoot.core.RecognizedQuestion
import de.quizassistent.kahoot.core.Subject
import org.junit.Assert.assertTrue
import org.junit.Test

/** Misst die reine Lesezeit der JVM-Solverkette (ohne OCR und ohne Gerät). */
class PerformanceTest {

    @Test
    fun solvingHundredMathQuestionsIsFast() {
        val solver = SolverEngine()
        val question = RecognizedQuestion(
            text = "Was ist 12 * 3?",
            options = listOf("24", "36", "15", "4").mapIndexed { i, t -> AnswerOption(i, t) },
            subject = Subject.MATH,
            source = CaptureSource.OCR
        )

        val runs = 100
        val started = System.nanoTime()
        repeat(runs) { solver.solve(question) }
        val avgMs = (System.nanoTime() - started) / 1_000_000.0 / runs

        println("Solver-Durchschnitt: ${"%.3f".format(avgMs)} ms pro Frage (n=$runs)")
        assertTrue("Solver zu langsam: $avgMs ms", avgMs < 50.0)
    }
}
