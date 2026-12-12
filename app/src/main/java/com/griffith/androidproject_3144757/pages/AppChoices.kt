/*
 Holds shared language choices and the tool
 catalogue used by the shop and inventory.
 */
package com.griffith.androidproject_3144757.pages

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.griffith.androidproject_3144757.R

internal val supportedLanguages = listOf(
    "en" to "English",
    "ro" to "Română",
    "de" to "Deutsch",
    "es" to "Español",
    "fr" to "Français",
    "pt" to "Português"
)

internal data class ToolItem(
    val id: String,
    @param:DrawableRes val image: Int,
    @param:StringRes val name: Int,
    val price: Int,
    @param:StringRes val effect: Int? = null
)

// Keep prices, images and effects together so shop and inventory stay consistent.
internal val toolItems = listOf(
    ToolItem("trowel", R.drawable.tool_01_trowel, R.string.item_trowel, 20, R.string.tool_use_health),
    ToolItem("watering_can", R.drawable.tool_03_watering_can, R.string.item_watering_can, 35, R.string.tool_use_moisture),
    ToolItem("scissors", R.drawable.tool_02_scissors, R.string.item_scissors, 10, R.string.tool_use_scissors),
    ToolItem("speaker", R.drawable.tool_04_speaker_on, R.string.item_speaker, 50, R.string.tool_use_happiness),
    ToolItem("fertilizer", R.drawable.tool_05_fertilizer, R.string.item_fertilizer, 50, R.string.tool_use_fertilizer),
    ToolItem("water", R.drawable.tool_06_water2, R.string.item_water, 50, R.string.tool_use_water)
)
