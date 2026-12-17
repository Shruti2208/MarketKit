# MkButton in Figma and Compose

Use one Figma component set named **MkButton**. Match its properties to [the shared Compose button](../../design-system/components/src/main/kotlin/dev/marketkit/components/Components.kt). Each visual option uses the same `MkButton` function.

## 1. Choose the emphasis

Create a Figma variant property named **Emphasis** with these values. Set **Primary** as the default.

| Figma Emphasis | Compose argument | Appearance and use |
| --- | --- | --- |
| Primary | `MkButtonVariant.Primary` | Filled with the theme’s `action` colour and `onAction` label. Use for the main action, such as Continue. |
| Secondary | `MkButtonVariant.Secondary` | Transparent with a `controlOutline` border and an `action` label. Use for a supporting action, such as Edit basket. |
| Tertiary | `MkButtonVariant.Tertiary` | Transparent with an `action` label. Use for a low-emphasis action, such as Cancel. |

## 2. Set the size and label

| Figma property | Values | Compose argument |
| --- | --- | --- |
| **Size** · variant | Small, Medium, Large | `MkButtonSize.Small` (48 dp), `MkButtonSize.Medium` (52 dp, default), `MkButtonSize.Large` (56 dp) |
| **Label** · text | The action label | `text = "Continue"` |
| **State** · variant | Default, Disabled, Loading | Default uses `enabled = true, loading = false`. Disabled uses `enabled = false`. Loading uses `loading = true`. |

The sizes are minimum heights. In Figma, use Auto Layout so the button can grow for longer labels. In Compose, use a localized `loadingDescription` if the default announcement needs to change. Loading keeps the label visible, shows a spinner and blocks clicks. The caller supplies `onClick` in Compose.

Keep the component properties consistent for Bloom, Mono and Volt. Apply each brand and appearance through semantic colour roles and the control shape, using the [brand colour JSON](../../design-system/tokens/brand-colors.json) and [Compose theme](../../design-system/foundation/src/main/kotlin/dev/marketkit/foundation/MarketKitTheme.kt) as references.

## 3. Use the same choices in Compose

Place the buttons within `MarketKitTheme` so they inherit the active brand and appearance.

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import dev.marketkit.components.MkButton
import dev.marketkit.components.MkButtonSize
import dev.marketkit.components.MkButtonVariant

@Composable
fun BasketActions(onContinue: () -> Unit, onEdit: () -> Unit, onCancel: () -> Unit) {
    Column {
        MkButton(
            text = "Continue",
            onClick = onContinue,
            variant = MkButtonVariant.Primary,
            size = MkButtonSize.Large,
        )
        MkButton(
            text = "Edit basket",
            onClick = onEdit,
            variant = MkButtonVariant.Secondary,
            size = MkButtonSize.Medium,
        )
        MkButton(
            text = "Cancel",
            onClick = onCancel,
            variant = MkButtonVariant.Tertiary,
            size = MkButtonSize.Small,
        )
    }
}
```

## See the variants in Studio

Open **MarketKit Studio → Browse components**, search for **MkButton**, and expand the result. Its live example shows Primary, Secondary and Tertiary at Small size. Switch brand and appearance to see how those same three choices inherit the theme. The screenshot baselines show the button row in [Bloom light](../../apps/studio/src/screenshotTestDefaultDebug/reference/dev/marketkit/studio/screenshot/SharedComponentsScreenshotKt/BloomLight_520475b0_0.png), [Mono dark](../../apps/studio/src/screenshotTestDefaultDebug/reference/dev/marketkit/studio/screenshot/SharedComponentsScreenshotKt/MonoDark_ceb9d203_0.png) and [Volt light](../../apps/studio/src/screenshotTestDefaultDebug/reference/dev/marketkit/studio/screenshot/SharedComponentsScreenshotKt/VoltLight_520475b0_0.png).

The mapping is documented in this repository. A live Dev Mode snippet uses [Figma Code Connect](https://github.com/figma/code-connect) and needs the link to the actual **MkButton** component set.
