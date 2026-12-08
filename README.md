# Morsik

Aplikacja na Androida, która nadaje wpisany tekst alfabetem Morse'a: latarką, wibracjami i dźwiękiem.

Projekt zespołu **DN** - Krzysztof Wiłnicki, Jakub Żłobiński - na przedmiot *Programowanie Interfejsów Mobilnych* (Politechnika Wrocławska, semestr zimowy 2026/27).

> UWAGA! Github Copilot nie brał udziału w czynnym tworzeniu aplikacji i został dodany do repozytorium podczas jego tworzenia jako agent wyłączony z użytkowania. Nie posiadamy odpowiedniej subskrypcji, nie podejmujemy tym samym odpowiedzialności za bug zaistniały po stronie MS.

## Technologie

- Kotlin + Jetpack Compose (Material 3)
- Android Studio `2026.2.1 Rabbit 1`
- Android 8.0 (API 26) lub nowszy
- Latarka: `CameraManager`, wibracje: `Vibrator`, dźwięk: `ToneGenerator`, mowa na tekst: systemowe dyktowanie (`RecognizerIntent`)

## Struktura

- `composeApp` - moduł Kotlin Multiplatform (na razie tylko Android)
  - `commonMain` - ekrany Compose, logika alfabetu Morse'a, teksty (`composeResources`), `expect class ChannelFactory`
  - `androidMain` - latarka, wibracje i dźwięk oraz `actual class ChannelFactory`
- `androidApp` - aplikacja Android z dwiema aktywnościami: `MainActivity` i `AboutActivity` (otwierana z menu jawnym Intentem)

## Uruchomienie

```
./gradlew :androidApp:installDebug
```

Testy jednostkowe (bez telefonu):

```
./gradlew :composeApp:testAndroidHostTest
```

## Licencja

MIT [LICENSE](LICENSE)
