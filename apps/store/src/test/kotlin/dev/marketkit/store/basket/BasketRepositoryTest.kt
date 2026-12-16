package dev.marketkit.store.basket

import dev.marketkit.tokens.MarketKitBrand.Bloom
import dev.marketkit.tokens.MarketKitBrand.Mono
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BasketRepositoryTest {
    @Test
    fun completesOnlyTheReviewedBrandAndCannotCompleteTwice() {
        val repository = BasketRepository()
        assertTrue(repository.add(Bloom, "avocado", 2))
        assertTrue(repository.add(Mono, "tee", 1))
        val reviewed = repository.baskets.value.getValue(Bloom)

        repository.setQuantity(Bloom, "avocado", 3)
        assertFalse(repository.complete(Bloom, reviewed))
        assertEquals(mapOf("avocado" to 3), repository.baskets.value[Bloom])

        val current = repository.baskets.value.getValue(Bloom)
        assertTrue(repository.complete(Bloom, current))
        assertFalse(repository.complete(Bloom, current))
        assertEquals(mapOf(Mono to mapOf("tee" to 1)), repository.baskets.value)
    }
}
