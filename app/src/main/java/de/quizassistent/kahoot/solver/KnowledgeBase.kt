package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.Subject
import de.quizassistent.kahoot.core.TextNormalizer
import kotlin.math.ln

/** Treffer aus der Offline-Wissensbasis, inklusive Erklärung und Ambiguitätskennung. */
data class KnowledgeHit(
    val answer: String,
    val subject: Subject,
    val score: Float,
    val explanation: String = "",
    val category: String = "",
    val ambiguous: Boolean = false,
    val factId: String = ""
)

/**
 * Vollständig offline gebündelte Faktenbasis mit invertiertem Index.
 *
 * Die Suche gewichtet seltene Begriffe stärker (IDF), berücksichtigt Synonyme
 * mit halbem Gewicht und erkennt ambigue Treffer anhand des Abstands zum
 * zweitbesten Kandidaten. Es werden keine Netzwerk- oder Cloud-Dienste verwendet.
 */
object KnowledgeBase {

    private val STOP_WORDS = setOf(
        "der", "die", "das", "den", "dem", "des", "ein", "eine", "einen", "einem", "einer", "eines",
        "und", "oder", "aber", "ist", "sind", "war", "waren", "wird", "werden", "wurde", "wurden",
        "hat", "haben", "hatte", "hatten", "sein", "seine", "seinen", "ihr", "ihre", "ihren",
        "ich", "du", "er", "sie", "es", "wir", "man", "was", "wer", "wen", "wem", "wessen",
        "wie", "wo", "wann", "warum", "welche", "welcher", "welches", "wenn", "dass",
        "mit", "von", "vom", "zu", "zum", "zur", "im", "in", "am", "an", "auf", "bei", "nach",
        "für", "durch", "über", "unter", "vor", "hinter", "neben", "zwischen", "aus", "seit",
        "bis", "ohne", "um", "auch", "noch", "nur", "schon", "sehr", "mehr", "als", "soll",
        "sollte", "muss", "musste", "darf", "durfte", "kann", "konnte", "bitte", "gibt",
        // Fragefloskeln und allgemeine Verben: sie allein belegen kein Fachwissen.
        "frage", "fragen", "antwort", "antworten", "heisst", "nennt", "genannt",
        "bedeutet", "bezeichnet", "liegt", "liegen", "steht", "stehen", "viele", "viel"
    )

    val allFacts: List<KnowledgeFact> get() = KnowledgeData.all

    private val facts: List<KnowledgeFact> get() = KnowledgeData.all

    private data class SearchIndex(
        val postings: Map<String, Set<Int>>,
        val idf: Map<String, Float>
    )

    private val index: SearchIndex by lazy { buildIndex() }

    /** Anzahl der Fakten je Fach, für Dokumentation und Tests. */
    fun countBySubject(): Map<Subject, Int> =
        facts.groupingBy { it.subject }.eachCount()

    fun findById(id: String): KnowledgeFact? = facts.firstOrNull { it.id == id }

    /** Kompatible Kurzform der bisherigen API. */
    fun find(question: String): KnowledgeHit? = findDetailed(question)

    private data class Ranked(val hit: KnowledgeHit, val score: Float)

