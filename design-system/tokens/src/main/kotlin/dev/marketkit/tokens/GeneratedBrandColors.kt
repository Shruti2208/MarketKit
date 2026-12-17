// Generated from brand-colors.json by generateBrandColors. Do not edit.
package dev.marketkit.tokens

internal fun MarketKitBrand.generatedBrandColors(dark: Boolean): SemanticColors = when (this) {
    MarketKitBrand.Bloom -> if (dark) bloomDarkColors else bloomLightColors
    MarketKitBrand.Mono -> if (dark) monoDarkColors else monoLightColors
    MarketKitBrand.Volt -> if (dark) voltDarkColors else voltLightColors
}

private val bloomLightColors = SemanticColors(
    background = 0xF6F5EB,
    surface = 0xFFFEF7,
    subtle = 0xEEEDDC,
    text = 0x142419,
    muted = 0x4F6050,
    action = 0x15552F,
    onAction = 0xFFFFFF,
    accent = 0xE5EACF,
    onAccent = 0x25412A,
    border = 0xDADFCC,
    controlOutline = 0x778770,
    error = 0xA22921,
)

private val bloomDarkColors = SemanticColors(
    background = 0x131B14,
    surface = 0x1D281E,
    subtle = 0x29382A,
    text = 0xF4F3E7,
    muted = 0xC0CEB9,
    action = 0xA8D6A6,
    onAction = 0x113620,
    accent = 0x344D33,
    onAccent = 0xE5F2DB,
    border = 0x425541,
    controlOutline = 0x8BA184,
    error = 0xFFB4A9,
)

private val monoLightColors = SemanticColors(
    background = 0xF4F4F5,
    surface = 0xFEFEFE,
    subtle = 0xEAEAEC,
    text = 0x151515,
    muted = 0x535357,
    action = 0x191919,
    onAction = 0xFFFFFF,
    accent = 0xE5E5E7,
    onAccent = 0x171717,
    border = 0xDCDCE0,
    controlOutline = 0x77777C,
    error = 0xA22921,
)

private val monoDarkColors = SemanticColors(
    background = 0x151515,
    surface = 0x202020,
    subtle = 0x292929,
    text = 0xF7F7F7,
    muted = 0xC8C8C8,
    action = 0xF4F4F4,
    onAction = 0x171717,
    accent = 0x3A3A3A,
    onAccent = 0xF5F5F5,
    border = 0x414141,
    controlOutline = 0x939393,
    error = 0xFFB4A9,
)

private val voltLightColors = SemanticColors(
    background = 0xEBF1FF,
    surface = 0xF8FAFF,
    subtle = 0xDDE7FC,
    text = 0x101D42,
    muted = 0x455477,
    action = 0x073FD6,
    onAction = 0xFFFFFF,
    accent = 0xD6E3FF,
    onAccent = 0x102C73,
    border = 0xCBD8F4,
    controlOutline = 0x667AA6,
    error = 0xA22921,
)

private val voltDarkColors = SemanticColors(
    background = 0x101831,
    surface = 0x192544,
    subtle = 0x223358,
    text = 0xF2F5FF,
    muted = 0xBFCDEF,
    action = 0xAFC5FF,
    onAction = 0x082775,
    accent = 0x2B4179,
    onAccent = 0xE3EBFF,
    border = 0x344A78,
    controlOutline = 0x879DD1,
    error = 0xFFB4A9,
)
