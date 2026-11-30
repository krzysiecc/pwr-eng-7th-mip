package pl.dn.morsik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.ic_github

@Composable
internal fun ScreenTopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FilledIconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp),
            shape = MaterialTheme.shapes.medium,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = MorsikGrey, contentColor = MorsikInk),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = Strings.Back)
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = MorsikInk,
        )
    }
}

@Composable
fun InfoScreen(title: String, sections: List<InfoSection>, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().safeDrawingPadding().semantics { paneTitle = title }) {
        ScreenTopBar(title = title, onBack = onBack, modifier = Modifier.padding(horizontal = 16.dp))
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
                        color = MorsikInk,
                    )
                }
                if (section.link != null) GitHubLink(section.link)
                for (paragraph in section.paragraphs) {
                    Text(
                        text = if (section.bullets) "•  $paragraph" else paragraph,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MorsikInk,
                    )
                }
            }
        }
    }
}

@Composable
private fun GitHubLink(url: String) {
    val uriHandler = LocalUriHandler.current
    FilledIconButton(
        onClick = { uriHandler.openUri(url) },
        modifier = Modifier.size(56.dp),
        shape = MaterialTheme.shapes.medium,
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MorsikGrey, contentColor = MorsikInk),
    ) {
        Icon(painterResource(Res.drawable.ic_github), contentDescription = Strings.SourceCode, modifier = Modifier.size(28.dp))
    }
}
