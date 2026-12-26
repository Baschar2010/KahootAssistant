package de.quizassistent.kahoot.capture

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap

object ScreenCaptureManager {
    @Volatile
    var latestBitmap: Bitmap? = null

    @Volatile
    var isCapturing: Boolean = false

    /** Zeitpunkt des letzten echten Bildes – verhindert OCR auf veralteten Frames. */
    @Volatile
    var latestFrameAt: Long = 0L

    /** Erhöht sich nur bei einem neuen Bild; OCR läuft höchstens einmal pro Version. */
    @Volatile
    var frameVersion: Long = 0L

    /** Faktor von Bitmap-Koordinaten zu vollen Display-Koordinaten (für Tap-Gesten). */
    @Volatile
    var captureScale: Float = 1f

    fun start(context: Context, projectionResult: Intent) {
        val intent = Intent(context, ScreenCaptureService::class.java).apply {
            action = ScreenCaptureService.ACTION_START
            putExtra(ScreenCaptureService.EXTRA_RESULT, projectionResult)
        }
        context.startForegroundService(intent)
    }

    fun stop(context: Context) {
        val intent = Intent(context, ScreenCaptureService::class.java).apply {
            action = ScreenCaptureService.ACTION_STOP
        }
        context.startService(intent)
    }
}
