package pl.dn.morsik.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.signal_dash
import pl.dn.morsik.resources.signal_dot
import pl.dn.morsik.resources.signal_idle
import pl.dn.morsik.resources.status_idle
import pl.dn.morsik.resources.status_sending
import pl.dn.morsik.ui.MainUiState
import pl.dn.morsik.ui.MorsikGreen
import pl.dn.morsik.ui.MorsikGrey
import pl.dn.morsik.ui.MorsikInkMuted
import pl.dn.morsik.ui.MorsikTheme
import pl.dn.morsik.ui.Signal

@Composable
internal fun StatusLine(state: MainUiState) {
    val letter = state.activeLetter
    val transmission = state.transmission
    val text = if (letter != null && transmission != null) {
        stringResource(Res.string.status_sending, letter.symbol, transmission.activeSymbol + 1, letter.code.length)
    } else {
        stringResource(Res.string.status_idle)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (transmission != null) {
            Box(Modifier.size(8.dp).background(MorsikGreen, CircleShape))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MorsikInkMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun SignalIndicator(signal: Signal?, signalOn: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .background(MorsikGrey, CircleShape)
                .border(3.dp, MorsikGreen, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            val mark = Modifier.alpha(if (signalOn) 1f else 0.25f)
            when (signal) {
                Signal.Dot -> Box(mark.size(40.dp).background(MorsikGreen, CircleShape))
                Signal.Dash -> Box(mark.size(width = 96.dp, height = 30.dp).background(MorsikGreen, CircleShape))
                null -> Unit
            }
        }
        Text(
            text = stringResource(
                when (signal) {
                    Signal.Dot -> Res.string.signal_dot
                    Signal.Dash -> Res.string.signal_dash
                    null -> Res.string.signal_idle
                },
            ),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SignalStatusPreview() {
    MorsikTheme {
        Column {
            StatusLine(state = MainUiState.Demo)
            SignalIndicator(signal = Signal.Dash, signalOn = true)
        }
    }
}
