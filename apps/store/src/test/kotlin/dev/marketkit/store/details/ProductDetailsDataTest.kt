package dev.marketkit.store.details

import dev.marketkit.store.data.Product
import dev.marketkit.store.data.productDescriptions
import dev.marketkit.store.data.storefronts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductDetailsDataTest {
    @Test
    fun everyCatalogueProductHasDetailsAndValidQuantityData() {
        val products = storefronts.values.flatMap { it.products }
        assertEquals(products.map(Product::id).toSet(), productDescriptions.keys)
        assertTrue(products.all { it.stock >= 0 && it.unitsPerPack >= 1 })
        assertTrue(productDescriptions.values.all { it.text.isNotBlank() && it.highlights.isNotEmpty() })
    }
}
