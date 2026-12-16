package dev.marketkit.store.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.basket.BasketScreen
import dev.marketkit.store.basket.quoteBasket
import dev.marketkit.store.data.storefronts
import dev.marketkit.store.navigation.StoreFrame
import dev.marketkit.store.state.Appearance
import dev.marketkit.store.state.StoreDestination
import dev.marketkit.store.state.StoreState
import dev.marketkit.tokens.MarketKitBrand

@Preview(name = "Basket", widthDp = 393, heightDp = 873, showBackground = true)
@Composable
private fun BasketPreview(@PreviewParameter(StorePreviewThemes::class) state: StoreState) {
    val products = storefronts.getValue(state.brand).products
    val sampleProducts = if (state.brand == MarketKitBrand.Bloom) {
        products.filter { it.id in setOf("avocado", "tomato", "blueberry") }
    } else {
        products.take(3)
    }
    val quantities = sampleProducts.associate { it.id to 1 }
    MarketKitTheme(state.brand, darkTheme = state.appearance == Appearance.Dark) {
        StoreFrame(state, StoreDestination.Home, PreviewStoreActions, showNavigation = false) {
            BasketScreen(quoteBasket(products, quantities), back = {}, setQuantity = { _, _ -> }, openCheckout = {})
        }
    }
}
