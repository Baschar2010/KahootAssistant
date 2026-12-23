package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.SolveResult

/** Verhindert, dass dieselbe Frage während einer Runde mehrfach berechnet wird. */
class AnswerCache(private val ttlMs: Long = 45_000L, private val maxEntries: Int = 64) {

    private data class Entry(val result: SolveResult, val createdAt: Long)

    private val entries = LinkedHashMap<String, Entry>()

    @Synchronized
    fun get(fingerprint: String, now: Long = System.currentTimeMillis()): SolveResult? {
        val entry = entries[fingerprint] ?: return null
        if (now - entry.createdAt > ttlMs) {
            entries.remove(fingerprint)
            return null
        }
        return entry.result
    }

    @Synchronized
    fun put(fingerprint: String, result: SolveResult, now: Long = System.currentTimeMillis()) {
        entries[fingerprint] = Entry(result, now)
        while (entries.size > maxEntries) {
            entries.remove(entries.keys.first())
        }
    }

    @Synchronized
    fun clear() = entries.clear()

    @Synchronized
    fun size(): Int = entries.size
}
