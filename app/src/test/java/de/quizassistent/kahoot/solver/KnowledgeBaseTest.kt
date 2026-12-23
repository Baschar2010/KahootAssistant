package de.quizassistent.kahoot.solver

import de.quizassistent.kahoot.core.AnswerOption
import de.quizassistent.kahoot.core.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Qualitätssicherung der vollständig offline gespeicherten Faktenbasis.
 * Diese Tests laufen auf der JVM ohne Android-Gerät und ohne Netzwerk.
 */
class KnowledgeBaseTest {

    private val facts get() = KnowledgeBase.allFacts

    @Test
    fun totalContainsAtLeastOneThousandFacts() {
        println("Fakten gesamt: ${facts.size}")
        assertTrue("Nur ${facts.size} Fakten", facts.size >= 1000)
    }

    @Test
    fun subjectDistributionMeetsRequirements() {
        val counts = KnowledgeBase.countBySubject()
        println("Fakten je Fach: ${counts.toSortedMap().map { "${it.key}=${it.value}" }.joinToString(", ")}")
        assertTrue("Deutsch: ${counts[Subject.GERMAN]}", (counts[Subject.GERMAN] ?: 0) >= 350)
        assertTrue("Chemie: ${counts[Subject.CHEMISTRY]}", (counts[Subject.CHEMISTRY] ?: 0) >= 350)
        assertTrue("Biologie: ${counts[Subject.BIOLOGY]}", (counts[Subject.BIOLOGY] ?: 0) >= 300)
    }

    @Test
    fun everyRequiredSchoolSubjectHasFacts() {
        val counts = KnowledgeBase.countBySubject()
        val required = listOf(
            Subject.GERMAN, Subject.MATH, Subject.ENGLISH, Subject.FRENCH,
            Subject.BIOLOGY, Subject.CHEMISTRY, Subject.PHYSICS, Subject.HISTORY,
            Subject.GEOGRAPHY, Subject.CIVICS, Subject.ECONOMICS, Subject.TECHNOLOGY,
            Subject.COMPUTER_SCIENCE, Subject.RELIGION_ETHICS, Subject.MUSIC,
            Subject.ART, Subject.SPORTS
        )
        for (subject in required) {
            assertTrue("$subject hat nur ${counts[subject] ?: 0} Fakten", (counts[subject] ?: 0) >= 40)
        }
    }

    @Test
    fun idsAreUnique() {
        assertEquals(facts.size, facts.map { it.id }.toSet().size)
    }

    @Test
    fun noDuplicateQuestionAnswerPairs() {
        val pairs = facts.map { Triple(it.subject, it.question, it.answer) }
        val duplicates = pairs.groupingBy { it }.eachCount().filter { it.value > 1 }
        assertEquals("Doppelte Einträge: ${duplicates.keys.take(20)}", pairs.size, pairs.toSet().size)
    }

    @Test
    fun noDuplicateQuestionsWithinSameCategory() {
        val keys = facts.map { Triple(it.subject, it.category, it.question) }
        val duplicates = keys.groupingBy { it }.eachCount().filter { it.value > 1 }
        assertEquals("Doppelte Fragen: ${duplicates.keys.take(20)}", keys.size, keys.toSet().size)
    }

    @Test
    fun everyFactHasCompleteHighQualityFields() {
        for (f in facts) {
            assertTrue("${f.id}: leere Frage", f.question.isNotBlank())
            assertTrue("${f.id}: Frage ohne ?", f.question.contains("?"))
            assertTrue("${f.id}: leere Antwort", f.answer.isNotBlank())
            assertTrue("${f.id}: leere Erklärung", f.explanation.length >= 15)
            assertTrue("${f.id}: keine Kategorie", f.category.isNotBlank())
            assertTrue("${f.id}: zu wenige Suchbegriffe", f.keywords.size >= 2)
            assertFalse("${f.id}: Platzhalter", f.question.contains("placeholder", true))
            assertFalse("${f.id}: Platzhalter", f.answer.contains(" unbekannt", true))
        }
    }

