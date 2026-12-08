package pl.dn.morsik

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.lifecycle.viewmodel.compose.viewModel
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.accessibility
import pl.dn.morsik.ui.HelpScreen
import pl.dn.morsik.ui.InfoScreen
import pl.dn.morsik.ui.MorsikTheme
import pl.dn.morsik.ui.MorsikViewModel
import pl.dn.morsik.ui.Screen
import pl.dn.morsik.ui.accessibilityStatement
import pl.dn.morsik.ui.main.MainScreen

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun App(
    viewModel: MorsikViewModel = viewModel { MorsikViewModel() },
    startDictation: () -> Unit = {},
    openAbout: () -> Unit = {},
    appVersion: String = "",
) {
    val main by viewModel.main.collectAsState()
    val help by viewModel.help.collectAsState()
    val screen by viewModel.screen.collectAsState()

    // Na ekranie głównym Wstecz działa domyślnie.
    BackHandler(enabled = screen != Screen.Main) { viewModel.back() }

    MorsikTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (screen) {
                Screen.Main -> MainScreen(
                    state = main,
                    onMessageChange = viewModel::onMessageChange,
                    onDictate = { if (!main.isTransmitting) startDictation() },
                    onStart = viewModel::startMessage,
                    onOpen = viewModel::open,
                    onOpenAbout = openAbout,
                    onMenuOpenChange = viewModel::setMenuOpen,
                    onChannelsChange = viewModel::onChannelsChange,
                    onUnitMsChange = viewModel::onUnitMsChange,
                    onStop = viewModel::stop,
                )
                Screen.Help -> HelpScreen(
                    state = help,
                    onSend = viewModel::sendCharacter,
                    onStop = viewModel::stop,
                    onBack = viewModel::back,
                )
                Screen.Accessibility -> InfoScreen(
                    title = stringResource(Res.string.accessibility),
                    sections = accessibilityStatement(appVersion),
                    onBack = viewModel::back,
                )
            }
        }
    }
}
