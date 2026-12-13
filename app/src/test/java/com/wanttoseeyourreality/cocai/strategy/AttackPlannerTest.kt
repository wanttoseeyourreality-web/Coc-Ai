package com.wanttoseeyourreality.cocai.strategy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AttackPlannerTest {
    private val planner = AttackPlanner()

    @Test
    fun missingVisionEvidenceProducesLowConfidenceHybridPlan() {
        val plan = planner.createPlan(BaseAssessment(null, null, null, null, null))
        assertEquals(AttackStyle.HYBRID, plan.style)
        assertTrue(plan.confidence < 0.5f)
        assertTrue(plan.cautions.isNotEmpty())
    }

    @Test
    fun severalDetectedAirDefensesSuggestGroundReview() {
        val plan = planner.createPlan(BaseAssessment(15, 4, true, true, 2))
        assertEquals(AttackStyle.GROUND, plan.style)
        assertTrue(plan.confidence > 0.8f)
        assertTrue(plan.cautions.any { it.contains("Inferno") })
    }

    @Test
    fun explicitPlayerStyleTakesPriority() {
        val plan = planner.createPlan(BaseAssessment(19, 4, false, true, 2, preferredStyle = AttackStyle.AIR))
        assertEquals(AttackStyle.AIR, plan.style)
    }

    @Test
    fun planContainsReviewPhasesInOrder() {
        val plan = planner.createPlan(BaseAssessment(10, 2, false, false, 0))
        assertEquals(
            listOf(AttackPhase.ENTRY_REVIEW, AttackPhase.FUNNEL_REVIEW,
                AttackPhase.MAIN_FORCE_REVIEW, AttackPhase.SUPPORT_REVIEW,
                AttackPhase.CLEANUP_REVIEW),
            plan.phases
        )
    }
}
