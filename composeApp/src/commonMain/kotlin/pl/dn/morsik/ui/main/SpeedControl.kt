package pl.dn.morsik.ui.main

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.speed_fast
import pl.dn.morsik.resources.speed_label
import pl.dn.morsik.resources.speed_slow
import pl.dn.morsik.resources.speed_value
import pl.dn.morsik.resources.speed_value_spoken
import pl.dn.morsik.resources.speed_value_spoken_flashing
import pl.dn.morsik.resources.speed_very_fast
import pl.dn.morsik.ui.MainUiState
import pl.dn.morsik.ui.MorsikGreen
import pl.dn.morsik.ui.MorsikGreenMuted
import pl.dn.morsik.ui.MorsikGrey
import pl.dn.morsik.ui.MorsikTheme
import pl.dn.morsik.ui.SectionLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SpeedControl(unitMs: Int, onUnitMsChange: (Int) -> Unit) {
    val beyondSafe = MainUiState.isBeyondSafeSpeed(unitMs)
    val veryFastAlpha = if (beyondSafe) warningPulse() else 1f
    val speedLabel = stringResource(Res.string.speed_label)
    val spokenValue = stringResource(
        if (beyondSafe) Res.string.speed_value_spoken_flashing else Res.string.speed_value_spoken,
        unitMs,
    )
    Column {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(speedLabel, Modifier.weight(1f))
            Text(stringResource(Res.string.speed_value, unitMs), style = MaterialTheme.typography.labelMedium)
        }
        Slider(
            value = MainUiState.sliderPosition(unitMs),
            onValueChange = { onUnitMsChange(MainUiState.unitMsAt(it)) },
            valueRange = MainUiState.FASTEST_UNIT_MS.toFloat()..MainUiState.SLOWEST_UNIT_MS.toFloat(),
            // Inaczej TalkBack czytałby procenty odwróconego suwaka.
            modifier = Modifier.semantics {
                contentDescription = speedLabel
                stateDescription = spokenValue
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
            SectionLabel(stringResource(Res.string.speed_slow), Modifier.align(Alignment.CenterStart), heading = false)
            SectionLabel(
                stringResource(Res.string.speed_fast),
                // Dokładnie pod granicą bezpiecznej szybkości.
                Modifier.align(BiasAlignment(horizontalBias = 2 * MainUiState.SAFE_ZONE_END - 1, verticalBias = 0f)),
                heading = false,
            )
            SectionLabel(
                stringResource(Res.string.speed_very_fast),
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
        val zoneStart = size.width * MainUiState.SAFE_ZONE_END
        val thumbX = size.width * fraction
        drawRoundRect(MorsikGrey, cornerRadius = corner)
        clipRect(left = zoneStart) { drawRoundRect(MorsikGreenMuted.copy(alpha = 0.35f), cornerRadius = corner) }
        clipRect(right = thumbX) { drawRoundRect(MorsikGreen, cornerRadius = corner) }
        if (thumbX > zoneStart) {
            clipRect(left = zoneStart, right = thumbX) { drawRoundRect(MorsikGreenMuted, cornerRadius = corner) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SpeedControlPreview() {
    MorsikTheme { SpeedControl(unitMs = MainUiState.DEFAULT_UNIT_MS, onUnitMsChange = {}) }
}
