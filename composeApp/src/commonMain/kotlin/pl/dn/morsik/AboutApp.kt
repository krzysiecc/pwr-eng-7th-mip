package pl.dn.morsik

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.about
import pl.dn.morsik.ui.InfoScreen
import pl.dn.morsik.ui.MorsikTheme
import pl.dn.morsik.ui.aboutSections

// Zawartość AboutActivity. Jest tutaj, bo androidApp nie widzi bibliotek Compose z tego modułu.
@Composable
fun AboutApp(appVersion: String, onBack: () -> Unit) {
    MorsikTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            InfoScreen(
                title = stringResource(Res.string.about),
                sections = aboutSections(appVersion),
                onBack = onBack,
            )
        }
    }
}
