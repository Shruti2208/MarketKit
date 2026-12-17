package dev.marketkit.tokens

/** The available storefront identities. The same component APIs serve every brand. */
enum class MarketKitBrand { Bloom, Mono, Volt }

enum class DisplayFamily { Serif, Sans }

/** Opaque sRGB colors stored as RGB integers so the token layer stays Android-free. */
data class SemanticColors(
    val background: Int,
    val surface: Int,
    val subtle: Int,
    val text: Int,
    val muted: Int,
    val action: Int,
    val onAction: Int,
    val accent: Int,
    val onAccent: Int,
    val border: Int,
    val controlOutline: Int,
    val error: Int,
)

data class BrandTokens(
    val colors: SemanticColors,
    val displayFamily: DisplayFamily,
    val panelRadius: Int,
    val controlRadius: Int,
    val smallRadius: Int,
)

object PrimitiveTokens {
    const val White = 0xFFFFFF
    const val Ink = 0x171717
    const val Space1 = 4
    const val Space2 = 8
    const val Space3 = 12
    const val Space4 = 16
    const val Space5 = 24
    const val Space6 = 32
    const val TouchTarget = 48
    const val IconSmall = 18
    const val IconRegular = 24
}

object ComponentTokens {
    const val ButtonSmall = PrimitiveTokens.TouchTarget
    const val ButtonMedium = 52
    const val ButtonLarge = 56
    const val FieldMinimum = 56
    const val Stroke = 1
    const val ButtonWeight = 600
}

fun MarketKitBrand.tokens(dark: Boolean): BrandTokens {
    val colors = generatedBrandColors(dark)
    return when (this) {
        MarketKitBrand.Bloom -> BrandTokens(
            colors = colors,
            displayFamily = DisplayFamily.Serif,
            panelRadius = 20,
            controlRadius = 14,
            smallRadius = 10,
        )
        MarketKitBrand.Mono -> BrandTokens(
            colors = colors,
            displayFamily = DisplayFamily.Sans,
            panelRadius = 12,
            controlRadius = 8,
            smallRadius = 6,
        )
        MarketKitBrand.Volt -> BrandTokens(
            colors = colors,
            displayFamily = DisplayFamily.Sans,
            panelRadius = 18,
            controlRadius = 12,
            smallRadius = 9,
        )
    }
}
