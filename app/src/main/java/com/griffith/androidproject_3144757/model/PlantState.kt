/*
 Represents a snapshot of the plant, its inventory
 and balance, with validation for stored values.
 */
package com.griffith.androidproject_3144757.model

const val STARTING_LEAVES = 1_000

data class PlantState(
    val soilMoisturePercent: Float = 60f,
    val healthPercent: Float = 100f,
    val lastUpdatedEpochMillis: Long = System.currentTimeMillis(),
    val happinessPercent: Float = 80f,
    val suns: Int = STARTING_LEAVES,
    val inventory: Map<String, Int> = emptyMap(),
    val toolUsedAt: Map<String, Long> = emptyMap(),
    val growthXp: Float = 0f,
    val highestRewardedStage: Int = PlantGrowth.stage(growthXp),
    val leafCount: Int = 0,
    val leafGrowthPercent: Float = 0f,
    val leafDecayMillis: Long = 0L
) {
    val growthProgressPercent: Float get() = PlantGrowth.progress(growthXp)
    val growthStage: Int get() = PlantGrowth.stage(growthXp)
    // Reject invalid values before they can be used or persisted.
    init {
        require(soilMoisturePercent in 0f..100f) {
            "Soil moisture must be between 0 and 100 percent"
        }
        require(healthPercent in 0f..100f) {
            "Health must be between 0 and 100 percent"
        }
        require(growthXp in 0f..PlantGrowth.maxXp) {
            "Growth XP must be within the supported range"
        }
        require(happinessPercent in 0f..100f) {
            "Happiness must be between 0 and 100 percent"
        }
        require(lastUpdatedEpochMillis >= 0L) {
            "Last update time must be a nonnegative epoch timestamp in milliseconds"
        }
        require(highestRewardedStage in growthStage..PlantGrowth.MAX_STAGE) {
            "Highest rewarded stage must include the current stage"
        }
        require(leafCount in 0..PlantGrowth.maxLeaves(growthStage)) {
            "Leaf count must fit the current stage"
        }
        require(leafGrowthPercent >= 0f && leafGrowthPercent < 10f) {
            "Leaf growth progress must be below 10 percent"
        }
        require(leafDecayMillis in 0 until 5 * 3_600_000L) {
            "Leaf decay time must be below five hours"
        }
        require(suns >= 0) {
            "Sun balance cannot be negative"
        }
        require(inventory.values.all { it >= 0 }) {
            "Inventory quantities cannot be negative"
        }
    }
}
