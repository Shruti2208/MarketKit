package dev.marketkit.store.order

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
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.price

@Composable
internal fun OrderSummaryCard(
    summary: OrderSummary,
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
                summary.lines.forEach { line ->
                    SummaryAmount("${line.quantity} × ${line.name}", price(line.total))
                }
                HorizontalDivider(color = MarketKitTheme.colors.border)
            }
            SummaryAmount("Subtotal", price(summary.subtotal))
            SummaryAmount(deliveryLabel, if (summary.deliveryFee == 0) "Free" else price(summary.deliveryFee))
            HorizontalDivider(color = MarketKitTheme.colors.border)
            SummaryAmount("Total", price(summary.total), prominent = true)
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
