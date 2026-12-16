package dev.marketkit.store.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.storefronts
import dev.marketkit.store.details.ProductDetails
import dev.marketkit.store.details.ProductDetailsActions
import dev.marketkit.store.navigation.StoreFrame
import dev.marketkit.store.state.Appearance
import dev.marketkit.store.state.StoreDestination
import dev.marketkit.store.state.StoreState

@Preview(name = "Product Details", widthDp = 393, heightDp = 873, showBackground = true)
@Composable
private fun ProductDetailsPreview(@PreviewParameter(StorePreviewThemes::class) state: StoreState) {
    MarketKitTheme(state.brand, darkTheme = state.appearance == Appearance.Dark) {
        StoreFrame(state, StoreDestination.Home, PreviewStoreActions, showNavigation = false) {
            ProductDetails(
                product = storefronts.getValue(state.brand).products.first(),
                saved = false,
                basketQuantity = 0,
                actions = PreviewDetailsActions,
            )
        }
    }
}

private val PreviewDetailsActions = ProductDetailsActions(
    back = {},
    toggleSaved = {},
    share = {},
    add = { false },
    viewBasket = {},
)
