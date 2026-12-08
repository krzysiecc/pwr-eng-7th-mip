package pl.dn.morsik.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.code_preview
import pl.dn.morsik.ui.ExpandIcon
import pl.dn.morsik.ui.LetterUi
import pl.dn.morsik.ui.MorsikGreen
import pl.dn.morsik.ui.MorsikGrey
import pl.dn.morsik.ui.MorsikInk
import pl.dn.morsik.ui.MorsikInkMuted
import pl.dn.morsik.ui.MorsikTheme
import pl.dn.morsik.ui.SectionLabel
import pl.dn.morsik.ui.displayCode
import pl.dn.morsik.ui.expandLabels
import pl.dn.morsik.ui.expandToggle
import pl.dn.morsik.ui.previewLetters
import pl.dn.morsik.ui.spokenLetterText

@Composable
internal fun CodePreview(letters: List<LetterUi>, activeLetter: Int?) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(MaterialTheme.shapes.medium)
                .expandToggle(expandLabels(expanded)) { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel(stringResource(Res.string.code_preview), Modifier.weight(1f))
            ExpandIcon(expanded, tint = MorsikInkMuted)
        }
        AnimatedVisibility(visible = expanded) {
            LetterPreview(letters = letters, activeLetter = activeLetter)
        }
    }
}

@Composable
private fun LetterPreview(letters: List<LetterUi>, activeLetter: Int?) {
    val listState = rememberLazyListState()

    // Przewija do nadawanej litery, a przy pisaniu do ostatniej.
    LaunchedEffect(letters.size, activeLetter) {
        val target = activeLetter ?: letters.lastIndex
        if (target >= 0) listState.animateScrollToItem(target)
    }

    LazyRow(state = listState, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(letters) { index, letter ->
            val active = index == activeLetter
            val spoken = spokenLetterText(letter)
            Column(
                modifier = Modifier
                    .padding(start = if (letter.startsWord) 16.dp else 0.dp)
                    // Minimalna szerokość, bo długie kody (np. Ś) nie mieszczą się w stałej.
                    .widthIn(min = 72.dp)
                    .background(if (active) MorsikGreen else MorsikGrey, MaterialTheme.shapes.medium)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .clearAndSetSemantics { contentDescription = spoken },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val textColor = if (active) Color.White else MorsikInk
                Text(letter.symbol, style = MaterialTheme.typography.titleMedium, color = textColor)
                Text(
                    text = displayCode(letter.code),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = textColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LetterRowPreview() {
    MorsikTheme { LetterPreview(letters = previewLetters("SOS"), activeLetter = 1) }
}
