package dev.marketkit.store.state

import dev.marketkit.store.catalogue.CatalogueState
import dev.marketkit.tokens.MarketKitBrand

internal enum class Appearance { System, Light, Dark }
internal enum class StoreDestination { Home, Explore, Saved }
internal enum class StoreSheet { Brands, Basket, Preferences }

internal data class StoreState(
    val brand: MarketKitBrand,
    val appearance: Appearance,
    val baskets: Map<MarketKitBrand, Map<String, Int>> = emptyMap(),
    val saved: Set<String> = emptySet(),
    val catalogue: CatalogueState = CatalogueState(),
    val sheet: StoreSheet? = null,
) {
    val basket: Map<String, Int> get() = baskets[brand].orEmpty()
    val basketCount: Int get() = basket.values.sum()
}
