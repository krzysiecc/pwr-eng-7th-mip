package pl.dn.morsik.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.dictate
import pl.dn.morsik.resources.message_label
import pl.dn.morsik.resources.message_placeholder
import pl.dn.morsik.ui.MorsikGrey
import pl.dn.morsik.ui.MorsikIconButton
import pl.dn.morsik.ui.MorsikInk
import pl.dn.morsik.ui.MorsikInkMuted
import pl.dn.morsik.ui.MorsikTheme
import pl.dn.morsik.ui.SectionLabel

@Composable
internal fun MessageField(
    message: String,
    onMessageChange: (String) -> Unit,
    onDictate: () -> Unit,
    onStart: () -> Unit,
    readOnly: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionLabel(stringResource(Res.string.message_label))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = message,
                onValueChange = onMessageChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text(stringResource(Res.string.message_placeholder), color = MorsikInkMuted) },
                textStyle = MaterialTheme.typography.titleMedium,
                singleLine = true,
                readOnly = readOnly,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onStart() }),
                shape = MaterialTheme.shapes.medium,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MorsikGrey,
                    unfocusedContainerColor = MorsikGrey,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MorsikInk,
                ),
            )
            MorsikIconButton(onClick = onDictate, size = 56.dp, containerColor = MorsikInk, contentColor = Color.White) {
                Icon(Icons.Filled.Mic, contentDescription = stringResource(Res.string.dictate))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MessageFieldPreview() {
    MorsikTheme {
        MessageField(message = "SOS", onMessageChange = {}, onDictate = {}, onStart = {}, readOnly = false)
    }
}
