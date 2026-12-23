package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.Subject
import java.util.Locale

/**
 * Sammelt Wissenseinträge beim Erzeugen der Offline-Datenbank.
 * Die Reihenfolge bestimmt die stabile, reproduzierbare ID (F0001, F0002, ...).
 */
object FactCollector {
    private val items = mutableListOf<KnowledgeFact>()
    private var counter = 0

    fun reset() {
        items.clear()
        counter = 0
    }

    fun add(
        subject: Subject,
        category: String,
        question: String,
        answer: String,
        explanation: String,
        keywords: List<String>
    ) {
        require(question.isNotBlank()) { "Frage darf nicht leer sein" }
        require(answer.isNotBlank()) { "Antwort darf nicht leer sein" }
        counter++
        items += KnowledgeFact(
            id = "F%04d".format(Locale.ROOT, counter),
            subject = subject,
            category = category.trim(),
            question = question.trim(),
            answer = answer.trim(),
            explanation = explanation.trim(),
            keywords = keywords
                .map { it.trim().lowercase(Locale.ROOT) }
                .filter { it.isNotEmpty() }
                .distinct()
        )
    }

    val all: List<KnowledgeFact> get() = items
}
