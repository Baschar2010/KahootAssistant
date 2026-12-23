package de.quizassistent.kahoot.automation

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.annotation.TargetApi
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import de.quizassistent.kahoot.core.AppLog
import de.quizassistent.kahoot.core.Bounds
import de.quizassistent.kahoot.core.KahootScreenDetector
import de.quizassistent.kahoot.core.LogLevel
import de.quizassistent.kahoot.core.RawTextLine
import de.quizassistent.kahoot.scan.AssistantController

/**
 * Offizieller Accessibility-Service: liest Text aus dem Fensterbaum, kann Knoten anklicken
 * und (API 30+) Screenshots über takeScreenshot liefern. Der Nutzer muss den Dienst
 * selbst in den Android-Einstellungen aktivieren.
 */
class QuizAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: QuizAccessibilityService? = null
            private set
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor = java.util.concurrent.Executor { mainHandler.post(it) }
    private var lastEventNotification = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        val info = serviceInfo ?: AccessibilityServiceInfo()
        info.notificationTimeout = 120
        serviceInfo = info
        AppLog.add(LogLevel.SUCCESS, "Bildschirmzugriff verbunden")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.packageName == packageName) return
        val foreground = event.packageName?.toString()
        // Nur Kahoot-Events wecken den Scan-Loop; andere Apps produzieren sonst unnötige Arbeit.
        if (!KahootScreenDetector.isKahootPackage(foreground)) return
        val now = System.currentTimeMillis()
        if (now - lastEventNotification < 120L) return
        lastEventNotification = now
        AssistantController.onExternalEvent()
    }

    override fun onInterrupt() {
        AppLog.add(LogLevel.WARN, "Bildschirmzugriff unterbrochen")
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    /** Sammelt sichtbare Texte inklusive Bounds; begrenzt, um IPC-Kosten zu kontrollieren. */
    fun collectText(maxNodes: Int = 350): List<NodeText> {
        val root = rootInActiveWindow ?: return emptyList()
        val result = mutableListOf<NodeText>()
        val stack = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()
        stack.addLast(root to 0)
        var visited = 0
        while (stack.isNotEmpty() && visited < maxNodes) {
            val (node, depth) = stack.removeLast()
            visited++
            if (depth > 14) continue
            val text = node.text?.toString()?.trim().takeUnless { it.isNullOrEmpty() }
                ?: node.contentDescription?.toString()?.trim().takeUnless { it.isNullOrEmpty() }
            if (!text.isNullOrEmpty() && text.length <= 200) {
                val r = Rect()
                node.getBoundsInScreen(r)
                result.add(NodeText(text, Bounds(r.left, r.top, r.right, r.bottom), node))
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                for (i in 0 until node.childCount) {
                    node.getChild(i)?.let { stack.addLast(it to depth + 1) }
                }
            } else {
                @Suppress("DEPRECATION")
                for (i in 0 until node.childCount) {
                    node.getChild(i)?.let { stack.addLast(it to depth + 1) }
                }
            }
        }
        return result
    }

    /** Paketname des gerade sichtbaren Fensters, falls verfügbar. */
    fun foregroundPackage(): String? = rootInActiveWindow?.packageName?.toString()

    /** Accessibilité-Zeilen inklusive Bounds für die gemeinsame Auswertung mit OCR. */
    fun collectLines(maxNodes: Int = 350): List<RawTextLine> =
        collectText(maxNodes).map { RawTextLine(it.text, it.bounds, de.quizassistent.kahoot.core.CaptureSource.ACCESSIBILITY) }

    /** Klickt einen Knoten per ACTION_CLICK oder fällt auf eine Gesten-Berührung zurück. */
    fun tap(targetText: String, bounds: Bounds?): Boolean {
        val nodes = collectText()
        val wanted = normalize(targetText)
        val match = nodes.firstOrNull { normalize(it.text) == wanted }
            ?: nodes.firstOrNull { wanted.isNotEmpty() && normalize(it.text).contains(wanted) }

        if (match != null && match.node != null) {
            val ok = match.node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            if (ok) {
                AppLog.add(LogLevel.SUCCESS, "Geklickt: ${targetText.take(40)}")
                return true
            }
        }
        if (bounds != null) {
            val path = android.graphics.Path().apply { moveTo(bounds.centerX.toFloat(), bounds.centerY.toFloat()) }
            val gesture = android.accessibilityservice.GestureDescription.Builder()
                .addStroke(android.accessibilityservice.GestureDescription.StrokeDescription(path, 0, 60))
                .build()
            val ok = dispatchGesture(gesture, null, mainHandler)
            if (ok) AppLog.add(LogLevel.SUCCESS, "Geste getippt: (${bounds.centerX}, ${bounds.centerY})")
            return ok
        }
        AppLog.add(LogLevel.WARN, "Kein klickbarer Knoten für: ${targetText.take(40)}")
        return false
    }

    @TargetApi(Build.VERSION_CODES.R)
    fun captureScreen(onBitmap: (Bitmap?) -> Unit) {
        try {
            takeScreenshot(Display.DEFAULT_DISPLAY, executor, object : TakeScreenshotCallback {
                override fun onSuccess(screenshot: ScreenshotResult) {
                    val bitmap = Bitmap.wrapHardwareBuffer(screenshot.hardwareBuffer, screenshot.colorSpace)
                    val copy = bitmap?.copy(Bitmap.Config.ARGB_8888, false)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        screenshot.hardwareBuffer.close()
                    }
                    onBitmap(copy)
                }
                override fun onFailure(errorCode: Int) {
                    AppLog.add(LogLevel.WARN, "Accessibility-Screenshot fehlgeschlagen (Code $errorCode)")
                    onBitmap(null)
                }
            })
        } catch (e: Exception) {
            AppLog.add(LogLevel.WARN, "Screenshot nicht verfügbar: ${e.message}")
            onBitmap(null)
        }
    }

    private fun normalize(value: String): String =
        value.lowercase().replace(Regex("[^a-z0-9äöüß ]"), "").replace(Regex("\\s+"), " ").trim()

    data class NodeText(val text: String, val bounds: Bounds?, val node: AccessibilityNodeInfo?)
}
