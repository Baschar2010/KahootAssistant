package de.quizassistent.kahoot.automation

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.accessibilityservice.GestureDescription
import android.annotation.TargetApi
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import de.quizassistent.kahoot.core.AppLog
import de.quizassistent.kahoot.core.Bounds
import de.quizassistent.kahoot.core.CaptureSource
import de.quizassistent.kahoot.core.LogLevel
import de.quizassistent.kahoot.core.Prefs
import de.quizassistent.kahoot.core.RawTextLine
import de.quizassistent.kahoot.scan.AssistantController
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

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

    @Volatile
    private var lastForegroundPackage: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        val info = serviceInfo ?: AccessibilityServiceInfo()
        info.notificationTimeout = 80
        serviceInfo = info
        // Damit die App auch nach einem Neustart des Dienstes sofort wieder mitliest.
        AssistantController.init(applicationContext)
        if (Prefs(applicationContext).autoStart) AssistantController.start()
        AppLog.add(LogLevel.SUCCESS, "Bildschirmzugriff verbunden")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.packageName == packageName) return
        // Jeden Fensterwechsel merken: Bei Kahoot im Browser oder wenn rootInActiveWindow
        // vorübergehend null ist, bleibt der Paketname trotzdem bekannt.
        event.packageName?.toString()?.takeUnless { it.isBlank() }?.let { lastForegroundPackage = it }
        val now = System.currentTimeMillis()
        if (now - lastEventNotification < 80L) return
        lastEventNotification = now
        // Nicht auf „kahoot“ im Paketnamen filtern: Kahoot läuft oft im Browser,
        // und manche ROMs melden beim ersten Event einen anderen Paketnamen.
        AssistantController.onExternalEvent()
    }

    override fun onInterrupt() {
        AppLog.add(LogLevel.WARN, "Bildschirmzugriff unterbrochen")
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    /** Aktive Fensterwurzeln; rootInActiveWindow zuerst, danach weitere sichtbare Fenster. */
    private fun activeRoots(): List<AccessibilityNodeInfo> {
        val roots = ArrayList<AccessibilityNodeInfo>()
        rootInActiveWindow?.let { roots.add(it) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                for (window in windows) {
                    val root = window.root ?: continue
                    if (roots.none { it.packageName == root.packageName }) roots.add(root)
                }
            } catch (e: Exception) {
                AppLog.add(LogLevel.WARN, "Fensterliste nicht lesbar: ${e.message}")
            }
        }
        return roots
    }

    /** Sammelt sichtbare Texte inklusive Bounds; begrenzt, um IPC-Kosten zu kontrollieren. */
    fun collectText(maxNodes: Int = 1200): List<NodeText> {
        val roots = activeRoots()
        if (roots.isEmpty()) return emptyList()
        val seen = HashSet<String>()
        val visible = ArrayList<NodeText>()
        val hidden = ArrayList<NodeText>()
        val queue = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()
        for (root in roots) queue.addLast(root to 0)
        var visited = 0
        while (queue.isNotEmpty() && visited < maxNodes) {
            val (node, depth) = queue.removeFirst()
            visited++
            if (depth > 28) continue
            try {
                val text = node.text?.toString()?.trim().takeUnless { it.isNullOrEmpty() }
                    ?: node.contentDescription?.toString()?.trim().takeUnless { it.isNullOrEmpty() }
                if (!text.isNullOrEmpty() && text.length <= 200) {
                    val r = Rect()
                    node.getBoundsInScreen(r)
                    val key = "$text|${r.left},${r.top},${r.right},${r.bottom}"
                    if (seen.add(key)) {
                        val item = NodeText(text, Bounds(r.left, r.top, r.right, r.bottom), node)
                        val isVisible = try {
                            @Suppress("DEPRECATION")
                            node.isVisibleToUser
                        } catch (_: Exception) {
                            true
                        }
                        if (isVisible) visible.add(item) else hidden.add(item)
                    }
                }
                for (i in 0 until node.childCount) {
                    node.getChild(i)?.let { queue.addLast(it to depth + 1) }
                }
            } catch (e: Exception) {
                // Einzelne veraltete Knoten dürfen den gesamten Scan nicht abbrechen.
            }
        }
        return (visible + hidden).take(maxNodes)
    }

    /** Paketname des gerade sichtbaren Fensters, mit Rückfall auf das letzte Event. */
    fun foregroundPackage(): String? {
        rootInActiveWindow?.packageName?.toString()?.let {
            if (it.isNotBlank() && it != packageName) return it
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                for (window in windows.sortedByDescending { it.isActive }) {
                    val pkg = window.root?.packageName?.toString()
                    if (!pkg.isNullOrBlank() && pkg != packageName) return pkg
                }
            } catch (_: Exception) {
                // Fensterliste kann während eines Wechsels leer sein.
            }
        }
        return lastForegroundPackage
    }

    /** Accessibility-Zeilen inklusive Bounds für die gemeinsame Auswertung mit OCR. */
    fun collectLines(maxNodes: Int = 1200): List<RawTextLine> =
        collectText(maxNodes).map { RawTextLine(it.text, it.bounds, CaptureSource.ACCESSIBILITY) }

    /** Klickt einen Knoten per ACTION_CLICK (inkl. klickbarer Vorfahren) oder per Geste. */
    fun tap(targetText: String, bounds: Bounds?): Boolean {
        val nodes = collectText()
        val wanted = normalize(targetText)
        val match = nodes.firstOrNull { normalize(it.text) == wanted }
            ?: nodes.firstOrNull { wanted.isNotEmpty() && normalize(it.text).contains(wanted) }

        if (match?.node != null) {
            var node: AccessibilityNodeInfo? = match.node
            var hops = 0
            while (node != null && hops < 8) {
                try {
                    if (node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                        AppLog.add(LogLevel.SUCCESS, "Geklickt: ${targetText.take(40)}")
                        return true
                    }
                } catch (_: Exception) {
                    // Knoten kann zwischen Erkennung und Klick verschwunden sein.
                }
                node = try { node.parent } catch (_: Exception) { null }
                hops++
            }
        }

        val target = validBounds(bounds) ?: validBounds(match?.bounds)
        if (target == null) {
            AppLog.add(LogLevel.WARN, "Kein klickbarer Knoten und keine gültige Position für: ${targetText.take(40)}")
            return false
        }
        // dispatchGesture muss auf dem Hauptthread laufen; der Scan läuft auf einem Hintergrund-Thread.
        val started = AtomicBoolean(false)
        val done = CountDownLatch(1)
        val dispatch = {
            try {
                val path = android.graphics.Path().apply {
                    moveTo(target.centerX.toFloat(), target.centerY.toFloat())
                }
                val gesture = GestureDescription.Builder()
                    .addStroke(GestureDescription.StrokeDescription(path, 0, 120))
                    .build()
                val ok = dispatchGesture(gesture, object : AccessibilityService.GestureResultCallback() {
                    override fun onCompleted(completedGesture: GestureDescription) {
                        AppLog.add(LogLevel.SUCCESS, "Geste getippt: (${target.centerX}, ${target.centerY})")
                    }

                    override fun onCancelled(cancelledGesture: GestureDescription) {
                        AppLog.add(LogLevel.WARN, "Geste abgebrochen: (${target.centerX}, ${target.centerY})")
                    }
                }, mainHandler)
                started.set(ok)
                if (!ok) AppLog.add(LogLevel.WARN, "Geste konnte nicht gestartet werden")
            } finally {
                done.countDown()
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            dispatch()
        } else {
            mainHandler.post(dispatch)
            try {
                done.await(1, TimeUnit.SECONDS)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }
        return started.get()
    }

    private fun validBounds(bounds: Bounds?): Bounds? {
        if (bounds == null) return null
        val dm = resources.displayMetrics
        val width = dm.widthPixels
        val height = dm.heightPixels
        if (bounds.right - bounds.left < 8 || bounds.bottom - bounds.top < 8) return null
        if (bounds.right <= 0 || bounds.bottom <= 0 || bounds.left >= width || bounds.top >= height) return null
        return Bounds(
            bounds.left.coerceIn(0, width - 1),
            bounds.top.coerceIn(0, height - 1),
            bounds.right.coerceIn(1, width),
            bounds.bottom.coerceIn(1, height)
        )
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
        value.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9äöüß ]"), "").replace(Regex("\\s+"), " ").trim()

    data class NodeText(val text: String, val bounds: Bounds?, val node: AccessibilityNodeInfo?)
}
