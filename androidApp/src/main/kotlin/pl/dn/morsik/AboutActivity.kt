package pl.dn.morsik

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class AboutActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val version = intent.getStringExtra(EXTRA_VERSION).orEmpty()
        setContent {
            AboutApp(appVersion = version, onBack = ::finish)
        }
    }

    companion object {
        private const val EXTRA_VERSION = "pl.dn.morsik.extra.VERSION"

        // Jawny Intent: wskazuje konkretną klasę aktywności, a wersję przekazuje jako extra.
        fun newIntent(context: Context, version: String): Intent =
            Intent(context, AboutActivity::class.java).putExtra(EXTRA_VERSION, version)
    }
}
