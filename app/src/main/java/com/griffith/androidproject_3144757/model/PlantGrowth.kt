/*
 Defines the XP needed for each growth stage and converts
 total XP into a stage and progress percentage.
 */
package com.griffith.androidproject_3144757.model

object PlantGrowth {
    const val MAX_STAGE = 15

    fun maxLeaves(stage: Int): Int = when (stage.coerceIn(1, MAX_STAGE)) {
        in 1..4 -> 0
        in 5..13 -> 3
        else -> 5
    }

    fun xpForStage(stage: Int): Float = when (stage.coerceIn(1, MAX_STAGE)) {
        in 1..5 -> 100f
        in 6..10 -> 200f
        else -> 500f
    }

    // Stages use cumulative XP; earlier stages must be completed first.
    fun startXp(stage: Int): Float =
        (1 until stage.coerceIn(1, MAX_STAGE)).sumOf { xpForStage(it).toDouble() }.toFloat()

    val maxXp: Float = startXp(MAX_STAGE) + xpForStage(MAX_STAGE)

    fun stage(totalXp: Float): Int {
        val xp = totalXp.coerceIn(0f, maxXp)
        return (MAX_STAGE downTo 1).first { xp >= startXp(it) }
    }

    fun progress(totalXp: Float): Float {
        val stage = stage(totalXp)
        return ((totalXp - startXp(stage)) / xpForStage(stage) * 100f).coerceIn(0f, 100f)
    }
}
