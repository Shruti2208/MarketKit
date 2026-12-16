package dev.marketkit.store.basket

import dev.marketkit.store.data.storefronts
import dev.marketkit.tokens.MarketKitBrand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Holds one basket per storefront for the current app process. */
internal class BasketRepository {
    private val state = MutableStateFlow<Map<MarketKitBrand, Map<String, Int>>>(emptyMap())
    val baskets = state.asStateFlow()

    fun add(brand: MarketKitBrand, id: String, quantity: Int): Boolean {
        if (quantity <= 0) return false
        val product = storefronts.getValue(brand).products.firstOrNull { it.id == id } ?: return false
        while (true) {
            val current = state.value
            val basket = current[brand].orEmpty()
            val existing = basket[id] ?: 0
            if (quantity > product.stock - existing) return false
            val next = current + (brand to (basket + (id to existing + quantity)))
            if (state.compareAndSet(current, next)) return true
        }
    }

    fun setQuantity(brand: MarketKitBrand, id: String, quantity: Int) {
        val product = storefronts.getValue(brand).products.firstOrNull { it.id == id } ?: return
        if (quantity !in 0..product.stock) return
        state.update { current ->
            val basket = current[brand].orEmpty()
            if (id !in basket) current
            else {
                val updated = if (quantity == 0) basket - id else basket + (id to quantity)
                if (updated.isEmpty()) current - brand else current + (brand to updated)
            }
        }
    }

    /** Clears exactly the basket that was reviewed, leaving other brands and later edits intact. */
    fun complete(brand: MarketKitBrand, expected: Map<String, Int>): Boolean {
        if (expected.isEmpty()) return false
        while (true) {
            val current = state.value
            if (current[brand] != expected) return false
            if (state.compareAndSet(current, current - brand)) return true
        }
    }
}
