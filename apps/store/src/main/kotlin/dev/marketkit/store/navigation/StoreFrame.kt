package dev.marketkit.store.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.storefronts
import dev.marketkit.store.state.StoreActions
import dev.marketkit.store.state.StoreDestination
import dev.marketkit.store.state.StoreState

@Composable
internal fun StoreFrame(
    state: StoreState,
    section: StoreDestination,
    actions: StoreActions,
    showNavigation: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = MarketKitTheme.colors
    Surface(color = colors.background, contentColor = colors.text) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
            if (showNavigation) StoreNavigation(section, state.basketCount, actions)
        }
        state.sheet?.let { StoreDialog(it, state, storefronts.getValue(state.brand), actions) }
    }
}
