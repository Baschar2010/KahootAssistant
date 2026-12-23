package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.SolveResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AnswerCacheTest {

    private val result = SolveResult(0, "42", 0.9f, "test", "MathEval")

    @Test
    fun storesAndReturnsResult() {
        val cache = AnswerCache(ttlMs = 1000, maxEntries = 4)
        cache.put("q1", result, now = 1000L)
        assertNotNull(cache.get("q1", now = 1500L))
        assertEquals(1, cache.size())
    }

    @Test
    fun expiresAfterTtl() {
        val cache = AnswerCache(ttlMs = 1000, maxEntries = 4)
        cache.put("q1", result, now = 1000L)
        assertNull(cache.get("q1", now = 2500L))
    }

    @Test
    fun evictsOldestEntry() {
        val cache = AnswerCache(ttlMs = 5000, maxEntries = 2)
        cache.put("a", result, now = 1000L)
        cache.put("b", result, now = 1100L)
        cache.put("c", result, now = 1200L)
        assertNull(cache.get("a", now = 1300L))
        assertEquals(2, cache.size())
    }
}
