package dev.marketkit.store.basket

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.price

@Composable
internal fun DeliveryBanner(quote: BasketQuote) {
    val spacing = MarketKitTheme.spacing
    MkCard(tone = MkCardTone.Accent, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(spacing.md),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MkIcon(MkGlyph.Delivery)
            Text(
                if (quote.untilFreeDelivery == 0) "Your basket qualifies for free delivery"
                else "Spend ${price(quote.untilFreeDelivery)} more for free delivery",
                style = MarketKitTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
internal fun BasketSummary(
    quote: BasketQuote,
    deliveryFee: Int = quote.delivery,
    deliveryLabel: String = "Estimated delivery",
    showItems: Boolean = false,
) {
    val spacing = MarketKitTheme.spacing
    MkCard(tone = MkCardTone.Subtle, modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
        Column(
            Modifier.padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Text(
                "Order summary",
                style = MarketKitTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            if (showItems) {
                quote.lines.forEach { line ->
                    SummaryAmount("${line.quantity} × ${line.product.name}", price(line.total))
                }
                HorizontalDivider(color = MarketKitTheme.colors.border)
            }
            SummaryAmount("Subtotal", price(quote.subtotal))
            SummaryAmount(deliveryLabel, if (deliveryFee == 0) "Free" else price(deliveryFee))
            HorizontalDivider(color = MarketKitTheme.colors.border)
            SummaryAmount("Total", price(quote.subtotal + deliveryFee), prominent = true)
        }
    }
}

@Composable
private fun SummaryAmount(label: String, value: String, prominent: Boolean = false) {
    val typography = MarketKitTheme.typography
    val style = if (prominent) typography.titleMedium else typography.bodyMedium
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(MarketKitTheme.spacing.sm),
        verticalAlignment = Alignment.Top,
    ) {
        Text(label, Modifier.weight(1f), style = style)
        Text(value, textAlign = TextAlign.End, style = style)
    }
}
