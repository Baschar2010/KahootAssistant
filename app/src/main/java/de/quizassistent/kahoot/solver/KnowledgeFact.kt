package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.Subject

/**
 * Ein einzelner, vollständig offline gespeicherter Wissenseintrag.
 *
 * Jeder Fakt besitzt eine eindeutige ID, eine klare Frage, eine fachlich korrekte Antwort,
 * eine verständliche Erklärung, eine Kategorie sowie Suchbegriffe (inkl. Synonyme).
 */
data class KnowledgeFact(
    val id: String,
    val subject: Subject,
    val category: String,
    val question: String,
    val answer: String,
    val explanation: String,
    val keywords: List<String>
)
