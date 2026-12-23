package de.quizassistent.kahoot

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppSmokeTest {

    @Test
    fun coreComponentsArePresent() {
        assertNotNull(Class.forName("de.quizassistent.kahoot.automation.QuizAccessibilityService"))
        assertNotNull(Class.forName("de.quizassistent.kahoot.capture.ScreenCaptureService"))
        assertNotNull(Class.forName("de.quizassistent.kahoot.ui.MainActivity"))
    }

    @Test
    fun expressionEvaluatorWorksOnDevice() {
        assertTrue(de.quizassistent.kahoot.solver.ExpressionEvaluator.tryEvaluate("6 * 7") == 42.0)
    }
}
