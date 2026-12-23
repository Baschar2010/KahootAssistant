package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.AnswerOption
import de.quizassistent.kahoot.core.TextNormalizer

data class MatchResult(
    val index: Int?,
    val score: Float,
    /** Abstand zum zweitbesten Antwortkandidaten; klein bedeutet Verwechslungsgefahr. */
    val margin: Float = 0f
)

/**
 * Vergleicht eine berechnete oder nachgeschlagene Antwort mit den erkannten Optionen.
 * Reine JVM-Logik, vollständig offline, mit Synonym- und Zahlenunterstützung.
 */
object AnswerMatcher {

    private const val MIN_SCORE = 0.18f

    fun similarity(a: String, b: String): Float {
        val x = TextNormalizer.ascii(a)
        val y = TextNormalizer.ascii(b)
        if (x.isEmpty() || y.isEmpty()) return 0f
        if (x == y) return 1f
        if (Synonyms.equivalent(x, y)) return 0.95f

        val xt = x.split(' ').filter { it.isNotEmpty() }.toSet()
        val yt = y.split(' ').filter { it.isNotEmpty() }.toSet()
        val shared = xt.intersect(yt).size
        val jaccard = shared.toFloat() / xt.union(yt).size.coerceAtLeast(1)
        val containment = shared.toFloat() / minOf(xt.size, yt.size).coerceAtLeast(1)
        val lev = 1f - levenshtein(x, y).toFloat() / maxOf(x.length, y.length).coerceAtLeast(1)
        var best = maxOf(jaccard, containment * 0.85f, lev)
        if (x.contains(y) || y.contains(x)) {
            best = maxOf(best, 0.88f)
        }
        // Tokenweise Synonymie: „Hauptstadt“ vs. „Residenzstadt“ o. Ä.
        var synTokens = 0
        for (ta in xt) for (tb in yt) if (Synonyms.equivalent(ta, tb)) synTokens++
        if (synTokens > 0) best = maxOf(best, 0.55f + 0.35f * (synTokens.toFloat() / maxOf(xt.size, yt.size)))
        return best.coerceIn(0f, 1f)
    }

    fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = minOf(curr[j - 1] + 1, prev[j] + 1, prev[j - 1] + cost)
            }
            val tmp = prev; prev = curr; curr = tmp
        }
        return prev[b.length]
    }

    fun match(answer: String, options: List<AnswerOption>): MatchResult {
        if (options.isEmpty()) return MatchResult(null, 0f)
        val answerNumber = TextNormalizer.firstNumber(answer)
        val scores = ArrayList<Pair<Int, Float>>(options.size)

        for (option in options) {
            val score: Float = if (answerNumber != null) {
                val optionNumbers = TextNormalizer.allNumbers(option.text)
                if (optionNumbers.isNotEmpty()) {
                    val closest = optionNumbers.minBy { kotlin.math.abs(it - answerNumber) }
                    val tolerance = maxOf(1e-6, kotlin.math.abs(answerNumber) * 0.001)
                    if (kotlin.math.abs(closest - answerNumber) <= tolerance) {
                        1f
                    } else {
                        val diff = kotlin.math.abs(closest - answerNumber)
                        (1.0 / (1.0 + diff)).toFloat().coerceIn(0f, 0.6f)
                    }
                } else {
                    similarity(answer, option.text) * 0.5f
                }
            } else {
                similarity(answer, option.text)
            }
            scores += option.index to score
        }

        scores.sortByDescending { it.second }
        val best = scores.first()
        if (best.second < MIN_SCORE) return MatchResult(null, best.second)
        val second = scores.getOrNull(1)?.second ?: 0f
        return MatchResult(best.first, best.second.coerceIn(0f, 1f), (best.second - second).coerceIn(0f, 1f))
    }
}
