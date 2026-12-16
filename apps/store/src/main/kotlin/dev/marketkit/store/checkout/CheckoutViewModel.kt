package dev.marketkit.store.checkout

import androidx.annotation.MainThread
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.marketkit.store.basket.BasketRepository
import dev.marketkit.store.basket.orderSummary
import dev.marketkit.store.basket.quoteBasket
import dev.marketkit.store.data.storefronts
import dev.marketkit.store.order.DemoReceipt
import dev.marketkit.tokens.MarketKitBrand
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

internal class CheckoutViewModel(
    private val brand: MarketKitBrand,
    private val baskets: BasketRepository,
) : ViewModel() {
    private data class Draft(
        val fields: CheckoutFields = emptyMap(),
        val delivery: CheckoutDelivery = CheckoutDelivery.Standard,
        val validationAttempt: Int = 0,
        val basketChanged: Boolean = false,
        val completed: Boolean = false,
    )

    private val products = storefronts.getValue(brand).products
    private val draft = MutableStateFlow(Draft())
    val ui = combine(draft, baskets.baskets) { form, allBaskets ->
        toUiState(form, allBaskets[brand].orEmpty())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, toUiState(draft.value, baskets.baskets.value[brand].orEmpty()))

    fun edit(field: CheckoutField, value: String) {
        draft.update { it.copy(fields = it.fields + (field to value)) }
    }

    fun selectDelivery(delivery: CheckoutDelivery) {
        draft.update { it.copy(delivery = delivery) }
    }

    @MainThread
    fun placeDemoOrder(reviewed: CheckoutState): DemoReceipt? {
        val form = draft.value
        if (form.completed || reviewed.quote.lines.isEmpty()) return null
        if (validateCheckout(form.fields).isNotEmpty()) {
            draft.value = form.copy(validationAttempt = form.validationAttempt + 1)
            return null
        }
        val quantities = reviewed.quote.lines.associate { it.product.id to it.quantity }
        val reference = "MK-" + UUID.randomUUID().toString().take(8).uppercase(Locale.ROOT)
        val receipt = DemoReceipt(
            reference = reference,
            summary = reviewed.quote.orderSummary(reviewed.deliveryFee),
            deliveryLabel = form.delivery.label,
            deliveryEstimate = form.delivery.estimate,
        )
        if (form.delivery != reviewed.delivery || !baskets.complete(brand, quantities)) {
            draft.value = form.copy(basketChanged = true)
            return null
        }
        draft.value = Draft(completed = true)
        return receipt
    }

    private fun toUiState(form: Draft, quantities: Map<String, Int>) = CheckoutState(
        quote = quoteBasket(products, quantities),
        fields = form.fields,
        delivery = form.delivery,
        errors = if (form.validationAttempt > 0) validateCheckout(form.fields) else emptyMap(),
        validationAttempt = form.validationAttempt,
        basketChanged = form.basketChanged,
    )
}
