package dev.marketkit.store.catalogue

import dev.marketkit.store.data.Product
import dev.marketkit.store.data.storefronts
import dev.marketkit.tokens.MarketKitBrand
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueTest {
    private val bloom = storefronts.getValue(MarketKitBrand.Bloom)

    @Test
    fun sortingUsesPricesInPenceAndPreservesTheDefaultOrder() {
        assertEquals(bloom.products, bloom.catalogueProducts(CatalogueState(), emptySet()))
        assertEquals(
            listOf("tomato", "blueberry", "strawberry", "avocado"),
            bloom.catalogueProducts(CatalogueState(sort = CatalogueSort.PriceLow), emptySet()).map(Product::id),
        )
        assertEquals(
            listOf("avocado", "strawberry", "blueberry", "tomato"),
            bloom.catalogueProducts(CatalogueState(sort = CatalogueSort.PriceHigh), emptySet()).map(Product::id),
        )
    }

    @Test
    fun searchCategoryAndSavedFiltersCombine() {
        val state = CatalogueState(query = "  BLUE  ", category = "Organic", savedOnly = true)
        assertEquals(listOf("blueberry"), bloom.catalogueProducts(state, setOf("blueberry")).map(Product::id))
        assertEquals(emptyList<Product>(), bloom.catalogueProducts(state, setOf("tomato")))
    }
}
