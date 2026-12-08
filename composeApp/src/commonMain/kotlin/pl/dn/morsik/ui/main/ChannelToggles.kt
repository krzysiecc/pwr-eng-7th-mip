package pl.dn.morsik.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.flashlight
import pl.dn.morsik.resources.sound
import pl.dn.morsik.resources.vibration
import pl.dn.morsik.ui.ChannelsUi
import pl.dn.morsik.ui.MorsikGreen
import pl.dn.morsik.ui.MorsikGrey
import pl.dn.morsik.ui.MorsikInk
import pl.dn.morsik.ui.MorsikInkMuted
import pl.dn.morsik.ui.MorsikTheme

@Composable
internal fun ChannelToggles(channels: ChannelsUi, onChange: (ChannelsUi) -> Unit) {
    // Wszystkie przyciski mają wysokość najwyższego.
    Row(modifier = Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        ChannelToggle(
            label = stringResource(Res.string.flashlight),
            icon = Icons.Filled.FlashlightOn,
            selected = channels.flashlight,
            onChange = { onChange(channels.copy(flashlight = it)) },
            modifier = Modifier.weight(1f),
        )
        ChannelToggle(
            label = stringResource(Res.string.vibration),
            icon = Icons.Filled.Vibration,
            selected = channels.vibration,
            onChange = { onChange(channels.copy(vibration = it)) },
            modifier = Modifier.weight(1f),
        )
        ChannelToggle(
            label = stringResource(Res.string.sound),
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            selected = channels.sound,
            onChange = { onChange(channels.copy(sound = it)) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ChannelToggle(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (selected) Color.White else MorsikInkMuted
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .heightIn(min = 64.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(if (selected) MorsikGreen else MorsikGrey)
                .toggleable(value = selected, role = Role.Switch, onValueChange = onChange)
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = contentColor, textAlign = TextAlign.Center)
        }
        // Ptaszek, żeby stan nie był pokazany tylko kolorem (WCAG 1.4.1).
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 9.dp, y = (-9).dp)
                    .size(22.dp)
                    .background(MorsikInk, CircleShape)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ChannelTogglesPreview() {
    MorsikTheme { ChannelToggles(channels = ChannelsUi(), onChange = {}) }
}
