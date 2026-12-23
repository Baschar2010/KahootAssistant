package de.quizassistent.kahoot.recognition

import android.content.Context
import android.graphics.Bitmap
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import de.quizassistent.kahoot.core.Bounds
import de.quizassistent.kahoot.core.OcrLine
import java.util.concurrent.TimeUnit

/** On-Device-OCR (ML Kit, Latin Script, gebündelt). Kein Netzwerk, kein API-Key. */
class OcrEngine(context: Context) {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    /** Liefert Zeilen mit Bounding-Boxen. Die Boxen stammen direkt aus ML Kit. */
    fun recognizeLines(bitmap: Bitmap, timeoutMs: Long = 3_000L): List<OcrLine> = try {
        val task = recognizer.process(InputImage.fromBitmap(bitmap, 0))
        val result = Tasks.await(task, timeoutMs, TimeUnit.MILLISECONDS)
        result.textBlocks.flatMap { block ->
            block.lines.map { line ->
                val box = line.boundingBox
                val bounds = box?.let {
                    Bounds(it.left, it.top, it.right, it.bottom)
                }
                OcrLine(line.text.trim(), bounds)
            }
        }.filter { it.text.isNotBlank() }
    } catch (e: Exception) {
        emptyList()
    }

    /** Kompatible Kurzform ohne Positionen. */
    fun recognize(bitmap: Bitmap, timeoutMs: Long = 3_000L): List<String> =
        recognizeLines(bitmap, timeoutMs).map { it.text }

    fun close() = recognizer.close()
}
