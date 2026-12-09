/*
 Shows owned tools and lets the user apply
 tools that have an effect on the plant.
 */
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.griffith.androidproject_3144757.R

@Composable
fun InventoryScreen(inventory: Map<String, Int>, loaded: Boolean, usingTool: Boolean, onUseTool: (String) -> Unit) {
    // Only show tools that have been unlocked.
    val items = toolItems.filter { (inventory[it.id] ?: 0) > 0 }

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
                items(items, key = { it.id }) { (id, image, name, _, effect) ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val actionLabel = effect?.let { stringResource(it) }
                        Image(
                            painter = painterResource(image),
                            contentDescription = stringResource(name),
                            modifier = Modifier.fillMaxWidth(0.9f).align(Alignment.CenterHorizontally).aspectRatio(1f).clip(RoundedCornerShape(16.dp))
                                .then(if (effect != null || id == "scissors") Modifier.clickable(enabled = !usingTool, role = Role.Button, onClickLabel = actionLabel) { onUseTool(id) } else Modifier),
                            contentScale = ContentScale.Crop
                        )
                        Text(stringResource(name), modifier = Modifier.fillMaxWidth(0.9f).align(Alignment.CenterHorizontally), style = MaterialTheme.typography.bodyMedium)
                        if (effect != null) Text(stringResource(effect), modifier = Modifier.fillMaxWidth(0.9f).align(Alignment.CenterHorizontally), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
