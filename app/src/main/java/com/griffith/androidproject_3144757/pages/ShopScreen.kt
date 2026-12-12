/*
 Shows available tools, their prices and ownership
 status, and passes purchases to the caller.
 */
package com.griffith.androidproject_3144757.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.griffith.androidproject_3144757.R
import com.griffith.androidproject_3144757.model.STARTING_LEAVES
import com.griffith.androidproject_3144757.model.itemRequiredStage

@Composable
fun ShopScreen(
    sunsCount: Int = STARTING_LEAVES,
    inventory: Map<String, Int> = emptyMap(),
    plantStage: Int = 1,
    onBuyItem: ((itemId: String, cost: Int) -> Unit)? = null
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {


        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.coin_balance, sunsCount),
                style = MaterialTheme.typography.titleLarge
            )
            Icon(
                painter = painterResource(id = R.drawable.leaf),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(toolItems, key = { it.id }) { (itemId, image, name, price, effect) ->
                val unlocked = (inventory[itemId] ?: 0) > 0
                val requiredStage = itemRequiredStage(itemId)
                val stageReached = plantStage >= requiredStage
                val canAfford = sunsCount >= price
                val shopImage = if (unlocked) image else when (itemId) {
                    "trowel" -> R.drawable.tool_01_trowel_locked
                    "scissors" -> R.drawable.tool_02_scissors_locked
                    "watering_can" -> R.drawable.tool_03_watering_can_locked
                    "speaker" -> R.drawable.tool_04_speaker_off_locked
                    "fertilizer" -> R.drawable.tool_05_fertilizer_locked
                    "water" -> R.drawable.tool_06_water2_locked
                    else -> image
                }
                Column(
                    modifier = Modifier.clickable(enabled = !unlocked && onBuyItem != null && (!stageReached || canAfford)) {
                        if (!stageReached) {
                            Toast.makeText(context, R.string.plant_not_mature, Toast.LENGTH_SHORT).show()
                        } else {
                            onBuyItem?.invoke(itemId, price)
                        }
                    },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = shopImage),
                        contentDescription = stringResource(R.string.tool),
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .align(Alignment.CenterHorizontally)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        stringResource(name),
                        modifier = Modifier.fillMaxWidth(0.9f).align(Alignment.CenterHorizontally),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (effect != null) Text(
                        stringResource(effect),
                        modifier = Modifier.fillMaxWidth(0.9f).align(Alignment.CenterHorizontally),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (!unlocked && !stageReached) Text(
                        stringResource(R.string.tool_requires_stage, requiredStage),
                        modifier = Modifier.fillMaxWidth(0.9f).align(Alignment.CenterHorizontally),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (!unlocked) Row(
                            modifier = Modifier.fillMaxWidth(0.9f).align(Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.coin_price, price),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Icon(
                                painter = painterResource(id = R.drawable.leaf),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                }
            }
        }
    }
}
