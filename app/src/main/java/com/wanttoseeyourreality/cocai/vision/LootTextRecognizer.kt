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

/** On-device OCR adapter. OCR output is parsed separately for easy unit testing. */
class LootTextRecognizer {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    fun recognize(
        context: Context,
        imageUri: Uri,
        onComplete: (Result<RecognizedLoot>) -> Unit
    ) {
        val bitmap = try {
            ImagePreprocessor.decodeForAnalysis(context, imageUri, maxDimension = 1920)
        } catch (error: Exception) {
            onComplete(Result.failure(error))
            return
        }

        try {
            val input = InputImage.fromBitmap(bitmap, 0)
            recognizer.process(input)
                .addOnCompleteListener { task ->
                    try {
                        if (task.isSuccessful) {
                            val lines = task.result.textBlocks.flatMap { block ->
                                block.lines.map { it.text }
                            }
                            onComplete(Result.success(LootValueParser.parse(lines)))
                        } else {
                            onComplete(Result.failure(
                                task.exception ?: IllegalStateException("Text recognition failed")
                            ))
                        }
                    } finally {
                        if (!bitmap.isRecycled) bitmap.recycle()
                    }
                }
        } catch (error: Exception) {
            if (!bitmap.isRecycled) bitmap.recycle()
            onComplete(Result.failure(error))
        }
    }

    fun close() {
        recognizer.close()
    }
}

object LootValueParser {
    private val numberPattern = Regex("""\d[\d,.\s]*\s*[KMB]?""", RegexOption.IGNORE_CASE)
    private val numberOnlyPattern = Regex("""^\s*\d[\d,.\s]*\s*[KMB]?\s*$""", RegexOption.IGNORE_CASE)

    fun parse(lines: List<String>): RecognizedLoot {
        var gold: Long? = null
        var elixir: Long? = null
        var darkElixir: Long? = null

        lines.forEachIndexed { index, line ->
            val resource = resourceIn(line) ?: return@forEachIndexed
            val sameLineValue = numberPattern.find(line.substringAfterResource(resource, line))
                ?.value
            val nextLineValue = if (sameLineValue == null) lines.getOrNull(index + 1)
                ?.takeIf { numberOnlyPattern.matches(it) } else null
            val value = (sameLineValue ?: nextLineValue)?.let(::parseNumber) ?: return@forEachIndexed

            when (resource) {
                Resource.GOLD -> gold = value
                Resource.ELIXIR -> elixir = value
                Resource.DARK_ELIXIR -> darkElixir = value
            }
        }

        return RecognizedLoot(gold, elixir, darkElixir, lines)
    }

    private fun resourceIn(line: String): Resource? {
        val normalized = line.lowercase().replace(Regex("\\s+"), " ")
        return when {
            "dark elixir" in normalized || "darkelixir" in normalized -> Resource.DARK_ELIXIR
            Regex("""\belixir\b""").containsMatchIn(normalized) -> Resource.ELIXIR
            Regex("""\bgold\b""").containsMatchIn(normalized) -> Resource.GOLD
            else -> null
        }
    }

    private fun String.substringAfterResource(resource: Resource, fallback: String): String {
        val label = when (resource) {
            Resource.GOLD -> Regex("""gold""", RegexOption.IGNORE_CASE)
            Resource.ELIXIR -> Regex("""elixir""", RegexOption.IGNORE_CASE)
            Resource.DARK_ELIXIR -> Regex("""dark\s*elixir""", RegexOption.IGNORE_CASE)
        }
        val match = label.find(this) ?: return fallback
        return this.substring(match.range.last + 1)
    }

    private fun parseNumber(raw: String): Long? {
        val cleaned = raw.trim().replace(",", "").replace(" ", "").uppercase()
        val suffix = cleaned.lastOrNull()?.takeIf { it in "KMB" }
        val numeric = if (suffix == null) cleaned else cleaned.dropLast(1)
        val amount = numeric.toDoubleOrNull() ?: return null
        val multiplier = when (suffix) {
            'K' -> 1_000.0
            'M' -> 1_000_000.0
            'B' -> 1_000_000_000.0
            else -> 1.0
        }
        return (amount * multiplier).toLong().takeIf { it >= 0L }
    }

    private enum class Resource { GOLD, ELIXIR, DARK_ELIXIR }
}
