package dev.marketkit.store.basket

import dev.marketkit.store.data.Product

internal const val FreeDeliveryThreshold = 2_500
internal const val StandardDelivery = 350

internal data class BasketLine(val product: Product, val quantity: Int) {
    val total: Int get() = product.pence * quantity
}

internal data class BasketQuote(val lines: List<BasketLine>) {
    val subtotal: Int = lines.sumOf(BasketLine::total)
    val delivery: Int = if (lines.isEmpty() || subtotal >= FreeDeliveryThreshold) 0 else StandardDelivery
    val total: Int = subtotal + delivery
    val untilFreeDelivery: Int = (FreeDeliveryThreshold - subtotal).coerceAtLeast(0)
}

internal fun quoteBasket(products: List<Product>, quantities: Map<String, Int>): BasketQuote =
    BasketQuote(products.mapNotNull { product ->
        val quantity = quantities[product.id] ?: 0
        if (quantity > 0) BasketLine(product, quantity) else null
    })
