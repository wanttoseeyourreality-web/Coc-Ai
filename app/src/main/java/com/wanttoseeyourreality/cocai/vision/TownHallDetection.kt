package com.wanttoseeyourreality.cocai.vision

import android.graphics.Bitmap

data class TownHallProfile(
    val level: Int,
    val displayName: String
)

data class TownHallPrediction(
    val level: Int?,
    val confidence: Float?,
    val isModelAvailable: Boolean,
    val message: String
)

object TownHallProfiles {
    val all: List<TownHallProfile> = (1..19).map { level ->
        TownHallProfile(level, "Town Hall $level")
    }

    fun get(level: Int): TownHallProfile? = all.firstOrNull { it.level == level }
}

/**
 * Contract for a future evaluated on-device model (for example LiteRT).
 * The initial implementation deliberately reports "model unavailable" rather
 * than guessing a Town Hall level from pixels.
 */
interface TownHallDetector {
    fun detect(bitmap: Bitmap): TownHallPrediction
}

class UnavailableTownHallDetector : TownHallDetector {
    override fun detect(bitmap: Bitmap) = TownHallPrediction(
        level = null,
        confidence = null,
        isModelAvailable = false,
        message = "Town Hall model is not installed. Please select the level manually."
    )
}
