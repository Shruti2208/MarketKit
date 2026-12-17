export const metadataVersion = 1;
export const libraryVersion = "0.1.0";

export const accessibility = [
  { topic: "Touch targets", guidance: "Keep interactive targets at least 48 dp and give adjacent actions space." },
  { topic: "Naming", guidance: "Label icon-only actions by purpose. Hide decorative glyphs from TalkBack." },
  { topic: "Text scaling", guidance: "Use theme typography, allow text to wrap, and check layouts at 200% font scale." },
  { topic: "Contrast", guidance: "Use semantic foreground and background pairs. Check contrast for Bloom, Mono and Volt in both appearances." },
  { topic: "State and feedback", guidance: "Convey selection, loading and errors through semantics and readable text as well as color." },
  { topic: "Verification", guidance: "Check traversal and announcements with TalkBack and exercise both light and dark mode." },
];

export const designTokens = {
  themeImport: "dev.marketkit.foundation.MarketKitTheme",
  brandImport: "dev.marketkit.tokens.MarketKitBrand",
  brands: ["Bloom", "Mono", "Volt"],
  appearances: ["light", "dark"],
  usage: "Wrap UI in MarketKitTheme. Read values through the named theme accessors so they follow the selected brand and appearance.",
  colors: {
    background: "Screen background",
    surface: "Content surfaces",
    subtle: "Quiet emphasis",
    text: "Default text on neutral surfaces",
    muted: "Secondary text on neutral surfaces",
    action: "Prominent actions",
    onAction: "Content on action",
    accent: "Accent surface",
    onAccent: "Content on accent",
    border: "Dividers and panel outlines",
    controlOutline: "Interactive control outline",
    error: "Validation and error feedback",
  },
  spacingDp: { xxs: 4, xs: 8, sm: 12, md: 16, lg: 24, xl: 32 },
  sizingDp: { touchTarget: 48, icon: 24, smallIcon: 18, contentWidth: 760, productWidth: 156, thumbnail: 72, stroke: 1 },
  shapeRoles: ["panel", "control", "small"],
  typographyRoles: [
    "displaySmall", "headlineMedium", "titleLarge", "titleMedium", "titleSmall",
    "bodyLarge", "bodyMedium", "bodySmall", "labelLarge", "labelMedium",
  ],
  elevationDp: { flat: 0, raised: 2 },
  sources: [
    "design-system/tokens/src/main/kotlin/dev/marketkit/tokens/MarketKitTokens.kt",
    "design-system/foundation/src/main/kotlin/dev/marketkit/foundation/MarketKitTheme.kt",
  ],
};

export const migration = {
  deprecatedComponents: [],
  changes: [],
  guidance: "0.1.0 is the initial documented API baseline. This release has no component migrations.",
};
