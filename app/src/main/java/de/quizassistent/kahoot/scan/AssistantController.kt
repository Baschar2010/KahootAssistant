package de.quizassistent.kahoot.scan

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import de.quizassistent.kahoot.automation.QuizAccessibilityService
import de.quizassistent.kahoot.capture.ScreenCaptureManager
import de.quizassistent.kahoot.core.AppLog
import de.quizassistent.kahoot.core.Bounds
import de.quizassistent.kahoot.core.CaptureSource
import de.quizassistent.kahoot.core.LogLevel
import de.quizassistent.kahoot.core.Prefs
import de.quizassistent.kahoot.core.QuestionParser
import de.quizassistent.kahoot.core.RawTextLine
import de.quizassistent.kahoot.core.RecognizedQuestion
import de.quizassistent.kahoot.core.ScreenFrame
import de.quizassistent.kahoot.core.ScreenTextMerger
import de.quizassistent.kahoot.core.ScreenFrameTracker
import de.quizassistent.kahoot.core.FrameDecision
import de.quizassistent.kahoot.recognition.OcrEngine
import de.quizassistent.kahoot.solver.AnswerCache
import de.quizassistent.kahoot.solver.SolverEngine

data class AssistantState(
    val running: Boolean = false,
    val question: String = "",
    val options: List<String> = emptyList(),
    val result: de.quizassistent.kahoot.core.SolveResult? = null,
    val source: CaptureSource = CaptureSource.UNKNOWN,
    val latencyMs: Long = 0L,
    val memoryMb: Long = 0L,
    val scanCount: Long = 0L,
    val kahootDetected: Boolean = false,
    val detectionStatus: String = "",
    val sequence: Long = 0L,
    val recognitionMs: Long = 0L,
    val ocrMs: Long = 0L,
    val frameAgeMs: Long = -1L,
    val optionsChanged: Boolean = false
)

/**
 * Zentraler Scan-Loop: Kahoot erkennen -> Accessibility/OCR zusammenführen ->
 * Änderungen erkennen -> lösen -> optionale Bedienung.
 *
 * Es wird nur bei einer echten Änderung der Frage oder der Antwortoptionen gerechnet.
 * Timer-Updates, wiederholte Events und veraltete OCR-Callbacks werden verworfen.
 */
object AssistantController {

    private const val MAX_FRAME_AGE_MS = 1_500L

    private var context: Context? = null
    private var prefs: Prefs? = null
    private var ocr: OcrEngine? = null
    private val solver = SolverEngine()
    private val cache = AnswerCache()
    private val tracker = ScreenFrameTracker()

    private var thread: HandlerThread? = null
    private var handler: Handler? = null
    private val stateListeners = mutableListOf<(AssistantState) -> Unit>()

    @Volatile
    var state = AssistantState()
        private set

    @Volatile
    var isRunning: Boolean = false
        private set

    private var scanCount = 0L
    private var lastOcrAt = 0L
    private var lastOcrFrameVersion = -1L
    private var lastScreenCaptureAt = 0L
    private var lastMissingAccessLog = 0L
    private var lastAutoTapHintSequence = -1L

    @Volatile
    private var captureInFlight = false

    fun init(appContext: Context) {
        if (context != null) return
        context = appContext.applicationContext
        prefs = Prefs(appContext)
        ocr = OcrEngine(appContext)
    }

    fun addStateListener(listener: (AssistantState) -> Unit) {
        stateListeners.add(listener)
        listener(state)
    }

    fun removeStateListener(listener: (AssistantState) -> Unit) {
        stateListeners.remove(listener)
    }

    fun start(): Boolean {
        if (isRunning) return true
        val ctx = context ?: return false
        isRunning = true
        tracker.reset()
        lastOcrFrameVersion = -1L
        if (thread == null) {
            thread = HandlerThread("quiz-scan").also { it.start() }
            handler = Handler(thread!!.looper)
        }
        AppLog.add(LogLevel.SUCCESS, "Assistent gestartet")
        publish(state.copy(running = true))
        schedule(0L)
        return true
    }

    fun stop() {
        if (!isRunning) return
        isRunning = false
        handler?.removeCallbacksAndMessages(null)
        tracker.reset()
        AppLog.add(LogLevel.INFO, "Assistent gestoppt")
        publish(state.copy(running = false, kahootDetected = false, detectionStatus = "Assistent gestoppt"))
    }

    fun clearCache() {
        cache.clear()
        tracker.reset()
        lastOcrFrameVersion = -1L
        AppLog.add(LogLevel.INFO, "Antwort-Cache und Frame-Verlauf geleert")
    }

