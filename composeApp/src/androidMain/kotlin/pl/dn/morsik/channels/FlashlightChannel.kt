package pl.dn.morsik.channels

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.util.Log
import pl.dn.morsik.transmit.SignalChannel

// `setTorchMode` nie wymaga uprawnienia do aparatu.
internal class FlashlightChannel private constructor(
    private val manager: CameraManager,
    private val cameraId: String,
) : SignalChannel {

    override fun setOn(on: Boolean) {
        try {
            manager.setTorchMode(cameraId, on)
        } catch (e: Exception) {
            // Np. aparat zajęty przez inną aplikację.
            Log.w(TAG, "Failed to set torch mode", e)
        }
    }

    override fun release() = setOn(false)

    companion object {
        private const val TAG = "FlashlightChannel"

        fun createOrNull(context: Context): FlashlightChannel? {
            val manager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return null
            return try {
                val id = manager.cameraIdList.firstOrNull {
                    manager.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                }
                id?.let { FlashlightChannel(manager, it) }
            } catch (e: Exception) {
                Log.w(TAG, "Flashlight is unavailable", e)
                null
            }
        }
    }
}
