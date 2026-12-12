/*
 Calculates how weather and elapsed time affect the plant,
 and applies watering and growth rewards.
 */

package com.griffith.androidproject_3144757.model

import com.griffith.androidproject_3144757.pages.Weather
import com.griffith.androidproject_3144757.pages.WeatherCondition
import kotlin.math.min

object PlantCare {
    fun advance(state: PlantState, weather: Weather?, now: Long): PlantState {
        require(now >= 0L)
        if (now <= state.lastUpdatedEpochMillis) return state
        // Limit catch-up to one day and simulate it in small steps as conditions change.
        var remaining = min(now - state.lastUpdatedEpochMillis, 24 * 3_600_000L)
        var stepStart = now - remaining
        val speakerStart = state.toolUsedAt["speaker"]
        var moisture = state.soilMoisturePercent
        var health = state.healthPercent
        var growthXp = state.growthXp
        var leafCount = state.leafCount
        var leafGrowth = state.leafGrowthPercent
        var leafDecay = state.leafDecayMillis
        var happiness = state.happinessPercent
        while (remaining > 0L) {
            val step = min(remaining, 60_000L)
            val hours = step / 3_600_000f
            if (moisture > 35f && health >= 20f) {
                val healthMultiplier = 1f + (health - 50f) / 100f
                val happinessMultiplier = 1f + (happiness - 50f) / 100f
                val moistureMultiplier = if (moisture > 90f) 0.6f else 1f
                val oldXp = growthXp
                growthXp = (growthXp + hours * (100f / 24f) * healthMultiplier * happinessMultiplier *
                    moistureMultiplier * (1f + leafCount * 0.1f)).coerceAtMost(PlantGrowth.maxXp)
                leafDecay = 0L
                // Attribute each portion of growth to the stage in which it was earned.
                var cursor = oldXp
                while (cursor < growthXp) {
                    val stage = PlantGrowth.stage(cursor)
                    val stageEnd = PlantGrowth.startXp(stage) + PlantGrowth.xpForStage(stage)
                    val end = min(growthXp, stageEnd)
                    val capacity = PlantGrowth.maxLeaves(stage)
                    if (leafCount < capacity) {
                        leafGrowth += (end - cursor) / PlantGrowth.xpForStage(stage) * 100f
                        while (leafGrowth >= 10f && leafCount < capacity) {
                            leafCount++
                            leafGrowth -= 10f
                        }
                    }
                    if (leafCount >= capacity) leafGrowth = 0f
                    cursor = end
                }
            } else {
                val stageFloor = PlantGrowth.startXp(PlantGrowth.stage(growthXp))
                growthXp = (growthXp - hours * (100f / 24f)).coerceAtLeast(stageFloor)
                if (leafCount > 0) {
                    leafDecay += step
                    while (leafDecay >= 5 * 3_600_000L && leafCount > 0) {
                        leafCount--
                        leafDecay -= 5 * 3_600_000L
                    }
                    if (leafCount == 0) leafDecay = 0L
                } else {
                    leafDecay = 0L
                }
            }
            val temperature = weather?.temperatureCelsius ?: 18.0
            val drying = (if (weather?.isDay == true) 2f else 1f) +
                ((temperature - 20.0).coerceAtLeast(0.0) * 0.1).toFloat()
            val rain = when (weather?.condition) {
                WeatherCondition.RAIN, WeatherCondition.THUNDERSTORM -> 5f
                WeatherCondition.DRIZZLE, WeatherCondition.FREEZING_RAIN -> 2f
                else -> 0f
            }
            moisture = (moisture + (rain - drying) * hours).coerceIn(0f, 100f)
            val comfortable = moisture in 30f..80f && temperature in 5.0..35.0
            health = (health + (if (comfortable) 2f else -1f) * hours).coerceIn(0f, 100f)
            happiness = (happiness + (if (comfortable && health >= 50f) 1f else -0.5f) * hours)
                .coerceIn(0f, 100f)
            if (speakerStart != null) {
                val overlap = (min(stepStart + step, speakerStart + 3 * 3_600_000L) - maxOf(stepStart, speakerStart)).coerceAtLeast(0L)
                happiness = (happiness + 20f * overlap / (3 * 3_600_000L)).coerceAtMost(100f)
            }
            stepStart += step
            remaining -= step
        }
        // Reward each stage only once, even if growth later decreases.
        val newStage = PlantGrowth.stage(growthXp)
        val rewardedStage = maxOf(state.highestRewardedStage, newStage)
        val earnedLeaves = (rewardedStage - state.highestRewardedStage) * 30
        return state.copy(
            suns = (state.suns.toLong() + earnedLeaves).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
            highestRewardedStage = rewardedStage,
            soilMoisturePercent = moisture,
            healthPercent = health,
            growthXp = growthXp,
            leafCount = leafCount,
            leafGrowthPercent = leafGrowth,
            leafDecayMillis = leafDecay,
            lastUpdatedEpochMillis = now,
            happinessPercent = happiness
        )
    }

    fun water(state: PlantState): PlantState =
        state.copy(soilMoisturePercent = (state.soilMoisturePercent + 20f).coerceAtMost(100f))

    fun useConsumable(state: PlantState, itemId: String): PlantState {
        require(itemId == "water" || itemId == "fertilizer")
        val count = state.inventory[itemId] ?: 0
        require(count > 0) { "Item is not owned" }
        val consumed = state.copy(inventory = state.inventory + (itemId to count - 1))
        return when (itemId) {
            "water" -> consumed.copy(soilMoisturePercent = (consumed.soilMoisturePercent + 40f).coerceAtMost(100f))
            else -> consumed.copy(healthPercent = (consumed.healthPercent + 40f).coerceAtMost(100f))
        }
    }
}
