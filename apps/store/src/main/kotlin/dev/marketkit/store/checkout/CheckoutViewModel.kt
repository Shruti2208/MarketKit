package dev.marketkit.store.checkout

import androidx.annotation.MainThread
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.marketkit.store.basket.BasketRepository
import dev.marketkit.store.basket.quoteBasket
import dev.marketkit.store.data.storefronts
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
        val receipt: DemoReceipt? = null,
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
    fun placeDemoOrder(reviewed: CheckoutState) {
        val form = draft.value
        if (form.receipt != null || reviewed.quote.lines.isEmpty()) return
        if (validateCheckout(form.fields).isNotEmpty()) {
            draft.value = form.copy(validationAttempt = form.validationAttempt + 1)
            return
        }
        val quantities = reviewed.quote.lines.associate { it.product.id to it.quantity }
        val reference = "MK-" + UUID.randomUUID().toString().take(8).uppercase(Locale.ROOT)
        val receipt = DemoReceipt(reference, reviewed.total, form.delivery)
        if (form.delivery != reviewed.delivery || !baskets.complete(brand, quantities)) {
            draft.value = form.copy(basketChanged = true)
            return
        }
        draft.value = Draft(receipt = receipt)
    }

    private fun toUiState(form: Draft, quantities: Map<String, Int>) = CheckoutState(
        quote = quoteBasket(products, quantities),
        fields = form.fields,
        delivery = form.delivery,
        errors = if (form.validationAttempt > 0) validateCheckout(form.fields) else emptyMap(),
        validationAttempt = form.validationAttempt,
        basketChanged = form.basketChanged,
        receipt = form.receipt,
    )
}
