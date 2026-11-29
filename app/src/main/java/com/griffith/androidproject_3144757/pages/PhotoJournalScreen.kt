/*
 Manages the photo journal UI and loads,
 saves and removes the image files.
 */
package com.griffith.androidproject_3144757.pages

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.AtomicFile
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.griffith.androidproject_3144757.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

private const val JOURNAL_FRAME_COUNT = 8

private fun journalPhotoFile(directory: File, index: Int) = File(directory, "photo_$index.png")

@Composable
fun PhotoJournalScreen(captureScene: () -> Bitmap, refreshVersion: Int) {
    val context = LocalContext.current
    val journalDirectory = remember(context) { File(context.filesDir, "plant_journal") }
    val scope = rememberCoroutineScope()
    var photos by remember { mutableStateOf<List<Bitmap?>>(List(JOURNAL_FRAME_COUNT) { null }) }
    var loaded by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<Int?>(null) }
    var photoToRemove by remember { mutableStateOf<Int?>(null) }

    // Reload when another action, such as shaking the phone, adds a photo.
    LaunchedEffect(journalDirectory, refreshVersion) {
        photos = withContext(Dispatchers.IO) {
            List(JOURNAL_FRAME_COUNT) { index -> loadJournalPhoto(journalDirectory, index) }
        }
        loaded = true
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = stringResource(R.string.track_growth),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))
        if (errorMessage != null) {
            Text(
                text = stringResource(errorMessage!!),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        JournalFrames(photos = photos, enabled = loaded && !saving, onRemovePhoto = { photoToRemove = it }, onTakePhoto = { index ->
            saving = true
            errorMessage = null
            scope.launch {
                try {
                    val bitmap = withContext(Dispatchers.IO) {
                        saveJournalPhoto(journalDirectory, index, captureScene())
                    }
                    photos = photos.toMutableList().apply { this[index] = bitmap }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    errorMessage = R.string.journal_save_error
                } finally {
                    saving = false
                }
            }
        })
    }

    photoToRemove?.let { index ->
        AlertDialog(
            onDismissRequest = { photoToRemove = null },
            title = { Text(stringResource(R.string.journal_remove_title)) },
            text = { Text(stringResource(R.string.journal_remove_confirmation)) },
            confirmButton = {
                TextButton(onClick = {
                    photoToRemove = null
                    saving = true
                    errorMessage = null
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO) { deleteJournalPhoto(journalDirectory, index) }
                            photos = photos.toMutableList().apply { this[index] = null }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            errorMessage = R.string.journal_remove_error
                        } finally {
                            saving = false
                        }
                    }
                }) { Text(stringResource(R.string.journal_remove)) }
            },
            dismissButton = {
                TextButton(onClick = { photoToRemove = null }) { Text(stringResource(R.string.weather_cancel)) }
            }
        )
    }
}

@Synchronized
private fun deleteJournalPhoto(directory: File, index: Int) {
    require(index in 0 until JOURNAL_FRAME_COUNT)
    val file = journalPhotoFile(directory, index)
    if (!file.delete() && file.exists()) throw IOException("Unable to remove journal photo")
}

@Synchronized
fun saveNextJournalPhoto(context: android.content.Context, captureScene: () -> Bitmap): Boolean {
    val directory = File(context.filesDir, "plant_journal")
    val index = (0 until JOURNAL_FRAME_COUNT).firstOrNull { !journalPhotoFile(directory, it).exists() }
        ?: return false
    saveJournalPhoto(directory, index, captureScene())
    return true
}

private fun loadJournalPhoto(directory: File, index: Int): Bitmap? {
    val photoFile = journalPhotoFile(directory, index)
    if (!photoFile.isFile) return null

    // Read dimensions first so large saved photos can be decoded at a smaller size.
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(photoFile.absolutePath, bounds)
    val options = BitmapFactory.Options().apply {
        inSampleSize = 1
        while (bounds.outWidth / (inSampleSize * 2) >= 512 &&
            bounds.outHeight / (inSampleSize * 2) >= 512
        ) {
            inSampleSize *= 2
        }
    }
    return BitmapFactory.decodeFile(photoFile.absolutePath, options)
}

@Synchronized
private fun saveJournalPhoto(
    directory: File,
    index: Int,
    scene: Bitmap
): Bitmap {
    require(index in 0 until JOURNAL_FRAME_COUNT)
    if (!directory.isDirectory && !directory.mkdirs()) {
        throw IOException("Unable to create the photo journal")
    }
    val file = AtomicFile(journalPhotoFile(directory, index))
    if (file.baseFile.exists()) throw IOException("Journal frame is already occupied")
    // AtomicFile avoids leaving a partially written image after a failed save.
    val output = file.startWrite()
    try {
        if (!scene.compress(Bitmap.CompressFormat.PNG, 100, output)) throw IOException("Unable to encode journal photo")
        file.finishWrite(output)
    } catch (error: Exception) {
        file.failWrite(output)
        throw error
    }
    return loadJournalPhoto(directory, index) ?: throw IOException("Unable to read journal photo")
}
