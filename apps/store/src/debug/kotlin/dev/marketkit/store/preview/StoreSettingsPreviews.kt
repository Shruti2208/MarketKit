package dev.marketkit.store.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.navigation.StoreFrame
import dev.marketkit.store.settings.StoreSettings
import dev.marketkit.store.state.Appearance
import dev.marketkit.store.state.StoreDestination
import dev.marketkit.store.state.StoreState

@Preview(name = "Store Settings", widthDp = 393, heightDp = 873, showBackground = true)
@Composable
private fun StoreSettingsPreview(@PreviewParameter(StorePreviewThemes::class) state: StoreState) {
    MarketKitTheme(state.brand, darkTheme = state.appearance == Appearance.Dark) {
        StoreFrame(state, StoreDestination.Home, PreviewStoreActions, showNavigation = false) {
            StoreSettings(
                brand = state.brand,
                appearance = state.appearance,
                back = {},
                selectBrand = {},
                selectAppearance = {},
            )
        }
    }
}