    /** Erzeugt eine gewichtete Rangliste; die eigentliche Suche nutzt nur den Fragetext. */
    private fun rank(question: String, subject: Subject? = null): List<Ranked> {
        val queryTokens = tokenize(question)
        if (queryTokens.isEmpty()) return emptyList()

        val expanded = LinkedHashMap<String, Float>()
        // Ein Synonym darf nicht als zusätzliches, unabhängiges Wort gezählt werden.
        val sourceOf = HashMap<String, Int>()
        for ((index, token) in queryTokens.withIndex()) {
            expanded[token] = 1.0f
            sourceOf[token] = index
            for (synonym in Synonyms.variants(token)) {
                if (synonym != token && synonym !in STOP_WORDS && synonym.length >= 2) {
                    if (!expanded.containsKey(synonym)) {
                        expanded[synonym] = 0.5f
                        sourceOf[synonym] = index
                    }
                }
            }
        }
        if (expanded.isEmpty()) return emptyList()

        val scoreSum = HashMap<Int, Float>()
        val sharedSources = HashMap<Int, MutableSet<Int>>()
        var idealWeight = 0f
        for ((token, factor) in expanded) {
            val posting = index.postings[token] ?: continue
            val weight = (index.idf[token] ?: 0f) * factor
            idealWeight += weight
            val source = sourceOf[token]
            for (factIndex in posting) {
                scoreSum[factIndex] = (scoreSum[factIndex] ?: 0f) + weight
                if (source != null) sharedSources.getOrPut(factIndex) { HashSet() }.add(source)
            }
        }
        if (scoreSum.isEmpty() || idealWeight <= 0f) return emptyList()

        val ranked = ArrayList<Ranked>()
        for ((factIndex, raw) in scoreSum) {
            val fact = facts[factIndex]
            val shared = sharedSources[factIndex]?.size ?: 0
            // Ein Treffer muss den Großteil der bedeutungstragenden Wörter abdecken.
            // Sonst erzeugen einzelne häufige Wörter wie „Frage“ oder „Satz“ Fehlsicherheit.
            val coverage = shared.toFloat() / queryTokens.size.coerceAtLeast(1)
            if (queryTokens.size >= 2 && (shared < 2 || coverage < 0.75f)) continue
            val score = (raw / idealWeight).coerceIn(0f, 1f) * coverage *
                if (subject != null && fact.subject == subject) 1.25f else 1f
            if (score < 0.22f) continue
            ranked += Ranked(
                KnowledgeHit(
                    answer = fact.answer,
                    subject = fact.subject,
                    score = score.coerceIn(0f, 1f),
                    explanation = fact.explanation,
                    category = fact.category,
                    factId = fact.id
                ),
                score
            )
        }
        return ranked.sortedByDescending { it.score }
    }

    /**
     * Semantisch erweiterte Suche.
     *
     * @param question der erkannte Fragetext (ohne Antwortoptionen)
     * @param subject optionales Fach, das die Treffer leicht bevorzugt
     */
    fun findDetailed(question: String, subject: Subject? = null): KnowledgeHit? {
        val ranked = rank(question, subject)
        if (ranked.isEmpty()) return null
        val best = ranked.first()
        val secondScore = ranked.getOrNull(1)?.score ?: 0f
        val ambiguous = (best.score - secondScore < 0.07f) && secondScore > 0.30f
        return best.hit.copy(ambiguous = ambiguous)
    }

    /**
     * Top-Kandidaten für die optionenbasierte Auflösung mehrdeutiger Fragen.
     * Die Antwortoptionen werden bewusst NICHT in die Suche einbezogen.
     */
    fun findCandidates(question: String, subject: Subject? = null, limit: Int = 3): List<KnowledgeHit> =
        rank(question, subject).take(limit.coerceAtLeast(1)).map { it.hit }

    private fun tokenize(value: String): Set<String> =
        TextNormalizer.ascii(value)
            .split(' ')
            .asSequence()
            .filter { it.isNotEmpty() && it !in STOP_WORDS }
            .filter { it.length >= 2 || it[0].isDigit() }
            .toSet()

    private fun buildIndex(): SearchIndex {
        val postings = HashMap<String, MutableSet<Int>>()
        for (i in facts.indices) {
            val fact = facts[i]
            val tokens = fact.keywords.toSet() + tokenize(fact.question) + tokenize(fact.category)
            for (token in tokens) {
                postings.getOrPut(token) { HashSet() }.add(i)
            }
        }
        val size = facts.size.coerceAtLeast(1)
        val idf = postings.mapValues { (_, set) -> ln(1.0 + size.toDouble() / set.size).toFloat() }
        return SearchIndex(postings, idf)
    }
}
