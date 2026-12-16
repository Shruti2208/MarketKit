package dev.marketkit.store.catalogue

import dev.marketkit.store.data.Product
import dev.marketkit.store.data.Storefront

internal enum class CatalogueSort(val label: String) {
    Popular("Popular"),
    PriceLow("Price low to high"),
    PriceHigh("Price high to low"),
    Name("Name"),
}

internal data class CatalogueState(
    val query: String = "",
    val category: String? = null,
    val sort: CatalogueSort = CatalogueSort.Popular,
    val savedOnly: Boolean = false,
    val searchExpanded: Boolean = false,
)

internal fun Storefront.catalogueProducts(state: CatalogueState, saved: Set<String>): List<Product> {
    val results = matching(state.query, state.category, saved.takeIf { state.savedOnly })
    return when (state.sort) {
        CatalogueSort.Popular -> results
        CatalogueSort.PriceLow -> results.sortedBy(Product::pence)
        CatalogueSort.PriceHigh -> results.sortedByDescending(Product::pence)
        CatalogueSort.Name -> results.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER, Product::name))
    }
}
