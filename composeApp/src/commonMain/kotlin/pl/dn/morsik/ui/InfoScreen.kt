package pl.dn.morsik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.ic_github
import pl.dn.morsik.resources.source_code

@Composable
fun InfoScreen(title: String, sections: List<InfoSection>, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().safeDrawingPadding().semantics { paneTitle = title }) {
        ScreenTopBar(title = title, onBack = onBack, modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for (section in sections) {
                if (section.title != null) {
                    Text(
                        text = section.title,
                        modifier = Modifier.padding(top = 12.dp).semantics { heading() },
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
                if (section.link != null) GitHubLink(section.link)
                for (paragraph in section.paragraphs) {
                    Text(
                        text = if (section.bullets) "•  $paragraph" else paragraph,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun GitHubLink(url: String) {
    val uriHandler = LocalUriHandler.current
    MorsikIconButton(onClick = { uriHandler.openUri(url) }, size = 56.dp) {
        Icon(painterResource(Res.drawable.ic_github), contentDescription = stringResource(Res.string.source_code), modifier = Modifier.size(28.dp))
    }
}
