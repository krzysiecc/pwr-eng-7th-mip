package pl.dn.morsik.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import pl.dn.morsik.transmit.SignalChannel
import pl.dn.morsik.transmit.Transmitter
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MorsikViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    // W testach nie ma wątku głównego Androida.
    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private class FakeChannel : SignalChannel {
        var lit = false // nie `on`, bo setter kolidowałby z setOn()
        var released = false

        override fun setOn(on: Boolean) {
            lit = on
        }

        override fun release() {
            released = true
        }
    }

    private val created = mutableListOf<FakeChannel>()

    private fun TestScope.viewModel() = MorsikViewModel(
        createChannels = { listOf(FakeChannel().also { created += it }) },
        transmitter = Transmitter(testScheduler.timeSource),
    )

    @Test
    fun typingUpdatesPreview() = runTest(dispatcher) {
        // given
        val vm = viewModel()

        // when
        vm.onMessageChange("sos")

        // then
        assertEquals("sos", vm.main.value.message)
        assertEquals(listOf("S", "O", "S"), vm.main.value.letters.map { it.symbol })
    }

    @Test
    fun messageIsTransmittedUntilTheEnd() = runTest(dispatcher) {
        // given
        val vm = viewModel()
        vm.onUnitMsChange(200)
        vm.onMessageChange("E")

        // when
        vm.startMessage()
        runCurrent()

        // then
        assertTrue(vm.main.value.isTransmitting)
        assertTrue(created.single().lit)

        // when
        advanceUntilIdle() // E = jedna kropka, 200 ms

        // then
        assertFalse(vm.main.value.isTransmitting)
        assertFalse(created.single().lit)
        assertTrue(created.single().released)
        assertEquals(200L, currentTime)
    }

    @Test
    fun stopSilencesChannelsAndClearsState() = runTest(dispatcher) {
        // given
        val vm = viewModel()
        vm.onMessageChange("SOS")
        vm.startMessage()
        runCurrent()

        // when
        vm.stop()
        runCurrent()

        // then
        assertFalse(created.single().lit)
        assertTrue(created.single().released)
        assertNull(vm.main.value.transmission)
    }

    @Test
    fun startIsIgnoredWhileTransmitting() = runTest(dispatcher) {
        // given
        val vm = viewModel()
        vm.onMessageChange("SOS")
        vm.startMessage()
        runCurrent()

        // when
        vm.startMessage()
        runCurrent()

        // then
        assertEquals(1, created.size)
    }

    @Test
    fun dictationDoesNotChangeTextWhileTransmitting() = runTest(dispatcher) {
        // given
        val vm = viewModel()
        vm.onMessageChange("SOS")
        vm.startMessage()
        runCurrent()

        // when
        vm.onDictated("inny tekst")

        // then
        assertEquals("SOS", vm.main.value.message)
    }

    @Test
    fun speedIsKeptInAllowedRange() = runTest(dispatcher) {
        // given
        val vm = viewModel()

        // when
        vm.onUnitMsChange(10)

        // then
        assertEquals(MainUiState.FASTEST_UNIT_MS, vm.main.value.unitMs)

        // when
        vm.onUnitMsChange(5000)

        // then
        assertEquals(MainUiState.SLOWEST_UNIT_MS, vm.main.value.unitMs)
    }

    @Test
    fun helpCharacterIsHighlightedWhileSent() = runTest(dispatcher) {
        // given
        val vm = viewModel()
        vm.onUnitMsChange(200)

        // when
        vm.sendCharacter(LetterUi("T", "-"))
        runCurrent()

        // then
        assertEquals("T", vm.help.value.activeSymbol)
        assertTrue(created.single().lit)

        // when
        advanceUntilIdle() // T = jedna kreska, 3 x 200 ms

        // then
        assertNull(vm.help.value.activeSymbol)
        assertEquals(600L, currentTime)
    }

    @Test
    fun newCharacterReplacesPreviousOneWithoutCuttingItsSignal() = runTest(dispatcher) {
        // given
        val vm = viewModel()
        vm.sendCharacter(LetterUi("T", "-"))
        runCurrent()

        // when
        vm.sendCharacter(LetterUi("E", "."))
        runCurrent()

        // then
        // `finally` starego nadawania wykonało się przed startem nowego.
        assertEquals(2, created.size)
        assertFalse(created[0].lit)
        assertTrue(created[0].released)
        assertTrue(created[1].lit)
        assertEquals("E", vm.help.value.activeSymbol)
    }

    @Test
    fun navigationStopsTransmission() = runTest(dispatcher) {
        // given
        val vm = viewModel()
        vm.onMessageChange("SOS")
        vm.startMessage()
        runCurrent()

        // when
        vm.open(Screen.Help)
        runCurrent()

        // then
        assertEquals(Screen.Help, vm.screen.value)
        assertFalse(vm.main.value.isTransmitting)
        assertFalse(created.single().lit)
    }

    @Test
    fun backReturnsToMainScreen() = runTest(dispatcher) {
        // given
        val vm = viewModel()
        vm.open(Screen.Accessibility)

        // when
        vm.back()

        // then
        assertEquals(Screen.Main, vm.screen.value)
    }

    @Test
    fun speedChangeAppliesDuringTransmission() = runTest(dispatcher) {
        // given
        val vm = viewModel()
        vm.onUnitMsChange(350)
        vm.onMessageChange("EE") // kropka, przerwa 3, kropka
        vm.startMessage()
        advanceTimeBy(100)

        // when
        vm.onUnitMsChange(200) // kolejne kroki już po 200 ms
        advanceUntilIdle()

        // then
        // 350 (kropka) + 3 x 200 (przerwa) + 200 (kropka)
        assertEquals(1150L, currentTime)
    }

    @Test
    fun changingChannelsDuringTransmissionSwapsThemImmediately() = runTest(dispatcher) {
        // given
        val vm = viewModel()
        vm.onUnitMsChange(200)
        vm.onMessageChange("EE")
        vm.startMessage()
        advanceTimeBy(50) // trwa pierwsza kropka, sygnał jest włączony
        runCurrent()
        assertTrue(created.single().lit)

        // when
        vm.onChannelsChange(ChannelsUi(flashlight = false, vibration = true, sound = true))

        // then
        // Nowe kanały przejmują bieżący stan sygnału.
        assertFalse(created[0].lit)
        assertTrue(created[0].released)
        assertTrue(created[1].lit)

        // when
        advanceUntilIdle()

        // then
        assertFalse(created[1].lit)
        assertTrue(created[1].released)
    }

    @Test
    fun backFromMenuScreenReturnsToOpenMenu() = runTest(dispatcher) {
        // given
        val vm = viewModel()
        vm.setMenuOpen(true)
        vm.open(Screen.Help)
        assertEquals(Screen.Help, vm.screen.value)

        // when
        vm.back()

        // then
        assertEquals(Screen.Main, vm.screen.value)
        assertTrue(vm.main.value.menuOpen)

        // when
        vm.setMenuOpen(false) // strzałka w menu

        // then
        assertFalse(vm.main.value.menuOpen)
    }
}
