package dev.marketkit.studio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import dev.marketkit.components.MkBadge
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkButtonVariant
import dev.marketkit.components.MkCard
import dev.marketkit.components.MkCardTone
import dev.marketkit.components.MkGlyph
import dev.marketkit.components.MkIcon
import dev.marketkit.components.MkTextField
import dev.marketkit.foundation.MarketKitTheme
import dev.marketkit.studio.PreviewMode
import dev.marketkit.tokens.MarketKitBrand
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun ComponentSampler(brand: MarketKitBrand, mode: PreviewMode) {
    var input by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf<String?>(null) }
    var showError by rememberSaveable { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val spacing = MarketKitTheme.spacing

    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Text(
            "Component preview",
            style = MarketKitTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        MkCard(outlined = true, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text("${brand.name} · ${mode.name}", style = MarketKitTheme.typography.headlineMedium)
                MkBadge(result?.let { "Applied: $it" } ?: "Ready to preview", modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                MkTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        showError = false
                    },
                    label = "Preview label",
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth(),
                    error = if (showError) "Enter a preview label." else null,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    MkButton(
                        text = "Apply label",
                        onClick = {
                            val label = input.trim()
                            showError = label.isEmpty()
                            if (!showError) result = label
                        },
                        size = MkButtonSize.Small,
                        leadingIcon = { MkIcon(MkGlyph.Check, Modifier.sizeIn(maxWidth = MarketKitTheme.sizing.smallIcon, maxHeight = MarketKitTheme.sizing.smallIcon)) },
                    )
                    MkButton(
                        text = "Reset",
                        onClick = {
                            input = ""
                            result = null
                            showError = false
                        },
                        variant = MkButtonVariant.Secondary,
                        size = MkButtonSize.Small,
                    )
                }
            }
        }
        MkCard(tone = MkCardTone.Subtle, modifier = Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Text("Button states", style = MarketKitTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    MkButton(
                        text = "Try loading",
                        onClick = {
                            loading = true
                            scope.launch {
                                try {
                                    delay(1_200)
                                } finally {
                                    loading = false
                                }
                            }
                        },
                        variant = MkButtonVariant.Tertiary,
                        size = MkButtonSize.Small,
                        loading = loading,
                    )
                    MkButton("Unavailable", {}, size = MkButtonSize.Small, enabled = false)
                }
            }
        }
    }
}
