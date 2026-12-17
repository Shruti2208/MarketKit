package dev.marketkit.studio.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.studio.PreviewMode

@Preview(name = "MCP delivery summary", widthDp = 393, heightDp = 520)
@Composable
private fun McpDeliverySummaryPreview(@PreviewParameter(StudioPreviewThemes::class) theme: StudioPreviewTheme) {
    MarketKitTheme(brand = theme.brand, darkTheme = theme.mode == PreviewMode.Dark) {
        var continued by rememberSaveable { mutableStateOf(false) }
        DeliverySummary(continued = continued, onContinue = { continued = true })
    }
}

@Composable
private fun DeliverySummary(continued: Boolean, onContinue: () -> Unit) {
    val spacing = MarketKitTheme.spacing
    val colors = MarketKitTheme.colors
    val typography = MarketKitTheme.typography

    Surface(modifier = Modifier.fillMaxSize(), color = colors.background, contentColor = colors.text) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Text("Delivery summary", style = typography.headlineMedium)
            MkCard(modifier = Modifier.fillMaxWidth(), tone = MkCardTone.Subtle) {
                Column(
                    modifier = Modifier.padding(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                ) {
                    Text("Standard delivery", style = typography.titleMedium)
                    Text("Arrives in 2–3 working days", style = typography.bodyMedium)
                }
            }
            if (continued) {
                Text("Delivery option confirmed", style = typography.bodyLarge)
            } else {
                MkButton(text = "Continue", onClick = onContinue, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
