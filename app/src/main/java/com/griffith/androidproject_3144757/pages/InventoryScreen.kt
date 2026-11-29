package com.griffith.androidproject_3144757.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.griffith.androidproject_3144757.R

@Composable
fun InventoryScreen(inventory: Map<String, Int>, loaded: Boolean, usingTool: Boolean, onUseTool: (String) -> Unit) {
    val items = listOf(
        Triple("trowel", R.drawable.tool_01_trowel, R.string.item_trowel),
        Triple("scissors", R.drawable.tool_02_scissors, R.string.item_scissors),
        Triple("watering_can", R.drawable.tool_03_watering_can, R.string.item_watering_can),
        Triple("speaker", R.drawable.tool_04_speaker, R.string.item_speaker)
    ).filter { (id) -> (inventory[id] ?: 0) > 0 }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(R.string.inventory), style = MaterialTheme.typography.titleLarge)
        if (!loaded) {
            Text(stringResource(R.string.plant_stat_loading))
        } else if (items.isEmpty()) {
            Text(stringResource(R.string.inventory_empty))
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.first }) { (id, image, name) ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val effect = when (id) {
                            "trowel" -> R.string.tool_use_health
                            "watering_can" -> R.string.tool_use_moisture
                            "speaker" -> R.string.tool_use_happiness
                            else -> null
                        }
                        val actionLabel = effect?.let { stringResource(it) }
                        Image(
                            painter = painterResource(image),
                            contentDescription = stringResource(name),
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp))
                                .then(if (effect != null) Modifier.clickable(enabled = !usingTool, role = Role.Button, onClickLabel = actionLabel) { onUseTool(id) } else Modifier),
                            contentScale = ContentScale.Crop
                        )
                        Text(stringResource(name), style = MaterialTheme.typography.titleSmall)
                        Text(stringResource(R.string.item_unlocked))
                        if (effect != null) Text(stringResource(effect), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
