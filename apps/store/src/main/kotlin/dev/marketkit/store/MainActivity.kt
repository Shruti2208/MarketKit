package dev.marketkit.store

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.navigation.StoreApp
import dev.marketkit.store.state.Appearance
import dev.marketkit.store.state.StoreViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val baskets = (application as StoreApplication).basketRepository
        setContent {
            val model: StoreViewModel = viewModel { StoreViewModel(application, baskets) }
            val state by model.ui.collectAsStateWithLifecycle()
            val dark = when (state.appearance) {
                Appearance.System -> isSystemInDarkTheme()
                Appearance.Light -> false
                Appearance.Dark -> true
            }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            MarketKitTheme(state.brand, dark) { StoreApp(state, model, baskets) }
        }
    }
}
