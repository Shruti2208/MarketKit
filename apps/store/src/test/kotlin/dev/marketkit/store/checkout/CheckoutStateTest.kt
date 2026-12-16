package dev.marketkit.store.checkout

import dev.marketkit.store.basket.quoteBasket
import dev.marketkit.store.data.storefronts
import dev.marketkit.tokens.MarketKitBrand
import org.junit.Assert.assertEquals
import org.junit.Test

class CheckoutStateTest {
    @Test
    fun validatesRequiredFieldsEmailAndPostcode() {
        assertEquals(CheckoutField.entries.toSet(), validateCheckout(emptyMap()).keys)

        val valid = mapOf(
            CheckoutField.Name to "Alex Taylor",
            CheckoutField.Email to "alex@example.test",
            CheckoutField.Address to "10 Sample Street",
            CheckoutField.Town to "London",
            CheckoutField.Postcode to "sw1a 1aa",
        )
        assertEquals(emptySet<CheckoutField>(), validateCheckout(valid).keys)
        val invalid = valid + mapOf(CheckoutField.Email to "alex", CheckoutField.Postcode to "London")
        assertEquals(setOf(CheckoutField.Email, CheckoutField.Postcode), validateCheckout(invalid).keys)
    }

    @Test
    fun checkoutUsesBasketPricingAndTheSelectedDeliveryFee() {
        val products = storefronts.getValue(MarketKitBrand.Bloom).products
        val quote = quoteBasket(products, mapOf("avocado" to 1))
        assertEquals(700, CheckoutState(quote).total)
        assertEquals(1_000, CheckoutState(quote, delivery = CheckoutDelivery.Express).total)

        val freeStandard = quoteBasket(products, mapOf("avocado" to 8))
        assertEquals(2_800, CheckoutState(freeStandard).total)
        assertEquals(3_450, CheckoutState(freeStandard, delivery = CheckoutDelivery.Express).total)
    }
}
