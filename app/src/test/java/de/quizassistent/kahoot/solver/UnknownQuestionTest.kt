package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.CaptureSource
import de.quizassistent.kahoot.core.QuestionParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Prüft bewusst auch Fragen, die nicht wörtlich in der Datenbank stehen.
 * Es darf niemals eine Antwort erfunden werden.
 */
class UnknownQuestionTest {

    @Test
    fun paraphrasedQuestionStillFindsKnownFact() {
        val question = QuestionParser.parse(
            listOf(
                "Wie heißt die Hauptstadt von Frankreich?",
                "A) Berlin", "B) Paris", "C) Rom", "D) Madrid"
            ),
            CaptureSource.ACCESSIBILITY
        )!!
        val result = SolverEngine().solve(question, 0.55f)
        assertEquals("Paris", result.answer)
        assertEquals(1, result.optionIndex)
    }

    @Test
    fun unknownQuestionNeverInventsAnAnswer() {
        val question = QuestionParser.parse(
            listOf(
                "Was ist die Lieblingsfarbe des Mondes?",
                "A) Blau", "B) Grün", "C) Rot", "D) Gelb"
            ),
            CaptureSource.ACCESSIBILITY
        )!!
        val result = SolverEngine().solve(question, 0.55f)
        assertEquals("Keine belastbare Lösung", result.answer)
        assertNull(result.optionIndex)
        assertEquals(0f, result.confidence)
    }

    @Test
    fun unknownQuestionWithoutOptionsStaysSilent() {
        val question = QuestionParser.parse(
            listOf("Welcher Satz steht im Kühlschrank?"), CaptureSource.OCR
        )!!
        val result = SolverEngine().solve(question, 0.55f)
        assertNull(result.optionIndex)
        assertEquals("Keine belastbare Lösung", result.answer)
    }
}
