package pl.dn.morsik.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.alphabet_hint
import pl.dn.morsik.resources.alphabet_title
import pl.dn.morsik.resources.help
import pl.dn.morsik.resources.how_to_steps
import pl.dn.morsik.resources.how_to_title
import pl.dn.morsik.resources.send_action
import pl.dn.morsik.resources.sending_now

@Composable
fun HelpScreen(
    state: HelpUiState,
    onSend: (LetterUi) -> Unit,
    onStop: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var howToExpanded by rememberSaveable { mutableStateOf(false) }
    var alphabetExpanded by rememberSaveable { mutableStateOf(false) }
    val helpTitle = stringResource(Res.string.help)
    // Czytane tutaj, bo wnętrze siatki nie jest composable.
    val howToSteps = stringArrayResource(Res.array.how_to_steps)

    Column(modifier = modifier.fillMaxSize().safeDrawingPadding().semantics { paneTitle = helpTitle }) {
        ScreenTopBar(title = helpTitle, onBack = onBack, modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 96.dp),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            fullWidth {
                ExpandableTitle(stringResource(Res.string.how_to_title), howToExpanded) { howToExpanded = !howToExpanded }
            }
            if (howToExpanded) {
                howToSteps.forEachIndexed { index, step ->
                    fullWidth {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("${index + 1}. ") }
                                append(boldMarkup(step))
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            fullWidth {
                ExpandableTitle(
                    title = stringResource(Res.string.alphabet_title),
                    expanded = alphabetExpanded,
                    modifier = Modifier.padding(top = 4.dp),
                ) { alphabetExpanded = !alphabetExpanded }
            }
            if (alphabetExpanded) {
                fullWidth {
                    Text(boldMarkup(stringResource(Res.string.alphabet_hint)), style = MaterialTheme.typography.bodyMedium)
                }

                for (group in state.groups) {
                    fullWidth { SectionLabel(stringResource(group.title).uppercase(), Modifier.padding(top = 8.dp)) }
                    items(group.characters, key = { it.symbol }) { letter ->
                        CharacterTile(
                            letter = letter,
                            active = letter.symbol == state.activeSymbol,
                            onClick = { onSend(letter) },
                        )
                    }
                }
            }
        }

        // WCAG 2.2.2: miganie dłuższe niż 5 s musi dać się zatrzymać.
        StopButton(enabled = state.isTransmitting, onClick = onStop, modifier = Modifier.padding(16.dp))
    }
}

private fun LazyGridScope.fullWidth(content: @Composable () -> Unit) {
    item(span = { GridItemSpan(maxLineSpan) }) { content() }
}

// Tekst między parami ** jest pogrubiony.
internal fun boldMarkup(text: String): AnnotatedString = buildAnnotatedString {
    text.split("**").forEachIndexed { index, part ->
        if (index % 2 == 1) withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(part) } else append(part)
    }
}

@Composable
private fun ExpandableTitle(title: String, expanded: Boolean, modifier: Modifier = Modifier, onToggle: () -> Unit) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MorsikGrey)
            .expandToggle(expandLabels(expanded), onToggle)
            .semantics { heading() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
        )
        ExpandIcon(expanded)
    }
}

@Composable
private fun CharacterTile(letter: LetterUi, active: Boolean, onClick: () -> Unit) {
    val shape = MaterialTheme.shapes.medium
    val textColor = if (active) Color.White else MorsikInk
    val sendAction = stringResource(Res.string.send_action)
    val sendingNow = stringResource(Res.string.sending_now)
    val spoken = spokenLetterText(letter)
    Column(
        modifier = Modifier
            .heightIn(min = 72.dp)
            .clip(shape)
            .background(if (active) MorsikGreen else MorsikGrey)
            // Obwódka, żeby nie wyróżniać tylko kolorem (WCAG 1.4.1).
            .then(if (active) Modifier.border(3.dp, MorsikInk, shape) else Modifier)
            .clickable(onClickLabel = sendAction, role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = spoken
                if (active) stateDescription = sendingNow
            }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        // Napisy są już w opisie kafelka, więc TalkBack je pomija.
        Text(
            text = letter.symbol,
            modifier = Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.titleLarge,
            color = textColor,
        )
        Text(
            text = displayCode(letter.code),
            modifier = Modifier.clearAndSetSemantics {},
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center,
        )
    }
}
