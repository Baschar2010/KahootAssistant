package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.AnswerOption
import de.quizassistent.kahoot.core.CaptureSource
import de.quizassistent.kahoot.core.QuestionParser
import de.quizassistent.kahoot.core.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SolverEngineTest {

    private val solver = SolverEngine()

    private fun question(text: String, answers: List<String>, subject: Subject = Subject.UNKNOWN) =
        de.quizassistent.kahoot.core.RecognizedQuestion(
            text = text,
            options = answers.mapIndexed { i, a -> AnswerOption(i, a) },
            subject = subject,
            source = CaptureSource.OCR
        )

    @Test
    fun solvesArithmeticQuestion() {
        val result = solver.solve(question("Was ist 7 * 8?", listOf("56", "54", "64", "48")))
        assertEquals(0, result.optionIndex)
        assertEquals("56", result.answer)
        assertEquals("MathEval", result.engine)
        assertTrue(result.confidence > 0.9f)
    }

    @Test
    fun solvesWordProblem() {
        val result = solver.solve(question("Anna hat 5 Äpfel und bekommt 3 dazu. Wie viele sind es?", listOf("8", "2", "15", "53")))
        assertEquals("8", result.answer)
        assertEquals(0, result.optionIndex)
    }

    @Test
    fun solvesGeographyQuestionFromOfflineKnowledge() {
        val result = solver.solve(question("Was ist die Hauptstadt von Frankreich?", listOf("Berlin", "Paris", "Rom", "Madrid")))
        assertEquals(1, result.optionIndex)
        assertEquals("Paris", result.answer)
        assertEquals("KnowledgeBase", result.engine)
    }

    @Test
    fun doesNotMistakeAHistoryYearForArithmetic() {
        val result = solver.solve(question("In welchem Jahr begann der Erste Weltkrieg?", listOf("1914", "1939", "1989", "1789")))
        assertEquals("1914", result.answer)
        assertEquals("KnowledgeBase", result.engine)
    }

    @Test
    fun returnsNoAnswerForUnknownQuestion() {
        val result = solver.solve(question("Wie ist das Wetter morgen?", listOf("Sonne", "Regen", "Schnee", "Wind")))
        assertNull(result.optionIndex)
        assertEquals(0f, result.confidence)
        assertEquals("None", result.engine)
    }

    @Test
    fun mathSolverRejectsPlainNumbers() {
        assertNull(MathSolver.trySolve("In welchem Jahr begann der Zweite Weltkrieg?", Subject.HISTORY))
    }

    @Test
    fun parserAndSolverWorkTogether() {
        val parsed = QuestionParser.parse(listOf("Was ist 6 + 7?", "A) 12", "B) 13", "C) 14", "D) 15"))!!
        val result = solver.solve(parsed)
        assertEquals(1, result.optionIndex)
        assertEquals("13", result.answer)
    }
}
