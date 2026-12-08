package pl.dn.morsik.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import pl.dn.morsik.ui.main.ChannelToggles
import pl.dn.morsik.ui.main.CodePreview
import pl.dn.morsik.ui.main.Header
import pl.dn.morsik.ui.main.MenuOverlay
import pl.dn.morsik.ui.main.MessageField
import pl.dn.morsik.ui.main.SignalIndicator
import pl.dn.morsik.ui.main.StatusLine

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MainScreen(
    state: MainUiState,
    onMessageChange: (String) -> Unit,
    onDictate: () -> Unit,
    onStart: () -> Unit,
    onOpen: (Screen) -> Unit,
    onOpenAbout: () -> Unit,
    onMenuOpenChange: (Boolean) -> Unit,
    onChannelsChange: (ChannelsUi) -> Unit,
    onUnitMsChange: (Int) -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    BackHandler(enabled = state.menuOpen) { onMenuOpenChange(false) }

    Box(modifier = modifier.fillMaxSize().safeDrawingPadding().semantics { paneTitle = Strings.AppName }) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Bez animacji, bo animowane rozmycie zacinało menu. Czytnik ekranu nie wchodzi pod otwarte menu.
                .then(if (state.menuOpen) Modifier.blur(10.dp).clearAndSetSemantics {} else Modifier),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Header(onMenu = {
                    // Chowa klawiaturę, żeby nie zasłaniała menu.
                    focusManager.clearFocus()
                    onMenuOpenChange(true)
                })
                MessageField(
                    message = state.message,
                    onMessageChange = onMessageChange,
                    onDictate = onDictate,
                    onStart = onStart,
                    readOnly = state.isTransmitting,
                )
                CodePreview(letters = state.letters, activeLetter = state.transmission?.activeLetter)
                StatusLine(state = state)
                SignalIndicator(signal = state.activeSignal, signalOn = state.transmission?.signalOn == true)
                ChannelToggles(channels = state.channels, onChange = onChannelsChange)
                SpeedControl(unitMs = state.unitMs, onUnitMsChange = onUnitMsChange)
            }
            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionButton(
                    label = Strings.Start,
                    icon = Icons.Filled.PlayArrow,
                    iconSize = 20.dp,
                    color = MorsikGreen,
                    enabled = state.canStart,
                    onClick = onStart,
                    modifier = Modifier.weight(1f),
                )
                StopButton(enabled = state.isTransmitting, onClick = onStop, modifier = Modifier.weight(1f))
            }
        }
        MenuOverlay(
            open = state.menuOpen,
            onClose = { onMenuOpenChange(false) },
            onOpen = onOpen,
            onOpenAbout = onOpenAbout,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpeedControl(unitMs: Int, onUnitMsChange: (Int) -> Unit) {
    val beyondSafe = MainUiState.isBeyondSafeSpeed(unitMs)
    val veryFastAlpha = if (beyondSafe) warningPulse() else 1f
    Column {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(Strings.SpeedLabel, Modifier.weight(1f))
            Text(Strings.speedValue(unitMs), style = MaterialTheme.typography.labelMedium)
        }
        Slider(
            value = MainUiState.sliderPosition(unitMs),
            onValueChange = { onUnitMsChange(MainUiState.unitMsAt(it)) },
            valueRange = MainUiState.FastestUnitMs.toFloat()..MainUiState.SlowestUnitMs.toFloat(),
            // Inaczej TalkBack czytałby procenty odwróconego suwaka.
            modifier = Modifier.semantics {
                contentDescription = Strings.SpeedLabel
                stateDescription = Strings.speedValueSpoken(unitMs, beyondSafe)
            },
            thumb = {
                SliderDefaults.Thumb(
                    interactionSource = remember { MutableInteractionSource() },
                    colors = SliderDefaults.colors(thumbColor = if (beyondSafe) MorsikGreenMuted else MorsikGreen),
                )
            },
            track = { SpeedTrack(it) },
        )
        // 10 dp = połowa uchwytu, o tyle tor jest krótszy od suwaka.
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
            SectionLabel(Strings.SpeedSlow, Modifier.align(Alignment.CenterStart), heading = false)
            SectionLabel(
                Strings.SpeedFast,
                // Dokładnie pod granicą bezpiecznej szybkości.
                Modifier.align(BiasAlignment(horizontalBias = 2 * MainUiState.SafeZoneEnd - 1, verticalBias = 0f)),
                heading = false,
            )
            SectionLabel(
                Strings.SpeedVeryFast,
                Modifier.align(Alignment.CenterEnd).alpha(veryFastAlpha),
                heading = false,
            )
        }
    }
}

@Composable
private fun warningPulse(): Float = rememberInfiniteTransition(label = "speedWarning").animateFloat(
    initialValue = 1f,
    targetValue = 0.85f,
    animationSpec = infiniteRepeatable(tween(durationMillis = 1200, easing = LinearEasing), RepeatMode.Reverse),
    label = "speedLabelAlpha",
).value

// Własny tor, bo za granicą bezpiecznej szybkości zmienia kolor.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpeedTrack(state: SliderState) {
    val range = state.valueRange
    val fraction = ((state.value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
    Canvas(modifier = Modifier.fillMaxWidth().height(8.dp)) {
        val corner = CornerRadius(size.height / 2)
        val zoneStart = size.width * MainUiState.SafeZoneEnd
        val thumbX = size.width * fraction
        drawRoundRect(MorsikGrey, cornerRadius = corner)
        clipRect(left = zoneStart) { drawRoundRect(MorsikGreenMuted.copy(alpha = 0.35f), cornerRadius = corner) }
        clipRect(right = thumbX) { drawRoundRect(MorsikGreen, cornerRadius = corner) }
        if (thumbX > zoneStart) {
            clipRect(left = zoneStart, right = thumbX) { drawRoundRect(MorsikGreenMuted, cornerRadius = corner) }
        }
    }
}
