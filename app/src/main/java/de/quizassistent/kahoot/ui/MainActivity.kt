package de.quizassistent.kahoot.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.AdapterView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import de.quizassistent.kahoot.R
import de.quizassistent.kahoot.automation.QuizAccessibilityService
import de.quizassistent.kahoot.capture.CapturePermissionActivity
import de.quizassistent.kahoot.capture.ScreenCaptureManager
import de.quizassistent.kahoot.core.AppLog
import de.quizassistent.kahoot.core.LogLevel
import de.quizassistent.kahoot.core.Prefs
import de.quizassistent.kahoot.core.ScanEvent
import de.quizassistent.kahoot.databinding.ActivityMainBinding
import de.quizassistent.kahoot.overlay.FloatingAssistantService
import de.quizassistent.kahoot.scan.AssistantController
import de.quizassistent.kahoot.scan.AssistantState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: Prefs
    private var uiReady = false
    private var capturePromptShown = false

    private val stateListener: (AssistantState) -> Unit = { state ->
        runOnUiThread { if (uiReady) renderState(state) }
    }
    private val logListener: (List<ScanEvent>) -> Unit = { events ->
        runOnUiThread { if (uiReady) renderLog(events) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        prefs = Prefs(this)
        applyTheme()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        AssistantController.init(applicationContext)

        setupPermissionRows()
        setupControls()
        setupSettings()

        uiReady = true
        AssistantController.addStateListener(stateListener)
        AppLog.addListener(logListener)
        refreshPermissions()
    }

    override fun onResume() {
        super.onResume()
        if (uiReady) refreshPermissions()
    }

    override fun onDestroy() {
        AssistantController.removeStateListener(stateListener)
        AppLog.removeListener(logListener)
        super.onDestroy()
    }

    private fun applyTheme() {
        AppCompatDelegate.setDefaultNightMode(
            when (prefs.themeMode) {
                1 -> AppCompatDelegate.MODE_NIGHT_NO
                2 -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )
    }

    private fun setupPermissionRows() {
        binding.rowOverlay.permLabel.setText(R.string.perm_overlay)
        binding.rowAccessibility.permLabel.setText(R.string.perm_accessibility)
        binding.rowNotifications.permLabel.setText(R.string.perm_notifications)
        binding.rowCapture.permLabel.setText(R.string.perm_capture)

        binding.rowOverlay.permButton.setOnClickListener {
            startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            )
        }
        binding.rowAccessibility.permButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        binding.rowNotifications.permButton.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_NOTIFICATIONS)
            }
        }
        binding.rowCapture.permButton.setOnClickListener {
            startActivity(Intent(this, CapturePermissionActivity::class.java))
        }
    }

    private fun setupControls() {
        binding.buttonStart.setOnClickListener {
            AssistantController.start()
            if (!isAccessibilityEnabled()) {
                AppLog.add(LogLevel.WARN, "Starte ohne Bildschirmzugriff – bitte zuerst bei Berechtigungen aktivieren")
                refreshPermissions()
            }
            if (Settings.canDrawOverlays(this)) FloatingAssistantService.start(this)
        }
        binding.buttonStop.setOnClickListener {
            AssistantController.stop()
            FloatingAssistantService.stop(this)
        }
        binding.buttonClearCache.setOnClickListener { AssistantController.clearCache() }
        binding.buttonSelfTest.setOnClickListener { runSelfTest() }
    }

    private fun runSelfTest() {
        binding.buttonSelfTest.isEnabled = false
        binding.textSelfTest.setText(R.string.selftest_running)
        Thread {
            val report = AssistantController.runSelfTest()
            runOnUiThread {
                val lines = report.steps.map { step ->
                    "${if (step.passed) "✓" else "✗"} ${step.name} — ${step.detail} (${step.elapsedMs} ms)"
                }
                binding.textSelfTest.text = "${report.summary} · ${report.totalMs} ms\n" +
                    lines.joinToString("\n")
                binding.buttonSelfTest.isEnabled = true
            }
        }.start()
    }

    private fun setupSettings() {
        binding.switchAutoTap.isChecked = prefs.autoTap
        binding.switchAutoTap.setOnCheckedChangeListener { _, checked ->
            prefs.autoTap = checked
            if (checked && !isAccessibilityEnabled()) {
                AppLog.add(LogLevel.WARN, "AutoTap aktiviert, aber Bildschirmzugriff fehlt")
            }
        }

        binding.spinnerScan.setSelection(scanIntervalIndex(prefs.scanIntervalMs))
        binding.spinnerCapture.setSelection(prefs.captureMode.coerceIn(0, 2))
        binding.spinnerTheme.setSelection(prefs.themeMode.coerceIn(0, 2))

        val spinnerListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (!uiReady) return
                when (parent?.id) {
                    R.id.spinnerScan -> prefs.scanIntervalMs = scanIntervals[position]
                    R.id.spinnerCapture -> prefs.captureMode = position
                    R.id.spinnerTheme -> {
                        if (prefs.themeMode != position) {
                            prefs.themeMode = position
                            applyTheme()
                            recreate()
                        }
                    }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        binding.spinnerScan.onItemSelectedListener = spinnerListener
        binding.spinnerCapture.onItemSelectedListener = spinnerListener
        binding.spinnerTheme.onItemSelectedListener = spinnerListener

        binding.switchAutoTap.isEnabled = true
    }

    private fun refreshPermissions() {
        setPermission(binding.rowOverlay.permStatus, Settings.canDrawOverlays(this))
        val accessibilityOk = isAccessibilityEnabled()
        setPermission(binding.rowAccessibility.permStatus, accessibilityOk)
        binding.textSetupHint.visibility = if (accessibilityOk) View.GONE else View.VISIBLE
        val notificationsOk = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        setPermission(binding.rowNotifications.permStatus, notificationsOk)
        setPermission(binding.rowCapture.permStatus, ScreenCaptureManager.isCapturing)
        // Automatisch starten, sobald Bildschirmzugriff aktiv ist (auch ohne Bildschirmaufnahme)
        val allReady = isAccessibilityEnabled() && notificationsOk
        if (allReady && !AssistantController.state.running) {
            AssistantController.start()
            if (Settings.canDrawOverlays(this)) FloatingAssistantService.start(this)
        }
        // Bildschirmaufnahme einmalig pro Sitzung anfragen (nach Ablehnung nicht erneut aufdrängen)
        if (!capturePromptShown && Settings.canDrawOverlays(this) &&
            isAccessibilityEnabled() && !ScreenCaptureManager.isCapturing
        ) {
            capturePromptShown = true
            startActivity(Intent(this, CapturePermissionActivity::class.java))
        }
    }

    private fun setPermission(view: android.widget.TextView, ok: Boolean) {
        view.setText(if (ok) R.string.perm_ok else R.string.perm_missing)
        view.setTextColor(ContextCompat.getColor(this, if (ok) R.color.ok_green else R.color.warn_orange))
    }

    private fun isAccessibilityEnabled(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED) ?: return false
        if (enabled != "1") return false
        val services = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?: return false
        return services.split(':').any {
            it.contains(packageName) && it.contains(QuizAccessibilityService::class.java.name)
        }
    }

    private fun renderState(state: AssistantState) {
        binding.textStatus.setText(if (state.running) R.string.state_running else R.string.state_idle)
        val detected = if (state.kahootDetected) "Kahoot erkannt" else "Kein Kahoot erkannt"
        binding.textDetection.text = getString(R.string.label_detection) + ": " + detected +
            " · " + state.detectionStatus
        binding.textQuestion.text = state.question.ifBlank { getString(R.string.no_question) }
        binding.textOptions.text = state.options.joinToString("\n").ifBlank { "-" }

        val result = state.result
        binding.textAnswer.text = getString(R.string.label_answer) + ": " +
            (result?.answer ?: "Keine belastbare Lösung")
        binding.textConfidence.text = getString(R.string.label_confidence) + ": " +
            ((result?.confidence ?: 0f) * 100).toInt() + " %"
        binding.textEngine.text = getString(R.string.label_engine) + ": " + (result?.engine ?: "-")
        binding.textMeta.text = getString(R.string.label_latency) + ": " + state.latencyMs + " ms · " +
            getString(R.string.label_recognition) + ": " + state.recognitionMs + " ms " +
            "(OCR " + state.ocrMs + " ms) · " +
            getString(R.string.label_memory) + ": " + state.memoryMb + " MB · " +
            getString(R.string.label_source) + ": " + state.source +
            " · #" + state.sequence + " · " + state.scanCount
    }

    private fun renderLog(events: List<ScanEvent>) {
        val format = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        binding.textLog.text = events.take(14).joinToString("\n") {
            "${format.format(Date(it.timestampMs))} · ${it.level} · ${it.message}"
        }.ifBlank { getString(R.string.empty_log) }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_NOTIFICATIONS) refreshPermissions()
    }

    companion object {
        private const val REQ_NOTIFICATIONS = 2001
        private val scanIntervals = intArrayOf(250, 400, 700)

        private fun scanIntervalIndex(value: Int): Int = when (value) {
            250 -> 0
            700 -> 2
            else -> 1
        }
    }
}
