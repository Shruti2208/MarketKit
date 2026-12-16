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

fun MarketKitBrand.tokens(dark: Boolean): BrandTokens = when (this) {
    MarketKitBrand.Bloom -> BrandTokens(
        colors = if (dark) {
            SemanticColors(
                0x131B14, 0x1D281E, 0x29382A, 0xF4F3E7, 0xC0CEB9, 0xA8D6A6,
                0x113620, 0x344D33, 0xE5F2DB, 0x425541, 0x8BA184, 0xFFB4A9,
            )
        } else {
            SemanticColors(
                0xF6F5EB, 0xFFFEF7, 0xEEEDDC, 0x142419, 0x4F6050, 0x15552F,
                PrimitiveTokens.White, 0xE5EACF, 0x25412A, 0xDADFCC, 0x778770, 0xA22921,
            )
        },
        displayFamily = DisplayFamily.Serif,
        panelRadius = 20,
        controlRadius = 14,
        smallRadius = 10,
    )
    MarketKitBrand.Mono -> BrandTokens(
        colors = if (dark) {
            SemanticColors(
                0x151515, 0x202020, 0x292929, 0xF7F7F7, 0xC8C8C8, 0xF4F4F4,
                0x171717, 0x3A3A3A, 0xF5F5F5, 0x414141, 0x939393, 0xFFB4A9,
            )
        } else {
            SemanticColors(
                0xF4F4F5, 0xFEFEFE, 0xEAEAEC, 0x151515, 0x535357, 0x191919,
                PrimitiveTokens.White, 0xE5E5E7, PrimitiveTokens.Ink, 0xDCDCE0, 0x77777C, 0xA22921,
            )
        },
        displayFamily = DisplayFamily.Sans,
        panelRadius = 12,
        controlRadius = 8,
        smallRadius = 6,
    )
    MarketKitBrand.Volt -> BrandTokens(
        colors = if (dark) {
            SemanticColors(
                0x101831, 0x192544, 0x223358, 0xF2F5FF, 0xBFCDEF, 0xAFC5FF,
                0x082775, 0x2B4179, 0xE3EBFF, 0x344A78, 0x879DD1, 0xFFB4A9,
            )
        } else {
            SemanticColors(
                0xEBF1FF, 0xF8FAFF, 0xDDE7FC, 0x101D42, 0x455477, 0x073FD6,
                PrimitiveTokens.White, 0xD6E3FF, 0x102C73, 0xCBD8F4, 0x667AA6, 0xA22921,
            )
        },
        displayFamily = DisplayFamily.Sans,
        panelRadius = 18,
        controlRadius = 12,
        smallRadius = 9,
    )
}
