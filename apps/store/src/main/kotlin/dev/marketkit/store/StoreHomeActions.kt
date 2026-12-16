package dev.marketkit.store

import dev.marketkit.tokens.MarketKitBrand

/** Events emitted by Home. The activity wires them to the ViewModel. */
internal class StoreHomeActions(
    val search: (String) -> Unit,
    val selectSection: (HomeSection) -> Unit,
    val selectCategory: (String) -> Unit,
    val selectBrand: (MarketKitBrand) -> Unit,
    val selectAppearance: (Appearance) -> Unit,
    val show: (HomeSheet?) -> Unit,
    val toggleSaved: (String) -> Unit,
    val add: (String) -> Unit,
)
