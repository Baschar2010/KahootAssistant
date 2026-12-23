package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.Subject

data class MathSolution(val value: Double, val explanation: String)

/** Erkennt Rechenaufgaben inklusive einfacher Textaufgaben. Reine JVM-Logik.*/
object MathSolver {

    fun trySolve(question: String, subject: Subject = Subject.UNKNOWN): MathSolution? {
        val text = question.replace('\n', ' ').trim()

        percentOf(text)?.let { return MathSolution(it, "Prozentrechnung") }
        wordProblem(text)?.let { return MathSolution(it, "Textaufgabe") }

        val keyword = Regex(
            "(?:was ist|wie viel ist|wieviel ist|wie viele ist|berechne|berechnen|ergebnis von|" +
                "löse|calculate|what is|solve|wert von|ergibt)\\s*[:=]?\\s*",
            RegexOption.IGNORE_CASE
        )
        val keywordMatch = keyword.find(text)
        val start = keywordMatch?.range?.last?.plus(1) ?: 0
        val candidate = text.substring(start).substringBefore('?').trim()
        val hasOperator = Regex("[+\\-*/^]").containsMatchIn(candidate)

        val mathPart = Regex("[\\d\\s\\+\\-\\*/\\^\\(\\)\\.%]+")
            .findAll(candidate)
            .map { it.value }
            .filter { Regex("\\d").containsMatchIn(it) }
            .maxByOrNull { it.length }
            ?.trim()

        // Eine einzelne Zahl (z. B. ein Jahr in einer Geschichte-Frage) ist keine Rechenaufgabe.
        if ((keywordMatch != null || hasOperator || subject == Subject.MATH) &&
            mathPart != null && mathPart.length >= 2
        ) {
            val value = ExpressionEvaluator.tryEvaluate(mathPart)
            if (value != null) return MathSolution(value, "Ausdruck: $mathPart")
        }

        if (subject == Subject.MATH) {
            val value = ExpressionEvaluator.tryEvaluate(candidate)
            if (value != null) return MathSolution(value, "Ausdruck: $candidate")
        }
        return null
    }

    private fun percentOf(text: String): Double? {
        val m = Regex("(\\d+(?:[.,]\\d+)?)\\s*%\\s*(?:von|of|aus)\\s*(\\d+(?:[.,]\\d+)?)", RegexOption.IGNORE_CASE)
            .find(text) ?: return null
        val p = m.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
        val base = m.groupValues[2].replace(',', '.').toDoubleOrNull() ?: return null
        return p / 100.0 * base
    }

    private fun resolveOperator(text: String): Char? = when {
        Regex("\\b(?:plus|und|dazu|mehr|addiert|added|summe)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text) -> '+'
        Regex("\\b(?:minus|weniger|abzüglich|verloren|subtrahiert|minus)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text) -> '-'
        Regex("\\b(?:mal|times|multipliziert|produkt)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text) -> '*'
        Regex("\\b(?:geteilt|divided|durch|quotient)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text) -> '/'
        else -> null
    }

    private fun wordProblem(text: String): Double? {
        val numbers = Regex("\\d+(?:[.,]\\d+)?").findAll(text)
            .mapNotNull { it.value.replace(',', '.').toDoubleOrNull() }.toList()
        if (numbers.size < 2) return null
        val op = resolveOperator(text) ?: return null
        val a = numbers[0]
        val b = numbers[1]
        return when (op) {
            '+' -> a + b
            '-' -> a - b
            '*' -> a * b
            '/' -> if (b == 0.0) null else a / b
            else -> null
        }
    }
}
