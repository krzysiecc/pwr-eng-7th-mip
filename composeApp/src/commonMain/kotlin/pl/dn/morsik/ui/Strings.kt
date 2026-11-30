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
    // Tylko dla czytnika ekranu.
    const val SpeedWarning = "szybkie miganie"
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

    fun speedValueSpoken(unitMs: Int, beyondSafe: Boolean) =
        if (beyondSafe) "$unitMs ms na jednostkę, $SpeedWarning" else "$unitMs ms na jednostkę"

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

    const val ProjectUrl = "https://github.com/krzysiecc/pwr-eng-7th-mip"

    // Po zmianach w aplikacji zaktualizuj datę i listy.
    fun accessibilityStatement(version: String) = listOf(
        InfoSection(
            title = null,
            paragraphs = listOf(
                "Zespół DN chce, aby aplikacja mobilna Morsik była dostępna dla wszystkich. Nie jesteśmy " +
                    "podmiotem publicznym, ale tworzymy aplikację zgodnie z ustawą z dnia 4 kwietnia 2019 r. " +
                    "o dostępności cyfrowej stron internetowych i aplikacji mobilnych podmiotów publicznych.",
                "Deklaracja dotyczy aplikacji Morsik w wersji $version na system Android.",
                "Data sporządzenia deklaracji: 2026-11-23. Deklarację sporządzono na podstawie samooceny " +
                    "przeprowadzonej przez zespół.",
            ),
        ),
        InfoSection(
            title = "Stan dostępności",
            paragraphs = listOf(
                "Aplikacja jest częściowo zgodna ze standardem WCAG 2.1 na poziomie AA (norma EN 301 549) " +
                    "z powodu ograniczeń opisanych niżej.",
            ),
        ),
        InfoSection(
            title = "Co zapewniamy",
            paragraphs = listOf(
                "Kontrast tekstu co najmniej 4,5 : 1, a przycisków, suwaka i obwódek co najmniej 3 : 1. " +
                    "Kolory sprawdzają automatyczne testy.",
                "Stan przełączników nie jest pokazywany tylko kolorem: włączony kanał ma też znak ptaszka.",
                "Wszystkie przyciski mają opisy dla czytnika ekranu TalkBack, a kod Morse'a jest czytany " +
                    "słowami, np. \"A: kropka kreska\".",
                "Tekst rośnie razem z ustawieniem rozmiaru czcionki w telefonie, a ekrany można przewijać.",
                "Aplikacja działa w orientacji pionowej i poziomej.",
                "Pola dotyku mają co najmniej 48 na 48 dp.",
                "Do 170 ms na jednostkę nic nie miga częściej niż 3 razy na sekundę. Szybszą, szarą strefę " +
                    "suwaka opisujemy w ograniczeniach.",
                "Nadawanie można w każdej chwili przerwać przyciskiem Stop. Zatrzymuje się też samo, " +
                    "gdy aplikacja przechodzi w tło.",
                "Każdy sygnał nadawany latarką, wibracją lub dźwiękiem jest jednocześnie pokazany na ekranie.",
            ),
            bullets = true,
        ),
        InfoSection(
            title = "Ograniczenia",
            paragraphs = listOf(
                "Dyktowanie korzysta z systemowej usługi rozpoznawania mowy. Dla języka polskiego może " +
                    "wymagać internetu, a na niektórych telefonach jest niedostępne. Wiadomość zawsze " +
                    "można wpisać z klawiatury.",
                "Szara strefa suwaka (szybciej niż 170 ms na jednostkę) pozwala na miganie częściej niż " +
                    "3 razy na sekundę, a to nie spełnia kryterium WCAG 2.3.1 i może być groźne dla osób " +
                    "z padaczką światłoczułą. Strefa jest oznaczona kolorem, migającym napisem \"bardzo szybko\" " +
                    "oraz ostrzeżeniem czytanym przez czytnik ekranu.",
                "Aplikacja nie ma trybu ciemnego.",
                "Aplikacji nie testowały jeszcze osoby z niepełnosprawnościami.",
            ),
            bullets = true,
        ),
    )

    fun about(version: String) = listOf(
        InfoSection(
            title = null,
            paragraphs = listOf(
                "Morsik nadaje wpisany tekst alfabetem Morse'a: latarką, wibracjami i dźwiękiem. " +
                    "Obsługuje polskie litery.",
            ),
        ),
        InfoSection(title = "Wersja", paragraphs = listOf(version)),
        InfoSection(
            title = "Autorzy",
            paragraphs = listOf(
                "Zespół DN\nProgramowanie interfejsów mobilnych\nPolitechnika Wrocławska\nzima 26/27",
            ),
        ),
        InfoSection(title = "Kod źródłowy", paragraphs = emptyList(), link = ProjectUrl),
        InfoSection(title = "Licencja", paragraphs = listOf("MIT")),
    )
}

// `link` jest pokazywany jako ikona GitHuba.
data class InfoSection(
    val title: String?,
    val paragraphs: List<String>,
    val bullets: Boolean = false,
    val link: String? = null,
)
