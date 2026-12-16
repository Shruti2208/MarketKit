package dev.marketkit.store.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import dev.marketkit.components.MkBadge
import dev.marketkit.components.MkBadgeTone
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.foundation.MarketKitTheme

@Composable
internal fun OrderConfirmation(receipt: DemoReceipt?, continueShopping: () -> Unit) {
    val spacing = MarketKitTheme.spacing
    val colors = MarketKitTheme.colors
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = MarketKitTheme.sizing.contentWidth).fillMaxSize()) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.md, vertical = spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                if (receipt == null) {
                    Text("Order details unavailable", Modifier.semantics { heading() }, style = MarketKitTheme.typography.headlineMedium)
                    Text("Return to the storefront to keep shopping.", color = colors.muted)
                } else {
                    ConfirmationHeader(receipt.reference)
                    OrderSummaryCard(receipt.summary, deliveryLabel = "${receipt.deliveryLabel} delivery", showItems = true)
                    MkCard(modifier = Modifier.fillMaxWidth(), outlined = true) {
                        Column(
                            Modifier.padding(spacing.md),
                            verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                        ) {
                            Text("${receipt.deliveryLabel} delivery", style = MarketKitTheme.typography.titleSmall)
                            Text("Estimated in ${receipt.deliveryEstimate}", color = colors.muted, style = MarketKitTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            Surface(color = colors.surface) {
                Column {
                    HorizontalDivider(color = colors.border)
                    MkButton(
                        "Continue shopping",
                        onClick = continueShopping,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.md, vertical = spacing.sm),
                        size = MkButtonSize.Large,
                        trailingIcon = { MkIcon(MkGlyph.Forward) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfirmationHeader(reference: String) {
    val spacing = MarketKitTheme.spacing
    val colors = MarketKitTheme.colors
    MkCard(tone = MkCardTone.Accent, modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
        Column(
            Modifier.fillMaxWidth().padding(spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Surface(shape = MarketKitTheme.shapes.panel, color = colors.action, contentColor = colors.onAction) {
                Box(Modifier.size(MarketKitTheme.sizing.touchTarget), contentAlignment = Alignment.Center) {
                    MkIcon(MkGlyph.Check)
                }
            }
            Text(
                "Demo order placed",
                Modifier.semantics { heading() },
                textAlign = TextAlign.Center,
                style = MarketKitTheme.typography.headlineMedium,
            )
            MkBadge("Order reference $reference", tone = MkBadgeTone.Neutral)
            Text("Simulation complete. No payment was taken.", textAlign = TextAlign.Center, style = MarketKitTheme.typography.bodyMedium)
        }
    }
}
