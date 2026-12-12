package com.griffith.androidproject_3144757

import com.griffith.androidproject_3144757.model.PlantCare
import com.griffith.androidproject_3144757.model.PlantGrowth
import com.griffith.androidproject_3144757.model.PlantState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlantLeafTest {
    private val hour = 3_600_000L
    private fun plant(stage: Int = 5, leaves: Int = 0) = PlantState(
        growthXp = PlantGrowth.startXp(stage),
        leafCount = leaves,
        lastUpdatedEpochMillis = 0L
    )

    @Test fun stageCapacitiesMatchArtwork() {
        assertEquals(0, PlantGrowth.maxLeaves(4))
        assertEquals(3, PlantGrowth.maxLeaves(5))
        assertEquals(3, PlantGrowth.maxLeaves(13))
        assertEquals(5, PlantGrowth.maxLeaves(14))
    }

    @Test fun growthEarnsLeavesAndRespectsCapacity() {
        val result = PlantCare.advance(plant().copy(leafGrowthPercent = 9.9f), null, hour)
        assertTrue(result.leafCount >= 1)
        val capped = PlantCare.advance(plant(leaves = 3), null, hour)
        assertEquals(3, capped.leafCount)
        assertEquals(0f, capped.leafGrowthPercent, 0f)
    }

    @Test fun leavesIncreaseGrowthRate() {
        val noLeaves = PlantCare.advance(plant(), null, 60_000L)
        val twoLeaves = PlantCare.advance(plant(leaves = 2), null, 60_000L)
        val base = noLeaves.growthXp - plant().growthXp
        val boosted = twoLeaves.growthXp - plant().growthXp
        assertEquals(base * 1.2f, boosted, 0.001f)
    }

    @Test fun decayPersistsAcrossUpdatesAndWorksAtStageFloor() {
        val dry = plant(leaves = 3).copy(soilMoisturePercent = 0f)
        val first = PlantCare.advance(dry, null, 4 * hour)
        assertEquals(3, first.leafCount)
        val second = PlantCare.advance(first, null, 10 * hour)
        assertEquals(1, second.leafCount)
        assertEquals(PlantGrowth.startXp(5), second.growthXp, 0f)
    }

    @Test fun recoveryResetsDecayTimer() {
        val dry = plant(leaves = 2).copy(soilMoisturePercent = 0f)
        val first = PlantCare.advance(dry, null, 4 * hour)
        val recovered = PlantCare.advance(first.copy(soilMoisturePercent = 60f), null, 4 * hour + 60_000L)
        val dryAgain = PlantCare.advance(recovered.copy(soilMoisturePercent = 0f), null, 8 * hour + 60_000L)
        assertEquals(2, dryAgain.leafCount)
    }

    @Test fun stageBoundaryDoesNotCreditLeaflessStageGrowth() {
        val almostFive = plant(stage = 4).copy(growthXp = PlantGrowth.startXp(5) - 0.01f)
        val result = PlantCare.advance(almostFive, null, 60_000L)
        assertEquals(0, result.leafCount)
        assertTrue(result.leafGrowthPercent > 0f)
        assertTrue(result.leafGrowthPercent < 1f)
    }
}
