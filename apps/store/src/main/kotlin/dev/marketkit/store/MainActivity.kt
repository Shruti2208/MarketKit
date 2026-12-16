package dev.marketkit.store

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.marketkit.foundation.MarketKitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val model: StoreViewModel = viewModel()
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
            val actions = remember(model) {
                StoreHomeActions(
                    search = model::search,
                    selectSection = model::selectSection,
                    selectCategory = model::selectCategory,
                    selectBrand = model::selectBrand,
                    selectAppearance = model::selectAppearance,
                    show = model::show,
                    toggleSaved = model::toggleSaved,
                    add = model::add,
                )
            }
            MarketKitTheme(state.brand, dark) { StoreHome(state, actions) }
        }
    }
}
