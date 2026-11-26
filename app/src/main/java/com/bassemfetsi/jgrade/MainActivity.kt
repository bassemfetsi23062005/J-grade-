package com.bassemfetsi.jgrade

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bassemfetsi.jgrade.domain.ThemeMode
import com.bassemfetsi.jgrade.ui.AppRoot
import com.bassemfetsi.jgrade.ui.AppViewModel
import com.bassemfetsi.jgrade.ui.JGradeTheme
import com.bassemfetsi.jgrade.ui.SplashScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // French is the default language whatever the phone language is.
        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("fr"))
        }
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val dark = when (state?.settings?.theme) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                else -> isSystemInDarkTheme()
            }
            var splash by rememberSaveable { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                if (splash) delay(1100)
                splash = false
            }
            DisposableEffect(dark, splash) {
                val darkBars = dark || splash
                val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkBars }
                enableEdgeToEdge(style, style)
                onDispose {}
            }
            JGradeTheme(dark) {
                Crossfade(targetState = splash || state == null, label = "launch") { loading ->
                    val current = state
                    if (loading || current == null) SplashScreen() else AppRoot(current, viewModel)
                }
            }
        }
    }
}
