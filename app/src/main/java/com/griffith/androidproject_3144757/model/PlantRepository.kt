/*
 Loads and saves plant progress, and serializes
 updates, purchases and tool use.
 */
package com.griffith.androidproject_3144757.model

import android.content.Context
import com.griffith.androidproject_3144757.pages.Weather
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException

fun toolCooldownRemaining(itemId: String, lastUsed: Long?, now: Long): Long {
    if (lastUsed == null) return 0L
    val cooldown = if (itemId == "speaker") 24 * 3_600_000L else 3 * 3_600_000L
    return (cooldown - (now - lastUsed).coerceAtLeast(0L)).coerceAtLeast(0L)
}

class ToolCooldownException(val remainingMillis: Long) : Exception()

class PlantRepository(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("plant", Context.MODE_PRIVATE)
    // Keep read-modify-write operations from overwriting each other.
    private val mutex = Mutex()

    suspend fun update(weather: Weather?, now: Long = System.currentTimeMillis()): PlantState =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val saved = load(now)
                val updated = PlantCare.advance(saved, weather, now)
                save(updated)
                updated
            }
        }

    suspend fun read(): PlantState = withContext(Dispatchers.IO) {
        mutex.withLock { load(System.currentTimeMillis()) }
    }

    suspend fun setStage(stage: Int): PlantState = withContext(Dispatchers.IO) {
        require(stage in 1..PlantGrowth.MAX_STAGE)
        mutex.withLock {
            val current = load(System.currentTimeMillis())
            val updated = current.copy(growthXp = PlantGrowth.startXp(stage), highestRewardedStage = maxOf(current.highestRewardedStage, stage))
            save(updated)
            updated
        }
    }

    suspend fun useTool(itemId: String, weather: Weather?, now: Long = System.currentTimeMillis()): PlantState =
        withContext(Dispatchers.IO) {
            require(itemId in setOf("trowel", "watering_can", "speaker", "scissors"))
            mutex.withLock {
                val current = load(now)
                require((current.inventory[itemId] ?: 0) > 0) { "Tool is not owned" }
                val remaining = toolCooldownRemaining(itemId, current.toolUsedAt[itemId], now)
                if (remaining > 0) throw ToolCooldownException(remaining)
                val advanced = PlantCare.advance(current, weather, now)
                val updated = when (itemId) {
                    "trowel" -> advanced.copy(healthPercent = (advanced.healthPercent + 20f).coerceAtMost(100f))
                    "watering_can" -> PlantCare.water(advanced)
                    "speaker" -> advanced
                    else -> advanced
                }
                val recorded = updated.copy(toolUsedAt = updated.toolUsedAt + (itemId to now))
                save(recorded)
                recorded
            }
        }

    suspend fun updateSuns(suns: Int): PlantState = withContext(Dispatchers.IO) {
        mutex.withLock {
            val current = load(System.currentTimeMillis())
            val updated = current.copy(suns = suns)
            save(updated)
            updated
        }
    }

    suspend fun buyItem(itemId: String, cost: Int): PlantState = withContext(Dispatchers.IO) {
        require(cost >= 0 && itemId.isNotBlank())
        mutex.withLock {
            val current = load(System.currentTimeMillis())
            if (current.suns < cost || (current.inventory[itemId] ?: 0) > 0) return@withLock current
            val updated = current.copy(
                suns = current.suns - cost,
                inventory = current.inventory + (itemId to 1)
            )
            save(updated)
            updated
        }
    }

    private fun load(now: Long): PlantState {
        if (!preferences.contains("updated")) return PlantState(lastUpdatedEpochMillis = now)
        return try {
            val growthXp = preferences.getFloat("growth_xp", preferences.getFloat("growth", 0f)).coerceIn(0f, PlantGrowth.maxXp)
            val currentStage = PlantGrowth.stage(growthXp)
            PlantState(
                soilMoisturePercent = preferences.getFloat("moisture", 60f),
                healthPercent = preferences.getFloat("health", 100f),
                lastUpdatedEpochMillis = preferences.getLong("updated", now),
                happinessPercent = preferences.getFloat("happiness", 80f),
                suns = preferences.getInt("suns", STARTING_LEAVES),
                inventory = preferences.all.filterKeys { it.startsWith("inventory_") }
                    .mapNotNull { (key, value) ->
                        (value as? Int)?.takeIf { it >= 0 }?.let { key.removePrefix("inventory_") to it }
                    }.toMap(),
                toolUsedAt = preferences.all.filterKeys { it.startsWith("tool_used_") }.mapNotNull { (key, value) -> (value as? Long)?.let { key.removePrefix("tool_used_") to it } }.toMap(),
                growthXp = growthXp,
                highestRewardedStage = preferences.getInt("highest_rewarded_stage", currentStage).coerceIn(currentStage, PlantGrowth.MAX_STAGE)
            )
        } catch (_: IllegalArgumentException) {
            PlantState(lastUpdatedEpochMillis = now)
        } catch (_: ClassCastException) {
            PlantState(lastUpdatedEpochMillis = now)
        }
    }

    private fun save(state: PlantState) {
        val editor = preferences.edit()
        state.inventory.forEach { (itemId, count) -> editor.putInt("inventory_$itemId", count) }
        state.toolUsedAt.forEach { (itemId, time) -> editor.putLong("tool_used_$itemId", time) }
        // Commit synchronously on the IO dispatcher so failures can be reported.
        val saved = editor
            .putFloat("moisture", state.soilMoisturePercent)
            .putFloat("health", state.healthPercent)
            .putFloat("growth_xp", state.growthXp)
            .putInt("highest_rewarded_stage", state.highestRewardedStage)
            .putFloat("happiness", state.happinessPercent)
            .putInt("suns", state.suns)
            .putLong("updated", state.lastUpdatedEpochMillis)
            .commit()
        if (!saved) throw IOException("Unable to save plant progress")
    }
}
