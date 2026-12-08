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
import pl.dn.morsik.ui.MainUiState
import pl.dn.morsik.ui.MorsikGreen
import pl.dn.morsik.ui.MorsikGrey
import pl.dn.morsik.ui.MorsikInkMuted
import pl.dn.morsik.ui.MorsikTheme
import pl.dn.morsik.ui.Signal
import pl.dn.morsik.ui.Strings

@Composable
internal fun StatusLine(state: MainUiState) {
    val letter = state.activeLetter
    val transmission = state.transmission
    val text = if (letter != null && transmission != null) {
        Strings.status(letter.symbol, transmission.activeSymbol + 1, letter.code.length)
    } else {
        Strings.StatusIdle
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
            text = when (signal) {
                Signal.Dot -> Strings.SignalDot
                Signal.Dash -> Strings.SignalDash
                null -> Strings.SignalIdle
            },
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
