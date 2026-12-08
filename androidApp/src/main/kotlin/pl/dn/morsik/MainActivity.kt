package pl.dn.morsik

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import pl.dn.morsik.channels.ChannelFactory
import pl.dn.morsik.ui.MorsikViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MorsikViewModel by viewModels {
        viewModelFactory {
            initializer {
                // Fabryka trzyma tylko applicationContext, więc ViewModel nie przechwytuje aktywności.
                val channels = ChannelFactory(applicationContext)
                MorsikViewModel(createChannels = channels::create)
            }
        }
    }

    // Systemowe dyktowanie nie wymaga uprawnienia do mikrofonu.
    private val dictationLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val text = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (result.resultCode == RESULT_OK && text != null) viewModel.onDictated(text)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val version = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
        setContent {
            App(
                viewModel = viewModel,
                startDictation = ::startDictation,
                openAbout = { openAbout(version) },
                appVersion = version,
            )
        }
    }

    override fun onStop() {
        super.onStop()
        // Obrót ekranu nie przerywa nadawania.
        if (!isChangingConfigurations) viewModel.stop()
    }

    private fun openAbout(version: String) {
        viewModel.stop()
        startActivity(AboutActivity.newIntent(this, version))
    }

    private fun startDictation() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, DICTATION_LANGUAGE)
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.dictation_prompt))
        }
        try {
            dictationLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "No speech recognizer activity", e)
            Toast.makeText(this, R.string.dictation_unavailable, Toast.LENGTH_LONG).show()
        }
    }

    private companion object {
        const val TAG = "MainActivity"
        const val DICTATION_LANGUAGE = "pl-PL"
    }
}
