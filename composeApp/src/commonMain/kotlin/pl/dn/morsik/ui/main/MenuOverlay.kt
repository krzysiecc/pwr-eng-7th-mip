package pl.dn.morsik.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pl.dn.morsik.ui.MorsikGrey
import pl.dn.morsik.ui.MorsikTheme
import pl.dn.morsik.ui.Screen
import pl.dn.morsik.ui.ScreenTopBar
import pl.dn.morsik.ui.Strings

@Composable
internal fun MenuOverlay(
    open: Boolean,
    onClose: () -> Unit,
    onOpen: (Screen) -> Unit,
    onOpenAbout: () -> Unit,
) {
    AnimatedVisibility(visible = open, enter = fadeIn(), exit = fadeOut()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.55f))
                .pointerInput(Unit) { detectTapGestures { onClose() } },
        )
    }
    AnimatedVisibility(
        visible = open,
        // Bez zanikania, bo wymuszało rysowanie karty w osobnej warstwie.
        enter = slideInHorizontally(initialOffsetX = { it }),
        exit = slideOutHorizontally(targetOffsetX = { it }),
    ) {
        val shape = MaterialTheme.shapes.large
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .clip(shape)
                .background(Color.White)
                .border(2.dp, MorsikGrey, shape)
                // Dotknięcie karty nie może zamykać menu.
                .pointerInput(Unit) { detectTapGestures { } }
                .semantics { paneTitle = Strings.Menu }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ScreenTopBar(title = Strings.Menu, onBack = onClose)
            MenuItem(Strings.Help, Icons.AutoMirrored.Filled.HelpOutline) { onOpen(Screen.Help) }
            MenuItem(Strings.Accessibility, Icons.Filled.Accessibility) { onOpen(Screen.Accessibility) }
            MenuItem(Strings.About, Icons.Filled.Info, onOpenAbout)
        }
    }
}

@Composable
private fun MenuItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MorsikGrey)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(icon, contentDescription = null)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun MenuOverlayPreview() {
    MorsikTheme { MenuOverlay(open = true, onClose = {}, onOpen = {}, onOpenAbout = {}) }
}
