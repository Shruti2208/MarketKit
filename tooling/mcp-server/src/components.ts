type Parameter = readonly [name: string, type: string, defaultValue?: string];

interface Component {
  name: string;
  category: "Actions" | "Input" | "Layout" | "Feedback" | "Icons";
  description: string;
  keywords: string[];
  parameters: Parameter[];
  usage: string;
  accessibility: string;
  constraints: string;
  example: { imports: string[]; code: string };
}

const modifier = ["modifier", "Modifier", "Modifier"] as const;
const onClick = ["onClick", "() -> Unit"] as const;
const enabled = ["enabled", "Boolean", "true"] as const;
const text = ["text", "String"] as const;
const label = ["label", "String"] as const;
const glyph = ["glyph", "MkGlyph"] as const;
const leadingIcon = ["leadingIcon", "(@Composable () -> Unit)?", "null"] as const;

export const variants: Record<string, string[]> = {
  MkButtonVariant: ["Primary", "Secondary", "Tertiary"],
  MkButtonSize: ["Small", "Medium", "Large"],
  MkBadgeTone: ["Neutral", "Accent", "Error"],
  MkCardTone: ["Surface", "Subtle", "Accent"],
  MkGlyph: [
    "Home", "Grid", "Bag", "Settings", "Profile", "Search", "Back", "Forward",
    "Chevron", "Plus", "Minus", "Heart", "HeartFilled", "Delivery", "Close",
    "Check", "Sort", "Filter", "Share", "More", "Info", "Lock",
  ],
};

