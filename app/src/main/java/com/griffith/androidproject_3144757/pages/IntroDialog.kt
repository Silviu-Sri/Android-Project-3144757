/*
 Displays the first-time story introduction dialog
 and advances through each message until closed.
 */
package com.griffith.androidproject_3144757.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.sp
import com.griffith.androidproject_3144757.R

@Composable
fun IntroDialog(onFinished: () -> Unit) {
    val messages = listOf(
        R.string.intro_message_1,
        R.string.intro_message_2,
        R.string.intro_message_3,
        R.string.intro_message_4,
        R.string.intro_message_5,
    )
    var page by rememberSaveable { mutableIntStateOf(0) }
    val isLastPage = page == messages.lastIndex

    AlertDialog(
        onDismissRequest = {},
        text = {
            Text(
                text = stringResource(messages[page]),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Justify,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textIndent = TextIndent(firstLine = 24.sp)
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (isLastPage) {
                        onFinished()
                    } else {
                        page++
                    }
                }
            ) {
                Text(
                    stringResource(
                        if (isLastPage) R.string.intro_close else R.string.intro_next
                    )
                )
            }
        }
    )
}
