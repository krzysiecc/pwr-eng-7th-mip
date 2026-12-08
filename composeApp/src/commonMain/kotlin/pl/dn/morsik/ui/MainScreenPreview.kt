package pl.dn.morsik.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.accessibility
import pl.dn.morsik.ui.main.MainScreen

@Composable
private fun PreviewFrame(content: @Composable () -> Unit) {
    MorsikTheme {
        Surface(color = MaterialTheme.colorScheme.background, content = content)
    }
}

@Composable
private fun MainScreenPreviewContent(state: MainUiState) {
    PreviewFrame {
        MainScreen(
            state = state,
            onMessageChange = {},
            onDictate = {},
            onStart = {},
            onOpen = {},
            onOpenAbout = {},
            onMenuOpenChange = {},
            onChannelsChange = {},
            onUnitMsChange = {},
            onStop = {},
        )
    }
}

@Preview(name = "nadawanie", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun MainScreenTransmittingPreview() {
    MainScreenPreviewContent(MainUiState.DEMO)
}

@Preview(name = "bezczynny", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun MainScreenIdlePreview() {
    MainScreenPreviewContent(MainUiState.DEMO.copy(transmission = null))
}

@Preview(name = "duża czcionka", showBackground = true, widthDp = 360, heightDp = 780, fontScale = 1.5f)
@Composable
private fun MainScreenLargeFontPreview() {
    MainScreenPreviewContent(MainUiState().withMessage("Gęślą jaźń"))
}

@Preview(name = "pomoc", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun HelpScreenPreview() {
    PreviewFrame {
        HelpScreen(state = HelpUiState(activeSymbol = "S"), onSend = {}, onStop = {}, onBack = {})
    }
}

@Preview(name = "pomoc, duża czcionka", showBackground = true, widthDp = 360, heightDp = 780, fontScale = 2f)
@Composable
private fun HelpScreenLargeFontPreview() {
    PreviewFrame {
        HelpScreen(state = HelpUiState(), onSend = {}, onStop = {}, onBack = {})
    }
}

@Preview(name = "deklaracja dostępności", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun AccessibilityScreenPreview() {
    PreviewFrame {
        InfoScreen(
            title = stringResource(Res.string.accessibility),
            sections = accessibilityStatement("1.0.0"),
            onBack = {},
        )
    }
}
