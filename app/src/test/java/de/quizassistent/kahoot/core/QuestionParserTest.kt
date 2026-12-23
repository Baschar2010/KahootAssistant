package de.quizassistent.kahoot.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionParserTest {

    @Test
    fun parsesLabeledOptionsAndSubject() {
        val q = QuestionParser.parse(
            listOf("Was ist 12 * 3?", "A) 24", "B) 36", "C) 15", "D) 4"),
            CaptureSource.OCR
        )!!
        assertTrue(q.text.contains("12 * 3"))
        assertEquals(4, q.options.size)
        assertEquals("36", q.options[1].text)
        assertEquals(Subject.MATH, q.subject)
        assertEquals(CaptureSource.OCR, q.source)
    }

    @Test
    fun removesKahootUiNoise() {
        val q = QuestionParser.parse(
            listOf("Kahoot!", "Frage 2 von 5", "Wer entdeckte Amerika?", "A) Kolumbus", "B) Magellan")
        )!!
        assertEquals(2, q.options.size)
        assertTrue(q.text.startsWith("Wer entdeckte"))
        assertEquals(Subject.HISTORY, q.subject)
    }

    @Test
    fun handlesUnlabeledOptions() {
        val q = QuestionParser.parse(
            listOf("Welche Stadt ist die Hauptstadt von Frankreich?", "Berlin", "Paris", "Rom", "Madrid")
        )!!
        assertEquals(4, q.options.size)
        assertEquals("Paris", q.options[1].text)
        assertEquals(Subject.GEOGRAPHY, q.subject)
    }

    @Test
    fun rejectsEmptyInput() {
        assertEquals(null, QuestionParser.parse(listOf("", "  ", "Kahoot!")))
    }

    @Test
    fun normalizerHandlesUmlautsAndMarkers() {
        assertEquals("hauptstadt von frankreich", TextNormalizer.ascii("Hauptstadt von Frankreich"))
        assertEquals("Berlin", TextNormalizer.stripMarker("B) Berlin"))
        assertEquals('C', TextNormalizer.markerOf("(C) New York"))
    }

    @Test
    fun detectsSubjectWithGermanPluralForms() {
        assertEquals(Subject.BIOLOGY,
            QuestionParser.detectSubject("Wie viele Chromosomen haben menschliche Zellen?"))
        assertEquals(Subject.GEOGRAPHY,
            QuestionParser.detectSubject("Welche Hauptstädte liegen in Europa?"))
        assertEquals(Subject.CIVICS,
            QuestionParser.detectSubject("Was steht im Grundgesetz über Demokratie?"))
    }
}
