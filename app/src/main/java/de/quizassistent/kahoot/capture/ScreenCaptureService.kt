package de.quizassistent.kahoot.capture

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.Display
import androidx.core.app.NotificationCompat
import de.quizassistent.kahoot.R
import de.quizassistent.kahoot.core.AppLog
import de.quizassistent.kahoot.core.LogLevel

/** Hintergrunddienst, der den Bildschirm via MediaProjection als Bitmaps bereitstellt. */
class ScreenCaptureService : Service() {

    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var thread: HandlerThread? = null
    private var handler: Handler? = null
    private var lastFrameAt = 0L

    override fun onCreate() {
        super.onCreate()
        createChannel()
        thread = HandlerThread("quiz-capture").also { it.start() }
        handler = Handler(thread!!.looper)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(NOTIFICATION_ID, buildNotification(),
                        android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
                } else {
                    startForeground(NOTIFICATION_ID, buildNotification())
                }
                val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(EXTRA_RESULT, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra<Intent>(EXTRA_RESULT)
                }
                if (result == null) {
                    AppLog.add(LogLevel.ERROR, "Kein MediaProjection-Ergebnis erhalten")
                    stopSelf()
                    return START_NOT_STICKY
                }
                startCapture(result)
            }
            ACTION_STOP -> {
                stopCapture()
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun startCapture(result: Intent) {
        try {
            val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            projection = manager.getMediaProjection(android.app.Activity.RESULT_OK, result)
            val metrics = resources.displayMetrics
            val scale = 0.7f
            val width = (metrics.widthPixels * scale).toInt().coerceAtLeast(540)
            val height = (metrics.heightPixels * scale).toInt().coerceAtLeast(960)
            val dpi = metrics.densityDpi

            imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
            imageReader?.setOnImageAvailableListener({ reader ->
                val image = reader.acquireLatestImage() ?: return@setOnImageAvailableListener
                try {
                    val now = System.currentTimeMillis()
                    if (now - lastFrameAt < 130L) return@setOnImageAvailableListener
                    lastFrameAt = now
                    val plane = image.planes[0]
                    val buffer = plane.buffer
                    buffer.position(0)
                    val raw = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                    raw.copyPixelsFromBuffer(buffer)
                    val scaled = if (width > 900) {
                        val factor = 900f / width
                        Bitmap.createScaledBitmap(raw, 900, (height * factor).toInt(), false)
                    } else raw
                    if (scaled !== raw) raw.recycle()
                    ScreenCaptureManager.latestBitmap = scaled
                    ScreenCaptureManager.captureScale = resources.displayMetrics.widthPixels.toFloat() / scaled.width
                    ScreenCaptureManager.latestFrameAt = now
                    ScreenCaptureManager.frameVersion++
                    ScreenCaptureManager.isCapturing = true
                } catch (e: Exception) {
                    AppLog.add(LogLevel.WARN, "Frame-Fehler: ${e.message}")
                } finally {
                    image.close()
                }
            }, handler)

            val flags = DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR
            virtualDisplay = projection?.createVirtualDisplay(
                "QuizAssistantCapture", width, height, dpi, flags, imageReader?.surface, null, handler
            )
            AppLog.add(LogLevel.SUCCESS, "Bildschirmaufnahme aktiv (${width}x${height})")
        } catch (e: Exception) {
            AppLog.add(LogLevel.ERROR, "Aufnahme konnte nicht gestartet werden: ${e.message}")
            stopSelf()
        }
    }

    private fun stopCapture() {
        virtualDisplay?.release()
        virtualDisplay = null
        imageReader?.close()
        imageReader = null
        projection?.stop()
        projection = null
        ScreenCaptureManager.latestBitmap = null
        ScreenCaptureManager.isCapturing = false
        AppLog.add(LogLevel.INFO, "Bildschirmaufnahme gestoppt")
    }

    override fun onDestroy() {
        stopCapture()
        handler?.removeCallbacksAndMessages(null)
        thread?.quitSafely()
        thread = null
        super.onDestroy()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, getString(R.string.channel_name), NotificationManager.IMPORTANCE_LOW
            ).apply { description = getString(R.string.channel_description) }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val pending = android.app.PendingIntent.getActivity(
            this, 0, Intent(this, de.quizassistent.kahoot.ui.MainActivity::class.java),
            android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )
        val builder = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_capture)
            .setContentTitle(getString(R.string.notif_capture_title))
            .setContentText(getString(R.string.hint))
            .setContentIntent(pending)
            .setOngoing(true)
        return builder.build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "start"
        const val ACTION_STOP = "stop"
        const val EXTRA_RESULT = "projection_result"
        private const val CHANNEL_ID = "quiz_capture"
        private const val NOTIFICATION_ID = 1202
    }
}