const entries: Component[] = [
  {
    name: "MkButton",
    category: "Actions",
    description: "Text button for actions such as adding a product or continuing checkout.",
    keywords: ["submit", "confirm", "call to action", "cta", "loading", "checkout", "add to basket"],
    parameters: [
      text, onClick, modifier, ["variant", "MkButtonVariant", "MkButtonVariant.Primary"],
      ["size", "MkButtonSize", "MkButtonSize.Medium"], enabled, ["loading", "Boolean", "false"],
      ["loadingDescription", "String", '"Loading"'], leadingIcon,
      ["trailingIcon", "(@Composable () -> Unit)?", "null"],
    ],
    usage: "Use Primary for the main action, Secondary for a supporting action and Tertiary for low emphasis.",
    accessibility: "Use a short verb-led label. Localize loadingDescription and leave adjacent room for larger text.",
    constraints: "Loading disables the action. Sizes set minimum heights. Use the icon slots for supplemental graphics.",
    example: { imports: ["MkButtonVariant"], code: 'MkButton(text = "Continue", onClick = onContinue, variant = MkButtonVariant.Primary)' },
  },
  {
    name: "MkIconButton",
    category: "Actions",
    description: "Icon-only action with an accessible name and a themed touch target.",
    keywords: ["back", "favorite", "favourite", "share", "navigation", "close"],
    parameters: [glyph, label, onClick, modifier, enabled],
    usage: "Use for a familiar action in compact spaces such as a toolbar.",
    accessibility: "Name the action in label, for example Share product. Preserve the 48 dp target.",
    constraints: "Use a supported MkGlyph. Prefer MkButton when an action needs a visible text label.",
    example: { imports: ["MkGlyph"], code: 'MkIconButton(glyph = MkGlyph.Share, label = "Share product", onClick = onShare)' },
  },
  {
    name: "MkTextField",
    category: "Input",
    description: "Editable outlined text input with an optional validation message.",
    keywords: ["form", "email", "text entry", "search input", "type", "validation"],
    parameters: [
      ["value", "String"], ["onValueChange", "(String) -> Unit"], label, modifier,
      ["error", "String?", "null"], enabled, ["singleLine", "Boolean", "true"],
      ["keyboardOptions", "KeyboardOptions", "KeyboardOptions.Default"], leadingIcon,
    ],
    usage: "Keep the value in the caller and pass changes through onValueChange.",
    accessibility: "Provide a persistent label and a clear error message that explains how to fix the input.",
    constraints: "Pass an error message only when there is an error. Set appropriate keyboard options for the input.",
    example: { imports: [], code: 'MkTextField(value = email, onValueChange = onEmailChange, label = "Email address", error = emailError)' },
  },
  {
    name: "MkFilterChip",
    category: "Input",
    description: "Selectable chip for narrowing a catalogue or toggling a filter.",
    keywords: ["category", "selection", "toggle", "facet"],
    parameters: [label, ["selected", "Boolean"], onClick, modifier],
    usage: "Hoist selection state and update it in onClick.",
    accessibility: "Use a concise option label. The component exposes selection through Material semantics.",
    constraints: "Use for filtering or selection. Let groups wrap or scroll on narrow screens.",
    example: { imports: [], code: 'MkFilterChip(label = "Organic", selected = organicOnly, onClick = onOrganicToggle)' },
  },
  {
    name: "MkQuantityStepper",
    category: "Input",
    description: "Plus and minus controls for changing a product or basket quantity.",
    keywords: ["basket count", "number", "increment", "decrement", "bounded"],
    parameters: [
      ["value", "Int"], ["onValueChange", "(Int) -> Unit"], modifier, ["range", "IntRange", "1..10"],
      enabled, ["decreaseLabel", "String", '"Decrease quantity"'],
      ["increaseLabel", "String", '"Increase quantity"'], ["quantityLabel", "String", '"Quantity: $value"'],
    ],
    usage: "Keep the current quantity and allowed range in caller state.",
    accessibility: "Localize all three labels and keep quantityLabel synchronized with the current value.",
    constraints: "Supply a non-empty range and keep the value inside it. A control is disabled at its corresponding limit.",
    example: { imports: [], code: 'MkQuantityStepper(value = quantity, onValueChange = onQuantityChange, range = 1..5)' },
  },
  {
    name: "MkSearchEntry",
    category: "Actions",
    description: "Search-shaped action that opens a dedicated search destination.",
    keywords: ["search launcher", "browse", "catalogue navigation", "discover", "find products"],
    parameters: [label, onClick, modifier],
    usage: "Use when tapping the control should open search. Use MkTextField for inline editing.",
    accessibility: "Use visible text that describes what the user can search for.",
    constraints: "This component represents a click action. It has no editable query or keyboard handling.",
    example: { imports: [], code: 'MkSearchEntry(label = "Search products", onClick = onOpenSearch)' },
  },
  {
    name: "MkCard",
    category: "Layout",
    description: "Themed container for grouping related content such as an order summary.",
    keywords: ["panel", "group", "container", "basket summary", "delivery options"],
    parameters: [
      modifier, ["tone", "MkCardTone", "MkCardTone.Surface"], ["outlined", "Boolean", "false"],
      ["onClick", "(() -> Unit)?", "null"], ["content", "@Composable ColumnScope.() -> Unit"],
    ],
    usage: "Place related content inside the column slot. Add onClick when the whole surface opens one destination.",
    accessibility: "Use a readable heading or clear content for a clickable card and keep independent actions clearly labelled.",
    constraints: "Use the provided tones and outline for emphasis. Keep a static card non-clickable.",
    example: {
      imports: ["MkCardTone", "androidx.compose.material3.Text"],
      code: 'MkCard(tone = MkCardTone.Subtle) { Text("Delivery summary") }',
    },
  },
  {
    name: "MkBadge",
    category: "Feedback",
    description: "Compact text label for a basket count or status.",
    keywords: ["basket count", "tag", "pill", "label", "feedback", "status"],
    parameters: [text, modifier, ["tone", "MkBadgeTone", "MkBadgeTone.Accent"]],
    usage: "Use a short label such as In stock or a compact count next to its related control.",
    accessibility: "Explain status in the text. Provide context for a count through the related control's label.",
    constraints: "A badge displays information. For an interactive filter, use MkFilterChip.",
    example: { imports: ["MkBadgeTone"], code: 'MkBadge(text = "In stock", tone = MkBadgeTone.Neutral)' },
  },
  {
    name: "MkIcon",
    category: "Icons",
    description: "Shared vector glyph for standalone information or decoration.",
    keywords: ["graphic", "symbol", "illustration", "decorative"],
    parameters: [glyph, modifier, ["description", "String?", "null"], ["tint", "Color", "LocalContentColor.current"]],
    usage: "Use inside existing controls or beside visible text. Use MkIconButton for an icon-only action.",
    accessibility: "Describe a meaningful standalone graphic. Leave description null when adjacent text already conveys its meaning.",
    constraints: "Inherit the content color by default and use a theme color when you need to override it.",
    example: { imports: ["MkGlyph"], code: 'MkIcon(glyph = MkGlyph.Delivery, description = "Delivery available")' },
  },
];

const componentPackage = "dev.marketkit.components";
const importPath = (name: string) => name.includes(".") ? name : `${componentPackage}.${name}`;

export const components = entries.map((entry) => ({
  ...entry,
  importPath: importPath(entry.name),
  parameters: entry.parameters.map(([name, type, defaultValue]) => ({
    name,
    type,
    required: defaultValue === undefined,
    ...(defaultValue === undefined ? {} : { defaultValue }),
    ...(type in variants ? { allowedValues: variants[type] } : {}),
  })),
  deprecated: false,
  example: {
    context: "Kotlin Compose snippet for use inside MarketKitTheme. Supply caller state and callbacks as referenced.",
    imports: [entry.name, ...entry.example.imports].map(importPath),
    code: entry.example.code,
  },
}));

export function findComponents(query: string) {
  const terms = query.toLowerCase().trim().split(/\s+/);
  return components.filter(({ name, description, category, keywords }) => {
    const searchable = [name, description, category, ...keywords].join(" ").toLowerCase();
    return terms.every((term) => searchable.includes(term));
  });
}
