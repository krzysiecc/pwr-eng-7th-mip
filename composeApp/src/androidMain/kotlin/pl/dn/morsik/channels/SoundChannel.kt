package pl.dn.morsik.channels

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import pl.dn.morsik.transmit.SignalChannel

internal class SoundChannel private constructor(private val generator: ToneGenerator) : SignalChannel {

    override fun setOn(on: Boolean) {
        try {
            if (on) generator.startTone(ToneGenerator.TONE_DTMF_1) else generator.stopTone()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to switch tone", e)
        }
    }

    override fun release() {
        try {
            generator.stopTone()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to stop tone", e)
        } finally {
            // Zwalniamy też wtedy, gdy `stopTone` rzuci wyjątek.
            generator.release()
        }
    }

    companion object {
        fun createOrNull(): SoundChannel? = try {
            SoundChannel(ToneGenerator(AudioManager.STREAM_MUSIC, VOLUME_PERCENT))
        } catch (e: Exception) {
            Log.w(TAG, "Sound is unavailable", e)
            null
        }

        private const val TAG = "SoundChannel"
        private const val VOLUME_PERCENT = 100
    }
}
