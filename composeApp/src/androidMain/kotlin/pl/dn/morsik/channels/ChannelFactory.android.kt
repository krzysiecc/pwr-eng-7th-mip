package pl.dn.morsik.channels

import android.content.Context
import pl.dn.morsik.transmit.SignalChannel
import pl.dn.morsik.ui.ChannelsUi

actual class ChannelFactory(context: Context) {

    // applicationContext, bo fabrykę trzyma ViewModel, który żyje dłużej niż aktywność.
    private val appContext = context.applicationContext

    actual fun create(selected: ChannelsUi): List<SignalChannel> = listOfNotNull(
        if (selected.flashlight) FlashlightChannel.createOrNull(appContext) else null,
        if (selected.vibration) VibrationChannel.createOrNull(appContext) else null,
        if (selected.sound) SoundChannel.createOrNull() else null,
    )
}
