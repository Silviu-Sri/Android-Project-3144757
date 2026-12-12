package com.griffith.androidproject_3144757

/** Stage images are indexed by their actual leaf count. */
internal fun plantImageFor(stage: Int, leaves: Int): Int {
    val images = arrayOf(
        intArrayOf(R.drawable.plant_stage_1),
        intArrayOf(R.drawable.plant_stage_2),
        intArrayOf(R.drawable.plant_stage_3),
        intArrayOf(R.drawable.plant_stage_4),
        intArrayOf(R.drawable.plant_stage_5_0, R.drawable.plant_stage_5_1, R.drawable.plant_stage_5_2, R.drawable.plant_stage_5_3),
        intArrayOf(R.drawable.plant_stage_6_0, R.drawable.plant_stage_6_1, R.drawable.plant_stage_6_2, R.drawable.plant_stage_6_3),
        intArrayOf(R.drawable.plant_stage_7_0, R.drawable.plant_stage_7_1, R.drawable.plant_stage_7_2, R.drawable.plant_stage_7_3),
        intArrayOf(R.drawable.plant_stage_8_0, R.drawable.plant_stage_8_1, R.drawable.plant_stage_8_2, R.drawable.plant_stage_8_3),
        intArrayOf(R.drawable.plant_stage_9_0, R.drawable.plant_stage_9_1, R.drawable.plant_stage_9_2, R.drawable.plant_stage_9_3),
        intArrayOf(R.drawable.plant_stage_10_0, R.drawable.plant_stage_10_1, R.drawable.plant_stage_10_2, R.drawable.plant_stage_10_3),
        intArrayOf(R.drawable.plant_stage_11_0, R.drawable.plant_stage_11_1, R.drawable.plant_stage_11_2, R.drawable.plant_stage_11_3),
        intArrayOf(R.drawable.plant_stage_12_0, R.drawable.plant_stage_12_1, R.drawable.plant_stage_12_2, R.drawable.plant_stage_12_3),
        intArrayOf(R.drawable.plant_stage_13_0, R.drawable.plant_stage_13_1, R.drawable.plant_stage_13_2, R.drawable.plant_stage_13_3),
        intArrayOf(R.drawable.plant_stage_14_0, R.drawable.plant_stage_14_1, R.drawable.plant_stage_14_2, R.drawable.plant_stage_14_3, R.drawable.plant_stage_14_4, R.drawable.plant_stage_14_5),
        intArrayOf(R.drawable.plant_stage_15_0, R.drawable.plant_stage_15_1, R.drawable.plant_stage_15_2, R.drawable.plant_stage_15_3, R.drawable.plant_stage_15_4, R.drawable.plant_stage_15_5)
    )
    val stageImages = images[(stage - 1).coerceIn(images.indices)]
    return stageImages[leaves.coerceIn(stageImages.indices)]
}
