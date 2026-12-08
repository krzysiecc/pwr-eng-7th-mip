package pl.dn.morsik.ui

object Strings {
    const val AppName = "Morsik"

    const val MessageLabel = "WIADOMOŚĆ"
    const val MessagePlaceholder = "Wpisz wiadomość"
    const val Dictate = "Dyktuj"
    const val Menu = "Menu"
    const val Back = "Wstecz"
    const val SourceCode = "Kod źródłowy na GitHubie, otwiera przeglądarkę"

    const val StatusIdle = "GOTOWY DO NADAWANIA"
    const val SignalDot = "Kropka"
    const val SignalDash = "Kreska"
    const val SignalIdle = "Wpisz wiadomość"

    const val Flashlight = "Latarka"
    const val Vibration = "Wibracja"
    const val Sound = "Dźwięk"

    const val SpeedLabel = "SZYBKOŚĆ"
    const val SpeedSlow = "wolno"
    const val SpeedFast = "szybko"
    const val SpeedVeryFast = "bardzo szybko"
    const val Preview = "KOD MORSE'A"
    const val Expand = "rozwiń"
    const val Collapse = "zwiń"
    const val Expanded = "rozwinięte"
    const val Collapsed = "zwinięte"

    const val Start = "Nadaj"
    const val Stop = "Stop"

    fun status(letter: String, symbolNumber: Int, symbolCount: Int) =
        "NADAWANIE · LITERA $letter · ZNAK $symbolNumber Z $symbolCount"

    fun speedValue(unitMs: Int) = "$unitMs ms / jedn."

    // Tylko dla czytnika ekranu.
    fun speedValueSpoken(unitMs: Int, beyondSafe: Boolean) =
        "$unitMs ms na jednostkę" + if (beyondSafe) ", szybkie miganie" else ""

    const val Help = "Pomoc"
    const val Accessibility = "Deklaracja dostępności"
    const val About = "O aplikacji"

    const val HowToTitle = "Jak korzystać"
    // Tekst między ** jest pogrubiony.
    val HowToSteps = listOf(
        "**Wpisz wiadomość** albo dotknij **mikrofonu** i ją podyktuj. Pod polem możesz rozwinąć **kod** każdej litery.",
        "Wybierz **kanały**: latarka, wibracja, dźwięk. Można włączyć **kilka naraz**.",
        "Ustaw **szybkość** suwakiem i dotknij **Nadaj** (albo Wyślij na klawiaturze).",
        "**Stop** od razu przerywa nadawanie. Nadawanie zatrzymuje się też, gdy **wyjdziesz z aplikacji**.",
    )

    const val AlphabetTitle = "Alfabet Morse'a"
    const val AlphabetHint = "Dotknij znaku, aby go **nadać**. Używane są **kanały i szybkość** z ekranu głównego."
    const val GroupLetters = "Litery"
    const val GroupPolish = "Polskie litery"
    const val GroupDigits = "Cyfry"
    const val GroupPunctuation = "Znaki interpunkcyjne"

    // TalkBack: "dwukrotnie dotknij, aby nadać".
    const val SendAction = "nadać"

    const val SendingNow = "nadawanie"

    // Nazwy dla TalkBacka, bo same symbole czyta różnie zależnie od telefonu.
    fun characterName(symbol: String): String = when (symbol) {
        "." -> "kropka"
        "," -> "przecinek"
        "?" -> "znak zapytania"
        "!" -> "wykrzyknik"
        "'" -> "apostrof"
        "\"" -> "cudzysłów"
        "/" -> "ukośnik"
        "(" -> "nawias otwierający"
        ")" -> "nawias zamykający"
        "&" -> "ampersand"
        ":" -> "dwukropek"
        ";" -> "średnik"
        "=" -> "znak równości"
        "+" -> "plus"
        "-" -> "minus"
        "_" -> "podkreślnik"
        "$" -> "dolar"
        "@" -> "małpa"
        else -> symbol
    }
}
