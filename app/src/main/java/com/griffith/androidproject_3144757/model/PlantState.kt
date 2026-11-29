package com.griffith.androidproject_3144757.model

data class PlantState(
    val soilMoisturePercent: Float = 60f,
    val healthPercent: Float = 100f,
    val lastUpdatedEpochMillis: Long = System.currentTimeMillis(),
    val happinessPercent: Float = 80f,
    val suns: Int = 50,
    val inventory: Map<String, Int> = emptyMap(),
    val growthXp: Float = 0f,
    val highestRewardedStage: Int = PlantGrowth.stage(growthXp)
) {
    val growthProgressPercent: Float get() = PlantGrowth.progress(growthXp)
    val growthStage: Int get() = PlantGrowth.stage(growthXp)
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
        require(suns >= 0) {
            "Sun balance cannot be negative"
        }
        require(inventory.values.all { it >= 0 }) {
            "Inventory quantities cannot be negative"
        }
    }
}
