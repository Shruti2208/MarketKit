package dev.marketkit.store.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.basket.orderSummary
import dev.marketkit.store.basket.quoteBasket
import dev.marketkit.store.data.storefronts
import dev.marketkit.store.navigation.StoreFrame
import dev.marketkit.store.order.DemoReceipt
import dev.marketkit.store.order.OrderConfirmation
import dev.marketkit.store.state.Appearance
import dev.marketkit.store.state.StoreDestination
import dev.marketkit.store.state.StoreState

@Preview(name = "Order confirmation", widthDp = 393, heightDp = 873, showBackground = true)
@Composable
private fun OrderConfirmationPreview(@PreviewParameter(StorePreviewThemes::class) state: StoreState) {
    val products = storefronts.getValue(state.brand).products
    val quantities = products.take(2).associate { it.id to 1 }
    val receipt = DemoReceipt(
        reference = "MK-7F42DA01",
        summary = quoteBasket(products, quantities).orderSummary(),
        deliveryLabel = "Standard",
        deliveryEstimate = "3–5 working days",
    )
    MarketKitTheme(state.brand, darkTheme = state.appearance == Appearance.Dark) {
        StoreFrame(state, StoreDestination.Home, PreviewStoreActions, showNavigation = false) {
            OrderConfirmation(receipt, continueShopping = {})
        }
    }
}
