package dev.marketkit.store.basket

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIconButton
import dev.marketkit.components.MkQuantityStepper
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.price

@Composable
internal fun BasketItem(line: BasketLine, changeQuantity: (Int) -> Unit, remove: () -> Unit) {
    val colors = MarketKitTheme.colors
    val spacing = MarketKitTheme.spacing
    val typography = MarketKitTheme.typography
    val product = line.product
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Image(
            painterResource(product.image),
            contentDescription = null,
            modifier = Modifier.size(MarketKitTheme.sizing.thumbnail).clip(MarketKitTheme.shapes.control),
            contentScale = ContentScale.Crop,
        )
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(product.name, style = typography.titleMedium)
                    Text(product.detail, color = colors.muted, style = typography.bodyMedium)
                }
                BasketItemMenu(product.name, remove)
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Text(
                    price(line.total),
                    modifier = Modifier.align(Alignment.CenterVertically),
                    style = typography.titleMedium,
                )
                MkQuantityStepper(
                    value = line.quantity,
                    onValueChange = changeQuantity,
                    range = 1..product.stock,
                    decreaseLabel = "Decrease quantity for ${product.name}",
                    increaseLabel = "Increase quantity for ${product.name}",
                    quantityLabel = "Quantity for ${product.name}: ${line.quantity}",
                )
            }
        }
    }
}

@Composable
private fun BasketItemMenu(productName: String, remove: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        MkIconButton(MkGlyph.More, "Options for $productName", { expanded = true })
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MarketKitTheme.colors.surface,
            shape = MarketKitTheme.shapes.control,
        ) {
            DropdownMenuItem(
                text = { Text("Remove $productName") },
                onClick = {
                    expanded = false
                    remove()
                },
            )
        }
    }
}