    @Test
    fun curatedAnswersAreFactuallyCorrect() {
        val checks = mapOf(
            "Was ist die Hauptstadt von Frankreich?" to "Paris",
            "Was ist das Elementsymbol für Gold?" to "Au",
            "Wie viele Protonen hat ein Eisen-Atom?" to "26",
            "Was bedeutet die Formel H2O?" to "Zwei Wasserstoffatome und ein Sauerstoffatom",
            "Wie viele Chromosomen hat eine menschliche Koerperzelle?" to "46",
            "Was ist das Präteritum von „gehen“?" to "ging",
            "Wie lautet der Plural von „Kind“?" to "Kinder",
            "Was ist die SI-Einheit der Kraft?" to "Newton",
            "In welchem Jahr fiel die Berliner Mauer?" to "1989"
        )
        for ((question, expected) in checks) {
            val fact = facts.firstOrNull { it.question == question }
            assertNotNull("Fakt fehlt: $question", fact)
            assertEquals("Falsche Antwort bei: $question", expected, fact!!.answer)
        }
    }

    @Test
    fun answerMatcherWorksForAllFacts() {
        val pool = facts.map { it.answer }.distinct()
        var correct = 0
        for ((i, fact) in facts.withIndex()) {
            val distractors = pool.filterIndexed { j, _ -> j != i % pool.size }.take(3).toMutableList()
            distractors.remove(fact.answer)
            while (distractors.size < 3) distractors.add("Option${distractors.size}")
            val options = (listOf(fact.answer) + distractors.take(3))
                .shuffled(java.util.Random((42 + i).toLong()))
                .mapIndexed { idx, text -> AnswerOption(idx, text) }
            val result = AnswerMatcher.match(fact.answer, options)
            val chosen = result.index?.let { options[it].text }
            if (chosen == fact.answer) correct++
        }
        val rate = correct.toFloat() / facts.size
        assertTrue("Trefferquote nur ${"%.1f".format(rate * 100)} %", rate >= 0.90f)
    }

    @Test
    fun synonymRecognitionWorks() {
        assertTrue(Synonyms.equivalent("Auto", "Kraftwagen"))
        assertTrue(Synonyms.equivalent("Substantiv", "Nomen"))
        assertTrue(Synonyms.equivalent("DNA", "Erbsubstanz"))
        assertFalse(Synonyms.equivalent("Auto", "Kühlschrank"))
        assertTrue(AnswerMatcher.similarity("Auto", "Kraftwagen") > 0.9f)
    }

    @Test
    fun answerComparisonHandlesNumbersAndTypos() {
        val options = listOf(AnswerOption(0, "36"), AnswerOption(1, "24"), AnswerOption(2, "15"))
        assertEquals(0, AnswerMatcher.match("36", options).index)
        val text = listOf(AnswerOption(0, "Paris"), AnswerOption(1, "London"))
        assertEquals(0, AnswerMatcher.match("Parris", text).index)
    }

    @Test
    fun searchFindsFactsAcrossAllMajorSubjects() {
        val german = KnowledgeBase.findDetailed("Was ist das Präteritum von gehen?")
        val chemistry = KnowledgeBase.findDetailed("Was ist das Elementsymbol für Gold?")
        val biology = KnowledgeBase.findDetailed("Wie viele Chromosomen hat eine menschliche Koerperzelle?")
        assertNotNull("Deutsch nicht gefunden", german)
        assertNotNull("Chemie nicht gefunden", chemistry)
        assertNotNull("Biologie nicht gefunden", biology)
        assertEquals("Au", chemistry!!.answer)
        assertEquals(Subject.BIOLOGY, biology!!.subject)
        assertFalse(german!!.ambiguous)
    }

    @Test
    fun vagueQuestionsDoNotPretendConfidence() {
        assertEquals(null, KnowledgeBase.findDetailed("Was ist das?"))
        assertEquals(null, KnowledgeBase.findDetailed(""))
        assertEquals(null, KnowledgeBase.findDetailed("Blablabla unsinnige Frage"))
    }

    @Test
    fun searchIsFastOnTheWholeDatabase() {
        // Index einmal aufbauen, dann 1000 Suchen messen.
        KnowledgeBase.findDetailed("Was ist die Hauptstadt von Frankreich?")
        val queries = facts.take(1000).map { it.question }
        val started = System.nanoTime()
        var hits = 0
        for (q in queries) if (KnowledgeBase.findDetailed(q) != null) hits++
        val avgMs = (System.nanoTime() - started) / 1_000_000.0 / queries.size
        println("Wissenssuche: ${"%.4f".format(avgMs)} ms pro Anfrage (n=${queries.size}, Treffer=$hits)")
        assertTrue("Suche zu langsam: $avgMs ms", avgMs < 5.0)
        assertTrue("Zu wenige Treffer: $hits", hits > queries.size * 0.8)
    }
}
