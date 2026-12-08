package pl.dn.morsik.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import pl.dn.morsik.morse.Morse
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.group_digits
import pl.dn.morsik.resources.group_letters
import pl.dn.morsik.resources.group_polish
import pl.dn.morsik.resources.group_punctuation

class HelpUiStateTest {

    @Test
    fun groupsAreInTableOrder() {
        val titles = alphabetGroups().map { it.title }
        assertEquals(
            listOf(Res.string.group_letters, Res.string.group_polish, Res.string.group_digits, Res.string.group_punctuation),
            titles,
        )
    }

    @Test
    fun everyCharacterIsShownExactlyOnce() {
        val shown = alphabetGroups().flatMap { it.characters }.map { it.symbol }
        assertEquals(Morse.alphabet.keys.map { it.toString() }, shown)
    }

    @Test
    fun polishLettersHaveTheirOwnGroup() {
        val polish = alphabetGroups().first { it.title == Res.string.group_polish }.characters.map { it.symbol }
        assertEquals(listOf("Ą", "Ć", "Ę", "Ł", "Ń", "Ó", "Ś", "Ź", "Ż"), polish)
    }

    @Test
    fun nothingIsActiveAtStart() {
        assertFalse(HelpUiState().isTransmitting)
        assertTrue(HelpUiState(activeSymbol = "A").isTransmitting)
    }

    @Test
    fun punctuationIsReadByName() {
        assertEquals(
            "znak zapytania: kropka kropka kreska kreska kropka kropka",
            spokenLetter("znak zapytania", "..--..", dot = "Kropka", dash = "Kreska"),
        )
        val punctuation = alphabetGroups().first { it.title == Res.string.group_punctuation }.characters
        for (letter in punctuation) assertNotNull(characterNameResource(letter.symbol), letter.symbol)
    }

    @Test
    fun boldMarkupBoldsOnlyTextBetweenStars() {
        val text = boldMarkup("Wpisz **wiadomość** i dotknij **Nadaj**.")
        assertEquals("Wpisz wiadomość i dotknij Nadaj.", text.text)
        assertEquals(listOf("wiadomość", "Nadaj"), text.spanStyles.map { text.text.substring(it.start, it.end) })
    }
}
