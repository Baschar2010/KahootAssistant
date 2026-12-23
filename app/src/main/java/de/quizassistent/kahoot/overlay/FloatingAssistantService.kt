package de.quizassistent.kahoot.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import de.quizassistent.kahoot.R
import de.quizassistent.kahoot.core.AppLog
import de.quizassistent.kahoot.core.LogLevel
import de.quizassistent.kahoot.databinding.OverlayControlBinding
import de.quizassistent.kahoot.scan.AssistantController

/** Schwebender Start/Stopp-Knopf, der über SYSTEM_ALERT_WINDOW eingeblendet wird. */
class FloatingAssistantService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var params: WindowManager.LayoutParams? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        if (Settings.canDrawOverlays(this)) addOverlay()
        else AppLog.add(LogLevel.WARN, "Overlay-Berechtigung fehlt")
    }

    private fun addOverlay() {
        if (overlayView != null) return
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val binding = OverlayControlBinding.inflate(android.view.LayoutInflater.from(this))
        overlayView = binding.root

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 220
        }

        binding.buttonOverlayToggle.setOnClickListener {
            if (AssistantController.isRunning) AssistantController.stop() else AssistantController.start()
            updateIcon(binding)
        }
        binding.buttonOverlayClose.setOnClickListener { stopSelf() }

        var startX = 0f
        var startY = 0f
        var initialX = 0
        var initialY = 0
        overlayView?.setOnTouchListener { v, event ->
            val p = params ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.rawX; startY = event.rawY
                    initialX = p.x; initialY = p.y
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    p.x = initialX + (event.rawX - startX).toInt()
                    p.y = initialY + (event.rawY - startY).toInt()
                    windowManager?.updateViewLayout(v, p)
                    true
                }
                else -> false
            }
        }

        try {
            windowManager?.addView(overlayView, params)
            AppLog.add(LogLevel.SUCCESS, "Schwebender Knopf aktiv")
        } catch (e: Exception) {
            AppLog.add(LogLevel.ERROR, "Overlay konnte nicht angezeigt werden: ${e.message}")
        }
    }

    private fun updateIcon(binding: OverlayControlBinding) {
        binding.buttonOverlayToggle.setIconResource(
            if (AssistantController.isRunning) android.R.drawable.ic_media_pause
            else android.R.drawable.ic_media_play
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        overlayView?.let { runCatching { windowManager?.removeView(it) } }
        overlayView = null
        super.onDestroy()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, getString(R.string.channel_name), NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val pending = PendingIntent.getActivity(
            this, 0, Intent(this, de.quizassistent.kahoot.ui.MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_capture)
            .setContentTitle(getString(R.string.notif_overlay_title))
            .setContentText(getString(R.string.hint))
            .setContentIntent(pending)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "quiz_overlay"
        private const val NOTIFICATION_ID = 1203

        fun start(context: Context) {
            if (!Settings.canDrawOverlays(context)) {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                return
            }
            context.startForegroundService(Intent(context, FloatingAssistantService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FloatingAssistantService::class.java))
        }
    }
}
