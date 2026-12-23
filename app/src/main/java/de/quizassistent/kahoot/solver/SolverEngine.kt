package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.RecognizedQuestion
import de.quizassistent.kahoot.core.SolveResult

/** Optionale Erweiterung: ein echtes lokales LLM (z. B. LiteRT-LM) kann hier eingehängt werden. */
interface LocalSolver {
    data class Output(val answer: String, val confidence: Float, val engine: String, val explanation: String)
    fun solve(question: RecognizedQuestion): Output?
}

/**
 * Hybrid-Solver: Mathematik -> Offline-Wissensbasis -> optionales lokales LLM.
 *
 * Die Sicherheit wird bewusst gedämpft, wenn die Wissenssuche ambigu ist oder
 * zwei Antwortoptionen fast gleich gut passen. Bei fehlendem belastbarem Treffer
 * wird gar keine Antwort ausgegeben.
 */
class SolverEngine(private val localSolver: LocalSolver? = null) {

    fun solve(question: RecognizedQuestion, minConfidence: Float = 0.55f): SolveResult {
        val started = System.currentTimeMillis()
        fun finish(result: SolveResult) = result.copy(durationMs = System.currentTimeMillis() - started)

        MathSolver.trySolve(question.text, question.subject)?.let { solution ->
            val answer = ExpressionEvaluator.format(solution.value)
            val match = AnswerMatcher.match(answer, question.options)
            var confidence = if (question.options.isEmpty()) 0.90f else 0.35f + 0.60f * match.score
            if (match.margin in 0f..0.08f && question.options.size > 1) confidence *= 0.75f
            if (confidence >= minConfidence) {
                return finish(
                    SolveResult(match.index, answer, confidence.coerceIn(0f, 1f),
                        solution.explanation, "MathEval")
                )
            }
        }

        val candidates = KnowledgeBase.findCandidates(question.text, question.subject, 3)
        val best = candidates.firstOrNull()
        if (best != null && best.score >= 0.30f) {
            var hit = best
            var resolvedByOptions = false

            if (best.ambiguous && question.options.size > 1) {
                // Nur unter den bereits gefundenen Fakten wählen – niemals eine Option erfinden.
                val scored = candidates.mapNotNull { candidate ->
                    val m = AnswerMatcher.match(candidate.answer, question.options)
                    if (m.index == null) null else Triple(candidate, m.score, m.margin)
                }
                val winner = scored.maxByOrNull { it.second }
                val runnerUpScore = scored.filter { it !== winner }.maxByOrNull { it.second }?.second ?: 0f
                if (winner != null && winner.second >= 0.55f && winner.second - runnerUpScore >= 0.15f) {
                    hit = winner.first
                    resolvedByOptions = true
                } else {
                    return finish(
                        SolveResult(null, "Keine belastbare Lösung", 0f,
                            "Mehrere passende Fakten; die Antwortoptionen unterscheiden nicht eindeutig.", "None")
                    )
                }
            }

            val match = AnswerMatcher.match(hit.answer, question.options)
            var confidence = if (question.options.isEmpty()) {
                0.55f + 0.30f * hit.score
            } else {
                0.12f + 0.48f * hit.score + 0.40f * match.score
            }
            if (hit.score < 0.45f) confidence *= 0.7f
            if (match.margin in 0f..0.10f && question.options.size > 1) confidence *= 0.65f
            if (resolvedByOptions) confidence *= 0.9f
            confidence = confidence.coerceIn(0f, 0.92f)
            if (confidence >= minConfidence) {
                val suffix = if (resolvedByOptions) " (durch Antwortoptionen präzisiert)" else ""
                return finish(
                    SolveResult(match.index, hit.answer, confidence,
                        hit.explanation.ifBlank { "Offline-Wissensbasis (${hit.category})" } + suffix, "KnowledgeBase")
                )
            }
        }

        localSolver?.solve(question)?.let { output ->
            val match = AnswerMatcher.match(output.answer, question.options)
            val confidence = output.confidence * if (question.options.isEmpty()) 1f else 0.40f + 0.60f * match.score
            if (confidence >= minConfidence) {
                return finish(
                    SolveResult(match.index, output.answer, confidence.coerceIn(0f, 1f),
                        output.explanation, output.engine)
                )
            }
        }

        return finish(
            SolveResult(null, "Keine belastbare Lösung", 0f,
                "Weder Rechenausdruck noch eindeutiger Wissenseintrag gefunden.", "None")
        )
    }
}
