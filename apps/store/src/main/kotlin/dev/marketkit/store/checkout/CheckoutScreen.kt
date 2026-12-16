package dev.marketkit.store.checkout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import dev.marketkit.components.MkBadge
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.components.MkIconButton
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.basket.BasketSummary
import dev.marketkit.store.data.price

@Composable
internal fun CheckoutScreen(
    state: CheckoutState,
    back: () -> Unit,
    edit: (CheckoutField, String) -> Unit,
    selectDelivery: (CheckoutDelivery) -> Unit,
    placeDemoOrder: () -> Unit,
    continueShopping: () -> Unit,
) {
    val spacing = MarketKitTheme.spacing
    val scroll = rememberScrollState()
    val receipt = state.receipt
    val canSubmit = receipt == null && state.quote.lines.isNotEmpty()
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(state.validationAttempt, state.basketChanged, receipt) {
        if (state.errors.isNotEmpty() || state.basketChanged || receipt != null) scroll.scrollTo(0)
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = MarketKitTheme.sizing.contentWidth).fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = spacing.xs, vertical = spacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MkIconButton(MkGlyph.Back, "Back from checkout", back)
                Text("Checkout", Modifier.semantics { heading() }, style = MarketKitTheme.typography.headlineMedium)
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)
                    .padding(horizontal = spacing.md, vertical = spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                when {
                    receipt != null -> DemoOrderResult(receipt, continueShopping)
                    !canSubmit -> CheckoutNotice("Your basket is empty", "Add a product to start a demo order.", back)
                    else -> {
                        DemoPaymentNote()
                        if (state.errors.isNotEmpty()) {
                            CheckoutNotice("Check your details", "Review the highlighted fields to continue.")
                        }
                        if (state.basketChanged) {
                            CheckoutNotice("Your order changed", "Review the updated order summary before trying again.")
                        }
                        CheckoutContactFields(state, edit)
                        CheckoutAddressFields(state, edit)
                        CheckoutDeliveryOptions(state, selectDelivery)
                        BasketSummary(state.quote, deliveryFee = state.deliveryFee, deliveryLabel = "Delivery", showItems = true)
                    }
                }
            }
            if (canSubmit) {
                CheckoutFooter(state.total) {
                    focus.clearFocus()
                    keyboard?.hide()
                    placeDemoOrder()
                }
            }
        }
    }
}

@Composable
private fun DemoPaymentNote() {
    val spacing = MarketKitTheme.spacing
    MkCard(tone = MkCardTone.Accent, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(spacing.md),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MkIcon(MkGlyph.Lock)
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text("Simulated payment", style = MarketKitTheme.typography.titleSmall)
                Text("Use sample contact and address details. No charge will be made.", style = MarketKitTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun CheckoutNotice(title: String, message: String, back: (() -> Unit)? = null) {
    val spacing = MarketKitTheme.spacing
    MkCard(tone = MkCardTone.Subtle, modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
        Column(
            Modifier.padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Text(title, Modifier.semantics { heading() }, style = MarketKitTheme.typography.titleMedium)
            Text(message, style = MarketKitTheme.typography.bodyMedium)
            if (back != null) MkButton("Back to basket", back)
        }
    }
}

@Composable
private fun CheckoutFooter(total: Int, submit: () -> Unit) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    Surface(color = colors.surface) {
        Column {
            HorizontalDivider(color = colors.border)
            Column(
                Modifier.fillMaxWidth().padding(horizontal = spacing.md, vertical = spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Row(
                    Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    Text("Order total", Modifier.weight(1f), style = MarketKitTheme.typography.titleMedium)
                    Text(price(total), style = MarketKitTheme.typography.titleMedium)
                }
                MkButton("Place demo order", submit, Modifier.fillMaxWidth(), size = MkButtonSize.Large)
            }
        }
    }
}

@Composable
private fun DemoOrderResult(receipt: DemoReceipt, continueShopping: () -> Unit) {
    val spacing = MarketKitTheme.spacing
    MkCard(tone = MkCardTone.Subtle, modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
        Column(
            Modifier.padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            MkBadge("Simulation complete")
            Text("Demo order placed", Modifier.semantics { heading() }, style = MarketKitTheme.typography.headlineMedium)
            Text("Order reference ${receipt.reference}", style = MarketKitTheme.typography.bodyLarge)
            Text("${receipt.delivery.label} delivery · ${price(receipt.total)}", style = MarketKitTheme.typography.bodyMedium)
            MkButton("Continue shopping", continueShopping, Modifier.fillMaxWidth())
        }
    }
}
