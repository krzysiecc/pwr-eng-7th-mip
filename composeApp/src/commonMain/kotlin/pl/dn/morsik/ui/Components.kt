package pl.dn.morsik.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.back
import pl.dn.morsik.resources.collapse
import pl.dn.morsik.resources.collapsed
import pl.dn.morsik.resources.expand
import pl.dn.morsik.resources.expanded
import pl.dn.morsik.resources.stop

// Systemowy przycisk lub gest Wstecz.
@Composable
internal fun MorsikBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // W @Preview nie ma dyspozytora i handler rzuciłby wyjątek.
    if (LocalNavigationEventDispatcherOwner.current == null) return
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = enabled,
        onBackCompleted = onBack,
    )
}

// Wspólny wygląd przycisków z ikoną (WCAG 3.2.4).
@Composable
internal fun MorsikIconButton(
    onClick: () -> Unit,
    size: Dp = 48.dp,
    containerColor: Color = MorsikGrey,
    contentColor: Color = MorsikInk,
    icon: @Composable () -> Unit,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(size),
        shape = MaterialTheme.shapes.medium,
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = containerColor, contentColor = contentColor),
        content = icon,
    )
}

@Composable
internal fun ScreenTopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MorsikIconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back))
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
internal fun SectionLabel(text: String, modifier: Modifier = Modifier, heading: Boolean = true) {
    Text(
        text = text,
        modifier = modifier.semantics { if (heading) heading() },
        style = MaterialTheme.typography.labelSmall,
        color = MorsikInkMuted,
    )
}

@Composable
internal fun ActionButton(
    label: String,
    icon: ImageVector,
    iconSize: Dp,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White,
            disabledContainerColor = MorsikGrey,
            disabledContentColor = MorsikInkMuted,
        ),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(iconSize))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
internal fun StopButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ActionButton(
        label = stringResource(Res.string.stop),
        icon = Icons.Filled.Stop,
        iconSize = 18.dp,
        color = MorsikRed,
        enabled = enabled,
        onClick = onClick,
        modifier = modifier,
    )
}

// Opisy rozwijanego nagłówka dla TalkBacka. Osobno, bo modyfikator nie czyta zasobów.
internal data class ExpandLabels(val action: String, val state: String)

@Composable
internal fun expandLabels(expanded: Boolean) = ExpandLabels(
    action = stringResource(if (expanded) Res.string.collapse else Res.string.expand),
    state = stringResource(if (expanded) Res.string.expanded else Res.string.collapsed),
)

internal fun Modifier.expandToggle(labels: ExpandLabels, onToggle: () -> Unit): Modifier = this
    .clickable(onClickLabel = labels.action, role = Role.Button, onClick = onToggle)
    .semantics { stateDescription = labels.state }

@Composable
internal fun ExpandIcon(expanded: Boolean, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
        contentDescription = null,
        tint = tint,
    )
}
