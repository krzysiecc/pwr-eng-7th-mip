package pl.dn.morsik.ui

import androidx.compose.runtime.Composable
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.morse.Morse
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.char_ampersand
import pl.dn.morsik.resources.char_apostrophe
import pl.dn.morsik.resources.char_at_sign
import pl.dn.morsik.resources.char_closing_parenthesis
import pl.dn.morsik.resources.char_colon
import pl.dn.morsik.resources.char_comma
import pl.dn.morsik.resources.char_dollar
import pl.dn.morsik.resources.char_equals_sign
import pl.dn.morsik.resources.char_exclamation_mark
import pl.dn.morsik.resources.char_minus
import pl.dn.morsik.resources.char_opening_parenthesis
import pl.dn.morsik.resources.char_period
import pl.dn.morsik.resources.char_plus
import pl.dn.morsik.resources.char_question_mark
import pl.dn.morsik.resources.char_quotation_mark
import pl.dn.morsik.resources.char_semicolon
import pl.dn.morsik.resources.char_slash
import pl.dn.morsik.resources.char_underscore
import pl.dn.morsik.resources.signal_dash
import pl.dn.morsik.resources.signal_dot

// `startsWord` jest false dla pierwszego słowa.
data class LetterUi(val symbol: String, val code: String, val startsWord: Boolean = false)

fun previewLetters(message: String): List<LetterUi> {
    val result = mutableListOf<LetterUi>()
    for (word in Morse.encode(message)) {
        var firstInWord = true
        for (letter in word.letters) {
            val code = letter.code ?: continue
            result += LetterUi(
                symbol = letter.text.uppercase(),
                code = code,
                startsWord = firstInWord && result.isNotEmpty(),
            )
            firstInWord = false
        }
    }
    return result
}

fun displayCode(code: String): String =
    code.map { if (it == Morse.DOT) "·" else "–" }.joinToString(" ")

// Nazwa znaku dla TalkBacka; null dla liter i cyfr, które czyta sam.
fun characterNameResource(symbol: String): StringResource? = when (symbol) {
    "." -> Res.string.char_period
    "," -> Res.string.char_comma
    "?" -> Res.string.char_question_mark
    "!" -> Res.string.char_exclamation_mark
    "'" -> Res.string.char_apostrophe
    "\"" -> Res.string.char_quotation_mark
    "/" -> Res.string.char_slash
    "(" -> Res.string.char_opening_parenthesis
    ")" -> Res.string.char_closing_parenthesis
    "&" -> Res.string.char_ampersand
    ":" -> Res.string.char_colon
    ";" -> Res.string.char_semicolon
    "=" -> Res.string.char_equals_sign
    "+" -> Res.string.char_plus
    "-" -> Res.string.char_minus
    "_" -> Res.string.char_underscore
    "\$" -> Res.string.char_dollar
    "@" -> Res.string.char_at_sign
    else -> null
}

fun spokenLetter(name: String, code: String, dot: String, dash: String): String =
    name + ": " + code.map { if (it == Morse.DOT) dot else dash }.joinToString(" ") { it.lowercase() }

// Np. "A: kropka kreska".
@Composable
fun spokenLetterText(letter: LetterUi): String = spokenLetter(
    name = characterNameResource(letter.symbol)?.let { stringResource(it) } ?: letter.symbol,
    code = letter.code,
    dot = stringResource(Res.string.signal_dot),
    dash = stringResource(Res.string.signal_dash),
)

enum class Signal { Dot, Dash }

data class TransmissionUi(
    val activeLetter: Int,
    val activeSymbol: Int,
    val signalOn: Boolean,
)

data class ChannelsUi(
    val flashlight: Boolean = true,
    val vibration: Boolean = true,
    val sound: Boolean = false,
)

data class MainUiState(
    val message: String = "",
    val letters: List<LetterUi> = emptyList(),
    val transmission: TransmissionUi? = null,
    val channels: ChannelsUi = ChannelsUi(),
    val unitMs: Int = DEFAULT_UNIT_MS,
    val menuOpen: Boolean = false,
) {
    val isTransmitting: Boolean get() = transmission != null

    val canStart: Boolean get() = !isTransmitting && letters.isNotEmpty()

    val activeLetter: LetterUi? get() = transmission?.let { letters.getOrNull(it.activeLetter) }

    val activeSignal: Signal?
        get() {
            val symbolIndex = transmission?.activeSymbol ?: return null
            return when (activeLetter?.code?.getOrNull(symbolIndex)) {
                Morse.DOT -> Signal.Dot
                Morse.DASH -> Signal.Dash
                else -> null
            }
        }

    fun withMessage(message: String): MainUiState = copy(message = message, letters = previewLetters(message))

    companion object {
        const val SLOWEST_UNIT_MS = 350
        const val FASTEST_UNIT_MS = 50

        // WCAG 2.3.1: max 3 błyski/s; poniżej 170 ms pokazujemy ostrzeżenie.
        const val SAFE_UNIT_MS = 170
        const val DEFAULT_UNIT_MS = 250

        fun isBeyondSafeSpeed(unitMs: Int): Boolean = unitMs < SAFE_UNIT_MS

        // Lustrzane odbicie: prawa strona suwaka = szybciej = mniej ms.
        fun sliderPosition(unitMs: Int): Float = (SLOWEST_UNIT_MS + FASTEST_UNIT_MS - unitMs).toFloat()

        fun unitMsAt(sliderPosition: Float): Int = SLOWEST_UNIT_MS + FASTEST_UNIT_MS - sliderPosition.roundToInt()

        // Pozycja (0..1), od której zaczyna się strefa ostrzeżenia.
        val SAFE_ZONE_END = (SLOWEST_UNIT_MS - SAFE_UNIT_MS).toFloat() / (SLOWEST_UNIT_MS - FASTEST_UNIT_MS)

        val DEMO = MainUiState().withMessage("SOS").copy(
            transmission = TransmissionUi(activeLetter = 1, activeSymbol = 1, signalOn = true),
        )
    }
}
