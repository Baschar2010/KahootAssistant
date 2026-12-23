package de.quizassistent.kahoot.capture

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import de.quizassistent.kahoot.core.AppLog
import de.quizassistent.kahoot.core.LogLevel

/**
 * Kurzlebige, transparente Activity. Sie holt genau einmal die Nutzerzustimmung für
 * MediaProjection ein; pro Frage ist keine manuelle Screenshot-Aktion nötig.
 */
class CapturePermissionActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        @Suppress("DEPRECATION")
        startActivityForResult(manager.createScreenCaptureIntent(), REQUEST_CAPTURE)
    }

    @Deprecated("Deprecated but required for startActivityForResult compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CAPTURE) {
            if (resultCode == RESULT_OK && data != null) {
                ScreenCaptureManager.start(applicationContext, data)
                AppLog.add(LogLevel.SUCCESS, "Bildschirmaufnahme gestartet")
            } else {
                AppLog.add(LogLevel.WARN, "Bildschirmaufnahme abgebrochen")
            }
            finish()
        }
    }

    companion object {
        private const val REQUEST_CAPTURE = 1001
    }
}
