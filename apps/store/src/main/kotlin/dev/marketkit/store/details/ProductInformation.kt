package dev.marketkit.store.details

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import dev.marketkit.components.MkBadge
import dev.marketkit.components.MkBadgeTone
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.components.MkQuantityStepper
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.Product
import dev.marketkit.store.data.ProductDescription
import dev.marketkit.store.data.price

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProductInformation(
    product: Product,
    description: ProductDescription,
    quantity: Int,
    available: Int,
    changeQuantity: (Int) -> Unit,
) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    val typography = MarketKitTheme.typography
    val largeText = LocalDensity.current.fontScale >= 1.5f
    var expanded by rememberSaveable(product.id) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
            Text(product.name, style = typography.headlineMedium, modifier = Modifier.semantics { heading() })
            Text(product.detail, style = typography.bodyLarge, color = colors.muted)
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Column(Modifier.align(Alignment.CenterVertically), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(price(product.pence), style = typography.headlineMedium, color = colors.action)
                if (product.unitsPerPack > 1 && product.pence % product.unitsPerPack == 0) {
                    Text("${price(product.pence / product.unitsPerPack)} each", style = typography.bodyMedium, color = colors.muted)
                }
            }
            MkQuantityStepper(
                value = quantity,
                onValueChange = changeQuantity,
                modifier = Modifier.align(Alignment.CenterVertically),
                range = 1..available.coerceAtLeast(1),
                enabled = available > 0,
            )
        }
        MkBadge(
            text = when {
                product.stock == 0 -> "Out of stock"
                available == 0 -> "All available units are in your basket"
                else -> "In stock"
            },
            tone = if (available > 0) MkBadgeTone.Accent else MkBadgeTone.Neutral,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
            maxItemsInEachRow = if (largeText) 1 else 3,
        ) {
            description.highlights.forEach { highlight ->
                MkCard(Modifier.weight(1f).fillMaxRowHeight(), tone = MkCardTone.Subtle) {
                    Column(
                        Modifier.fillMaxWidth().padding(spacing.sm),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                    ) {
                        MkIcon(MkGlyph.Check, tint = colors.action)
                        Text(highlight, style = typography.bodyMedium, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        HorizontalDivider(color = colors.border)
        Column {
            Row(
                Modifier.fillMaxWidth()
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .semantics { stateDescription = if (expanded) "Expanded" else "Collapsed" }
                    .heightIn(min = MarketKitTheme.sizing.touchTarget).padding(vertical = spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text("Product details", Modifier.weight(1f), style = typography.titleSmall)
                MkIcon(MkGlyph.Chevron, Modifier.rotate(if (expanded) 180f else 0f))
            }
            if (expanded) Text(description.text, style = typography.bodyLarge, color = colors.muted)
        }
    }
}
