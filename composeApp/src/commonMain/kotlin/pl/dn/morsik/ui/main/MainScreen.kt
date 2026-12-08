package pl.dn.morsik.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.app_name
import pl.dn.morsik.resources.start
import pl.dn.morsik.ui.ActionButton
import pl.dn.morsik.ui.ChannelsUi
import pl.dn.morsik.ui.MainUiState
import pl.dn.morsik.ui.MorsikGreen
import pl.dn.morsik.ui.Screen
import pl.dn.morsik.ui.StopButton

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
    val appName = stringResource(Res.string.app_name)

    BackHandler(enabled = state.menuOpen) { onMenuOpenChange(false) }

    Box(modifier = modifier.fillMaxSize().safeDrawingPadding().semantics { paneTitle = appName }) {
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
                    label = stringResource(Res.string.start),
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
