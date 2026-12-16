package dev.marketkit.store.state

import dev.marketkit.tokens.MarketKitBrand

/** Actions shared by the storefront and its navigation. */
internal class StoreActions(
    val openSearch: () -> Unit,
    val selectSection: (StoreDestination) -> Unit,
    val selectCategory: (String) -> Unit,
    val selectBrand: (MarketKitBrand) -> Unit,
    val selectAppearance: (Appearance) -> Unit,
    val show: (StoreSheet?) -> Unit,
    val openProduct: (String) -> Unit,
    val openBasket: () -> Unit,
    val toggleSaved: (String) -> Unit,
    val add: (String) -> Unit,
)
