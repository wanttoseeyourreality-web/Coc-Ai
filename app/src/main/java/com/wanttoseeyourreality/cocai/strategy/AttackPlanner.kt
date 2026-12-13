package com.wanttoseeyourreality.cocai.strategy

enum class BaseSide { NORTH, EAST, SOUTH, WEST, UNKNOWN }
enum class AttackStyle { AIR, GROUND, HYBRID }
enum class AttackPhase { ENTRY_REVIEW, FUNNEL_REVIEW, MAIN_FORCE_REVIEW, SUPPORT_REVIEW, CLEANUP_REVIEW }

/** Nullable fields mean the vision pipeline has not confidently identified that feature. */
data class BaseAssessment(
    val townHallLevel: Int?,
    val airDefenseCount: Int?,
    val multiInfernoDetected: Boolean?,
    val eagleArtilleryDetected: Boolean?,
    val scattershotCount: Int?,
    val suggestedEntrySide: BaseSide = BaseSide.UNKNOWN,
    val preferredStyle: AttackStyle? = null
)

data class AttackPlan(
    val style: AttackStyle,
    val confidence: Float,
    val entrySide: BaseSide,
    val phases: List<AttackPhase>,
    val cautions: List<String>,
    val rationale: String
)

/**
 * Creates a reviewable strategy outline from detected base features.
 * This module never interacts with the game or deploys troops.
 */
class AttackPlanner {
    fun createPlan(base: BaseAssessment): AttackPlan {
        val cautions = mutableListOf<String>()
        if (base.townHallLevel == null || base.townHallLevel !in 1..19) {
            cautions += "Town Hall level is unconfirmed; verify it before choosing an army."
        }
        if (base.airDefenseCount == null) {
            cautions += "Air-defense count is unknown; inspect the base before committing to an air attack."
        }
        if (base.multiInfernoDetected == true) {
            cautions += "Multiple-target Inferno coverage detected; review spell and support timing."
        }
        if (base.eagleArtilleryDetected == true) {
            cautions += "Eagle Artillery detected; account for its coverage in the entry plan."
        }
        if (base.scattershotCount == null && (base.townHallLevel ?: 0) >= 13) {
            cautions += "Scattershot detection is unconfirmed."
        }

        val style = base.preferredStyle ?: when {
            base.airDefenseCount == null -> AttackStyle.HYBRID
            base.airDefenseCount <= 1 -> AttackStyle.AIR
            else -> AttackStyle.GROUND
        }
        val evidenceScore = listOf(
            base.townHallLevel != null && base.townHallLevel in 1..19,
            base.airDefenseCount != null,
            base.multiInfernoDetected != null,
            base.eagleArtilleryDetected != null,
            base.scattershotCount != null
        ).count { it } / 5f
        val confidence = (0.25f + evidenceScore * 0.65f).coerceIn(0.25f, 0.90f)
        val rationale = when {
            base.preferredStyle != null -> "Uses the player's selected attack style; verify detected threats before battle."
            base.airDefenseCount == null -> "Insufficient air-defense evidence; a hybrid review is suggested until the base is checked."
            base.airDefenseCount <= 1 -> "Few air defenses were identified; an air-oriented plan may be worth reviewing."
            else -> "Several air defenses were identified; a ground-oriented plan may be worth reviewing."
        }
        return AttackPlan(
            style = style,
            confidence = confidence,
            entrySide = base.suggestedEntrySide,
            phases = listOf(
                AttackPhase.ENTRY_REVIEW,
                AttackPhase.FUNNEL_REVIEW,
                AttackPhase.MAIN_FORCE_REVIEW,
                AttackPhase.SUPPORT_REVIEW,
                AttackPhase.CLEANUP_REVIEW
            ),
            cautions = cautions,
            rationale = rationale
        )
    }
}
