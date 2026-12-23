package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.AnswerOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerMatcherTest {

    private val numeric = listOf(
        AnswerOption(0, "24"), AnswerOption(1, "36"), AnswerOption(2, "15"), AnswerOption(3, "4")
    )

    @Test
    fun matchesExactNumber() {
        val result = AnswerMatcher.match("36", numeric)
        assertEquals(1, result.index)
        assertEquals(1f, result.score, 1e-6f)
    }

    @Test
    fun matchesDecimalCommaInOption() {
        val options = listOf(AnswerOption(0, "3,5"), AnswerOption(1, "35"))
        assertEquals(0, AnswerMatcher.match("3.5", options).index)
    }

    @Test
    fun matchesTextWithTypo() {
        val options = listOf(AnswerOption(0, "Paris"), AnswerOption(1, "London"))
        val result = AnswerMatcher.match("Parris", options)
        assertEquals(0, result.index)
        assertTrue(result.score > 0.6f)
    }

    @Test
    fun emptyOptionsReturnNoIndex() {
        assertEquals(null, AnswerMatcher.match("42", emptyList()).index)
    }
}
