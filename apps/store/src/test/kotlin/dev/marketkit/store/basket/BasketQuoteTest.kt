package dev.marketkit.store.basket

import dev.marketkit.store.data.Product
import org.junit.Assert.assertEquals
import org.junit.Test

class BasketQuoteTest {
    @Test
    fun usesIntegerPenceForLineTotalsAndDelivery() {
        val quote = quoteBasket(listOf(product("avocado", 350), product("tomato", 180)), mapOf("avocado" to 2, "tomato" to 1))

        assertEquals(listOf(700, 180), quote.lines.map(BasketLine::total))
        assertEquals(880, quote.subtotal)
        assertEquals(350, quote.delivery)
        assertEquals(1_230, quote.total)
        assertEquals(1_620, quote.untilFreeDelivery)
    }

    @Test
    fun deliveryBecomesFreeAtTheThreshold() {
        val atThreshold = quoteBasket(listOf(product("tee", 2_500)), mapOf("tee" to 1))
        val belowThreshold = quoteBasket(listOf(product("tee", 2_499)), mapOf("tee" to 1))

        assertEquals(0, atThreshold.delivery)
        assertEquals(2_500, atThreshold.total)
        assertEquals(0, atThreshold.untilFreeDelivery)
        assertEquals(350, belowThreshold.delivery)
        assertEquals(1, belowThreshold.untilFreeDelivery)
    }

    @Test
    fun emptyBasketAndUnknownProductsHaveNoDeliveryCharge() {
        val quote = quoteBasket(listOf(product("avocado", 350)), mapOf("avocado" to 0, "old-product" to 1))

        assertEquals(emptyList<BasketLine>(), quote.lines)
        assertEquals(0, quote.total)
        assertEquals(0, quote.delivery)
    }

    private fun product(id: String, pence: Int) = Product(id, id, "Pack", "Sample", pence, image = 0)
}
