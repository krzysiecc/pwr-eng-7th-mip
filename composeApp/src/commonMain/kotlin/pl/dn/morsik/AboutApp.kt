package pl.dn.morsik

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import pl.dn.morsik.ui.InfoScreen
import pl.dn.morsik.ui.MorsikTheme
import pl.dn.morsik.ui.Strings

// Zawartość AboutActivity. Jest tutaj, bo androidApp nie widzi bibliotek Compose z tego modułu.
@Composable
fun AboutApp(appVersion: String, onBack: () -> Unit) {
    MorsikTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            InfoScreen(title = Strings.About, sections = Strings.about(appVersion), onBack = onBack)
        }
    }
}
