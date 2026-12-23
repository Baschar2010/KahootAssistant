package de.quizassistent.kahoot.solver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.test.assertFailsWith

class ExpressionEvaluatorTest {

    @Test
    fun basicArithmeticAndPrecedence() {
        assertEquals(14.0, ExpressionEvaluator.evaluate("2 + 3 * 4"), 1e-9)
        assertEquals(20.0, ExpressionEvaluator.evaluate("(2 + 3) * 4"), 1e-9)
        assertEquals(-3.0, ExpressionEvaluator.evaluate("-5 + 2"), 1e-9)
    }

    @Test
    fun powerIsRightAssociative() {
        assertEquals(512.0, ExpressionEvaluator.evaluate("2^3^2"), 1e-9)
    }

    @Test
    fun functionsConstantsAndImplicitMultiplication() {
        assertEquals(7.0, ExpressionEvaluator.evaluate("sqrt(16) + 3"), 1e-9)
        assertEquals(14.0, ExpressionEvaluator.evaluate("2(3 + 4)"), 1e-9)
        assertEquals(6.283185307179586, ExpressionEvaluator.evaluate("2 * pi"), 1e-6)
    }

    @Test
    fun decimalCommaAndPercent() {
        assertEquals(4.5, ExpressionEvaluator.evaluate("3,5 + 1"), 1e-9)
        assertEquals(20.0, ExpressionEvaluator.evaluate("50% * 40"), 1e-9)
    }

    @Test
    fun invalidExpressionsDoNotThrowInTryEvaluate() {
        assertNull(ExpressionEvaluator.tryEvaluate("2 +"))
        assertNull(ExpressionEvaluator.tryEvaluate("abc"))
    }

    @Test
    fun divisionByZeroThrows() {
        assertFailsWith<ArithmeticException> { ExpressionEvaluator.evaluate("10 / 0") }
    }

    @Test
    fun formattingAvoidsFloatingPointNoise() {
        assertEquals("0.3", ExpressionEvaluator.format(0.1 + 0.2))
        assertEquals("8", ExpressionEvaluator.format(8.0))
    }
}
