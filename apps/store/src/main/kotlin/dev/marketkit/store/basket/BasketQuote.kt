package dev.marketkit.store.basket

import dev.marketkit.store.data.Product
import dev.marketkit.store.order.OrderLine
import dev.marketkit.store.order.OrderSummary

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

internal fun BasketQuote.orderSummary(deliveryFee: Int = delivery): OrderSummary =
    OrderSummary(
        lines = lines.map { OrderLine(it.product.name, it.quantity, it.product.pence) },
        deliveryFee = deliveryFee,
    )
