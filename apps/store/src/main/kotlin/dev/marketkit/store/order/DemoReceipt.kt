package dev.marketkit.store.order

import java.io.Serializable

internal data class OrderLine(
    val name: String,
    val quantity: Int,
    val unitPrice: Int,
) : Serializable {
    val total: Int get() = unitPrice * quantity
}

internal data class OrderSummary(
    val lines: List<OrderLine>,
    val deliveryFee: Int,
) : Serializable {
    val subtotal: Int get() = lines.sumOf(OrderLine::total)
    val total: Int get() = subtotal + deliveryFee
}

/** The reviewed order snapshot. Contact and address fields never enter this saved route state. */
internal data class DemoReceipt(
    val reference: String,
    val summary: OrderSummary,
    val deliveryLabel: String,
    val deliveryEstimate: String,
) : Serializable
