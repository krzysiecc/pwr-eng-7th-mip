package pl.dn.morsik.channels

import pl.dn.morsik.transmit.SignalChannel
import pl.dn.morsik.ui.ChannelsUi

// Tworzy kanały sprzętowe. Każda platforma dostarcza własną implementację (`actual`).
expect class ChannelFactory {
    // Zwraca tylko kanały wybrane i obsługiwane przez telefon.
    fun create(selected: ChannelsUi): List<SignalChannel>
}
