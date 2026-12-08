package pl.dn.morsik.ui

import org.jetbrains.compose.resources.StringResource
import pl.dn.morsik.morse.Morse
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.group_digits
import pl.dn.morsik.resources.group_letters
import pl.dn.morsik.resources.group_polish
import pl.dn.morsik.resources.group_punctuation

data class CharacterGroup(val title: StringResource, val characters: List<LetterUi>)

fun alphabetGroups(): List<CharacterGroup> {
    val groups = Morse.alphabet.entries.groupBy { (char, _) ->
        when {
            char in 'A'..'Z' -> Res.string.group_letters
            char.isLetter() -> Res.string.group_polish
            char.isDigit() -> Res.string.group_digits
            else -> Res.string.group_punctuation
        }
    }
    return groups.map { (title, entries) ->
        CharacterGroup(title, entries.map { (char, code) -> LetterUi(char.toString(), code) })
    }
}

data class HelpUiState(
    val groups: List<CharacterGroup> = ALL_GROUPS,
    val activeSymbol: String? = null,
) {
    val isTransmitting: Boolean get() = activeSymbol != null

    companion object {
        private val ALL_GROUPS = alphabetGroups()
    }
}
