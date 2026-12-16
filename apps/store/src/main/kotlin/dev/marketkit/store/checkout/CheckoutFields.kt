package dev.marketkit.store.checkout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkFilterChip
import dev.marketkit.components.MkTextField
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.store.data.price

@Composable
internal fun CheckoutContactFields(state: CheckoutState, edit: (CheckoutField, String) -> Unit) {
    CheckoutSection("Contact details") {
        CheckoutTextField(CheckoutField.Name, state, edit)
        CheckoutTextField(CheckoutField.Email, state, edit)
    }
}

@Composable
internal fun CheckoutAddressFields(state: CheckoutState, edit: (CheckoutField, String) -> Unit) {
    CheckoutSection("Delivery address") {
        Text("United Kingdom", style = MarketKitTheme.typography.bodyMedium, color = MarketKitTheme.colors.muted)
        CheckoutTextField(CheckoutField.Address, state, edit)
        CheckoutTextField(CheckoutField.Town, state, edit)
        CheckoutTextField(CheckoutField.Postcode, state, edit)
    }
}

@Composable
internal fun CheckoutDeliveryOptions(state: CheckoutState, select: (CheckoutDelivery) -> Unit) {
    val spacing = MarketKitTheme.spacing
    CheckoutSection("Delivery options") {
        FlowRow(
            Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            CheckoutDelivery.entries.forEach { option ->
                val fee = option.fee(state.quote)
                val cost = if (fee == 0) "Free" else price(fee)
                MkFilterChip(
                    label = "${option.label} · $cost",
                    selected = option == state.delivery,
                    onClick = { select(option) },
                )
            }
        }
        Text(
            "Estimated delivery in ${state.delivery.estimate}",
            color = MarketKitTheme.colors.muted,
            style = MarketKitTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun CheckoutSection(title: String, content: @Composable () -> Unit) {
    val spacing = MarketKitTheme.spacing
    MkCard(modifier = Modifier.fillMaxWidth(), outlined = true) {
        Column(Modifier.fillMaxWidth().padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Text(title, Modifier.semantics { heading() }, style = MarketKitTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun CheckoutTextField(field: CheckoutField, state: CheckoutState, edit: (CheckoutField, String) -> Unit) {
    val keyboard = when (field) {
        CheckoutField.Email -> KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
        CheckoutField.Postcode -> KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Done)
        else -> KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
    }
    MkTextField(
        value = state.fields[field].orEmpty(),
        onValueChange = { edit(field, it) },
        label = field.label,
        modifier = Modifier.fillMaxWidth(),
        error = state.errors[field],
        keyboardOptions = keyboard,
    )
}
