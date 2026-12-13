package com.wanttoseeyourreality.cocai.vision

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

data class RecognizedLoot(
    val gold: Long? = null,
    val elixir: Long? = null,
    val darkElixir: Long? = null,
    val sourceLines: List<String> = emptyList()
)

/**
 * On-device OCR adapter. Parsing is intentionally conservative: values are returned
 * only when a resource label and a nearby number appear in the same OCR line.
 */
class LootTextRecognizer {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    fun recognize(
        context: Context,
        imageUri: Uri,
        onComplete: (Result<RecognizedLoot>) -> Unit
    ) {
        val input = try {
            InputImage.fromFilePath(context, imageUri)
        } catch (error: Exception) {
            onComplete(Result.failure(error))
            return
        }

        recognizer.process(input)
            .addOnSuccessListener { visionText ->
                val lines = visionText.textBlocks.flatMap { block ->
                    block.lines.map { it.text }
                }
                onComplete(Result.success(LootValueParser.parse(lines)))
            }
            .addOnFailureListener { error ->
                onComplete(Result.failure(error))
            }
    }

    fun close() {
        recognizer.close()
    }
}

object LootValueParser {
    private val numberPattern = Regex("[0-9][0-9, .]*")

    fun parse(lines: List<String>): RecognizedLoot {
        var gold: Long? = null
        var elixir: Long? = null
        var darkElixir: Long? = null

        lines.forEach { line ->
            val normalized = line.lowercase()
            val value = numberPattern.find(line)?.value
                ?.replace(",", "")
                ?.replace(" ", "")
                ?.replace(".", "")
                ?.toLongOrNull()

            if (value != null) {
                when {
                    "dark elixir" in normalized || "darkelixir" in normalized -> darkElixir = value
                    "elixir" in normalized -> elixir = value
                    "gold" in normalized -> gold = value
                }
            }
        }

        return RecognizedLoot(
            gold = gold,
            elixir = elixir,
            darkElixir = darkElixir,
            sourceLines = lines
        )
    }
}
