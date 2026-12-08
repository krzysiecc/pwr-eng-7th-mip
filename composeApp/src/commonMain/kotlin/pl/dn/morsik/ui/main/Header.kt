package pl.dn.morsik.ui.main

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.app_name
import pl.dn.morsik.resources.menu
import pl.dn.morsik.ui.MorsikIconButton
import pl.dn.morsik.ui.MorsikTheme

@Composable
internal fun Header(onMenu: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.app_name).uppercase(),
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
        )
        MorsikIconButton(onClick = onMenu) {
            Icon(Icons.Filled.Menu, contentDescription = stringResource(Res.string.menu))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HeaderPreview() {
    MorsikTheme { Header(onMenu = {}) }
}