    /** Nur für den expliziten Selbsttest; löst niemals eine Berührung aus. */
    fun runSelfTest(): SelfTestReport = SelfTestRunner.run()

    fun onExternalEvent() {
        if (!isRunning) return
        handler?.removeCallbacks(scanRunnable)
        handler?.postDelayed(scanRunnable, 120L)
    }

    private fun schedule(delay: Long) {
        handler?.postDelayed(scanRunnable, delay)
    }

    private val scanRunnable = Runnable {
        if (!isRunning) return@Runnable
        val startedNs = System.nanoTime()
        try {
            scanOnce(startedNs)
        } catch (e: Exception) {
            AppLog.add(LogLevel.ERROR, "Scan-Fehler: ${e.message}")
        }
        schedule((prefs?.scanIntervalMs ?: 400).toLong())
    }

    private fun scanOnce(startedNs: Long) {
        val p = prefs ?: return
        val mode = p.captureMode // 0 = auto, 1 = nur Accessibility, 2 = nur OCR
        val service = QuizAccessibilityService.instance
        val accessLines = if (mode == 2) emptyList() else service?.collectLines() ?: emptyList()
        val foreground = service?.foregroundPackage()
        val now = System.currentTimeMillis()

        var lines = accessLines
        var source = CaptureSource.ACCESSIBILITY
        var frameVersion = ScreenCaptureManager.frameVersion
        var frameAge = if (ScreenCaptureManager.latestFrameAt > 0L)
            now - ScreenCaptureManager.latestFrameAt else -1L
        var ocrMs = 0L

        // Schnellpfad: Wenn Accessibility schon eine vollständige Frage liefert, kein OCR nötig.
        val accessibleQuestion = if (accessLines.isEmpty()) null
        else QuestionParser.parseWithLines(accessLines, CaptureSource.ACCESSIBILITY)
        val needsOcr = mode != 1 &&
            (accessibleQuestion == null || accessibleQuestion.options.size < 2)

        if (needsOcr && now - lastOcrAt > 200L) {
            val bitmap = ScreenCaptureManager.latestBitmap
            val fresh = bitmap != null && frameAge in 0..MAX_FRAME_AGE_MS
            if (fresh && ScreenCaptureManager.frameVersion != lastOcrFrameVersion) {
                lastOcrAt = now
                lastOcrFrameVersion = ScreenCaptureManager.frameVersion
                val ocrStarted = System.nanoTime()
                val ocrLines = recognizeScaled(bitmap, ScreenCaptureManager.captureScale)
                ocrMs = (System.nanoTime() - ocrStarted) / 1_000_000L
                lines = ScreenTextMerger.merge(accessLines, ocrLines)
                source = if (accessLines.isEmpty()) CaptureSource.OCR else CaptureSource.MERGED
            } else if (bitmap == null && !captureInFlight &&
                now - lastScreenCaptureAt > 1_000L &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && service != null
            ) {
                // Offizieller Accessibility-Screenshot, falls keine MediaProjection aktiv ist.
                lastScreenCaptureAt = now
                val expectedSequence = tracker.currentSequence
                captureInFlight = true
                service.captureScreen { bmp ->
                    captureInFlight = false
                    handler?.post {
                        if (!isRunning || bmp == null) return@post
                        if (tracker.currentSequence != expectedSequence) {
                            AppLog.add(LogLevel.INFO, "Veraltetes Screenshot-Ergebnis verworfen")
                            return@post
                        }
                        val ocrStarted = System.nanoTime()
                        val fallback = recognizeScaled(bmp, 1f)
                        val elapsed = (System.nanoTime() - ocrStarted) / 1_000_000L
                        analyzeFrame(
                            lines = ScreenTextMerger.merge(emptyList(), fallback),
                            source = CaptureSource.OCR,
                            packageName = foreground,
                            startedNs = System.nanoTime(),
                            ocrMs = elapsed,
                            frameVersion = -1L,
                            frameAge = 0L,
                            allowTap = true
                        )
                    }
                }
                return
            }
        }

        if (lines.isEmpty()) {
            val missingAccess = service == null && mode != 2
            if (missingAccess && now - lastMissingAccessLog > 8_000L) {
                lastMissingAccessLog = now
                AppLog.add(LogLevel.WARN, "Bildschirmzugriff fehlt: bei „Bildschirmzugriff“ auf Öffnen tippen und Dienst einschalten")
            }
            publish(
                state.copy(
                    kahootDetected = false,
                    detectionStatus = if (missingAccess)
                        "Bildschirmzugriff fehlt – bitte bei Berechtigungen aktivieren"
                    else "Kein Text auf dem Bildschirm",
                    recognitionMs = (System.nanoTime() - startedNs) / 1_000_000L,
                    ocrMs = ocrMs,
                    frameAgeMs = frameAge
                )
            )
            return
        }

        analyzeFrame(lines, source, foreground, startedNs, ocrMs, frameVersion, frameAge, true,
            if (source == CaptureSource.ACCESSIBILITY && lines === accessLines) accessibleQuestion else null)
    }

