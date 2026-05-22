package com.nammametro.sahaya

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.lifecycleScope
import com.nammametro.sahaya.core.theme.NammaMetroTheme
import com.nammametro.sahaya.core.util.AppLanguage
import com.nammametro.sahaya.core.util.SettingsDataStore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject lateinit var settingsDataStore: SettingsDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Observe language changes and apply locale immediately
        lifecycleScope.launch {
            settingsDataStore.language.distinctUntilChanged().collect { lang ->
                val tag = if (lang == AppLanguage.KANNADA) "kn" else "en"
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
            }
        }

        setContent {
            NammaMetroTheme {
                MetroNavGraph()
            }
        }
    }
}
