package dev.marketkit.store.checkout

import dev.marketkit.store.basket.BasketQuote

internal enum class CheckoutField(val label: String) {
    Name("Full name"),
    Email("Email address"),
    Address("Street address"),
    Town("Town or city"),
    Postcode("Postcode"),
}

internal typealias CheckoutFields = Map<CheckoutField, String>

private val EmailAddress = Regex("""[^\s@]+@[^\s@]+\.[^\s@]+""")
private val PostcodeCharacters = Regex("""[A-Za-z0-9]{5,7}""")

internal fun validateCheckout(fields: CheckoutFields): Map<CheckoutField, String> = buildMap {
    for (field in CheckoutField.entries) {
        val value = fields[field].orEmpty().trim()
        val problem = when {
            value.isEmpty() -> "Enter your ${field.label.lowercase()}."
            field == CheckoutField.Email && !EmailAddress.matches(value) -> "Enter a valid email address."
            field == CheckoutField.Postcode && !isPostcode(value) -> "Enter a UK postcode, such as SW1A 1AA."
            else -> null
        }
        if (problem != null) put(field, problem)
    }
}

private fun isPostcode(value: String): Boolean {
    val compact = value.filterNot(Char::isWhitespace)
    return PostcodeCharacters.matches(compact) && compact.any(Char::isLetter) && compact.any(Char::isDigit)
}

internal enum class CheckoutDelivery(val label: String, val estimate: String) {
    Standard("Standard", "3–5 working days"),
    Express("Express", "1–2 working days");

    fun fee(quote: BasketQuote): Int = when {
        quote.lines.isEmpty() -> 0
        this == Standard -> quote.delivery
        else -> 650
    }
}

internal data class DemoReceipt(val reference: String, val total: Int, val delivery: CheckoutDelivery)

internal data class CheckoutState(
    val quote: BasketQuote,
    val fields: CheckoutFields = emptyMap(),
    val delivery: CheckoutDelivery = CheckoutDelivery.Standard,
    val errors: Map<CheckoutField, String> = emptyMap(),
    val validationAttempt: Int = 0,
    val basketChanged: Boolean = false,
    val receipt: DemoReceipt? = null,
) {
    val deliveryFee: Int get() = delivery.fee(quote)
    val total: Int get() = quote.subtotal + deliveryFee
}