    private fun analyzeFrame(
        lines: List<RawTextLine>,
        source: CaptureSource,
        packageName: String?,
        startedNs: Long,
        ocrMs: Long,
        frameVersion: Long,
        frameAge: Long,
        allowTap: Boolean,
        preParsed: RecognizedQuestion? = null
    ) {
        val analysis = tracker.analyze(
            ScreenFrame(
                lines = lines,
                source = source,
                packageName = packageName,
                frameVersion = frameVersion
            ),
            preParsed
        )
        val recognitionMs = (System.nanoTime() - startedNs) / 1_000_000L
        val base = state.copy(
            kahootDetected = analysis.detection.detected,
            detectionStatus = analysis.reason,
            recognitionMs = recognitionMs,
            ocrMs = ocrMs,
            frameAgeMs = frameAge,
            source = source,
            sequence = analysis.sequence
        )

        if (analysis.decision == FrameDecision.NOT_KAHOOT || analysis.question == null) {
            publish(
                base.copy(
                    question = "",
                    options = emptyList(),
                    result = null,
                    scanCount = scanCount
                )
            )
            return
        }

        if (analysis.decision == FrameDecision.UNCHANGED) {
            publish(base.copy(scanCount = scanCount))
            return
        }

        val question = analysis.question
        AppLog.add(
            LogLevel.SUCCESS,
            "Erkannt ($source, ${analysis.reason}): ${question.text.take(90)} | " +
                "Optionen: ${question.options.joinToString(", ") { it.text.take(40) }}"
        )
        val cached = cache.get(question.identityKey)
        val result: de.quizassistent.kahoot.core.SolveResult
        if (cached != null) {
            result = cached
            AppLog.add(LogLevel.INFO, "Cache-Treffer: ${result.answer}")
        } else {
            result = solver.solve(question, prefs?.minConfidence ?: 0.55f)
            cache.put(question.identityKey, result)
        }

        publish(
            base.copy(
                question = question.text,
                options = question.options.map { "${it.index + 1}. ${it.text}" },
                result = result,
                source = question.source,
                latencyMs = recognitionMs,
                memoryMb = usedMemoryMb(),
                scanCount = ++scanCount,
                optionsChanged = analysis.decision == FrameDecision.OPTIONS_CHANGED
            )
        )

        val p = prefs ?: return
        if (result.optionIndex == null || result.confidence < p.minConfidence) {
            AppLog.add(LogLevel.WARN, "Keine sichere Antwort (${(result.confidence * 100).toInt()} %)")
            return
        }
        if (!allowTap || !p.autoTap) {
            if (!p.autoTap && analysis.sequence != lastAutoTapHintSequence) {
                lastAutoTapHintSequence = analysis.sequence
                AppLog.add(LogLevel.INFO, "Antwort gefunden, aber AutoTap ist aus – Schalter „Automatisches Antippen“ im Statusfeld prüfen")
            }
            return
        }
        if (tracker.currentSequence != analysis.sequence) {
            AppLog.add(LogLevel.INFO, "Antippen verworfen: Frage bereits gewechselt")
            return
        }
        val service = QuizAccessibilityService.instance
        if (service == null) {
            AppLog.add(LogLevel.WARN, "Automatisches Antippen braucht aktivierten Bildschirmzugriff")
            return
        }
        val option = question.options.firstOrNull { it.index == result.optionIndex } ?: return
        service.tap(option.text, option.bounds)
    }

    private fun recognizeScaled(bitmap: android.graphics.Bitmap, scale: Float): List<de.quizassistent.kahoot.core.OcrLine> {
        val lines = ocr?.recognizeLines(bitmap) ?: return emptyList()
        if (scale == 1f) return lines
        return lines.map { line ->
            line.copy(bounds = line.bounds?.let { b ->
                Bounds(
                    (b.left * scale).toInt(),
                    (b.top * scale).toInt(),
                    (b.right * scale).toInt(),
                    (b.bottom * scale).toInt()
                )
            })
        }
    }

    private fun publish(next: AssistantState) {
        state = next
        stateListeners.forEach { it(next) }
    }

    private fun usedMemoryMb(): Long {
        val ctx = context ?: return 0L
        val manager = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(info)
        return (info.totalMem - info.availMem) / (1024L * 1024L)
    }
}
