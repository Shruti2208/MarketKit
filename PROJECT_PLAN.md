# MarketKit initial delivery plan

1. Establish a reproducible Gradle build with two installable apps, three design-system modules, a version catalogue and an SDK 26 minimum. Verify both APKs assemble.
2. Define primitive, semantic and component token contracts. Verify the six brand/mode palettes and foreground contrast pairs with JVM tests.
3. Prove reuse in Studio with an interactive four-component sampler, then build Store Home, Catalogue, Product Details and Basket from the same components and shared commerce patterns.
4. Verify brand switching and separate baskets, search, category and sort, quantity updates, totals and accessibility semantics. Run JVM, lint and emulator tests where available, then capture emulator evidence.
5. Package the source and document architecture, asset origins, verification and known gaps.

The latest UI direction extends the original Phase 1 Store home slice to the first four commerce screens. The three-brand reference governs styling and the shopping journey governs layout. Checkout, order confirmation, the full Studio laboratories, token generation, visual baseline infrastructure, publishing, custom lint and MCP remain later phases.

## Architecture and assumptions

Tokens are plain Kotlin values. Foundation translates them into Compose and Material slots. Components depend on Foundation and expose generic APIs. Store keeps the small product catalogue, navigation, persistence and commerce patterns in its own module, and Studio consumes Components directly. Separate feature or pattern modules become appropriate when their boundaries have another consumer or independent lifecycle. Brand and theme selections use local device preferences. Money is GBP in integer pence.

## Step 1 handoff

The Studio app shows the same button, field, card and badge in Bloom, Mono and Volt. Its appearance follows the Android setting until the user picks Light or Dark in Studio. Applying a label updates the badge, and applying an empty label exposes the field error. The loading sample suppresses repeated clicks and announces its state. Store has a launchable shell for the next milestone.

With JDK 17, Android SDK platform 37 and Build Tools 36 installed, run:

```sh
./gradlew :apps:store:assembleDebug :apps:studio:assembleDebug \
  :design-system:tokens:test :apps:store:lintDebug :apps:studio:lintDebug
./gradlew :apps:studio:connectedDebugAndroidTest
```

The JVM checks cover distinct brand palettes and contrast for the semantic pairs used in Studio. The connected tests exercise theme selection, validation and loading semantics at 100% and 200% font scale. [Studio screenshots](docs/screenshots/studio) were captured on an API 36 emulator. TalkBack and RTL still require manual verification. Home implementation starts in Step 2.

## Step 2 handoff

Store Home uses the same promotional panel, category tiles, product cards and navigation structure for all three brands. The Store view model keeps search, category selection, saved products and separate basket quantities for each brand. Brand and appearance preferences survive a restart. Saved products and basket quantities are session state in this milestone. The basket action on Home opens a summary dialog.

Build and verify Home with:

```sh
./gradlew :apps:store:assembleDebug :apps:studio:assembleDebug :apps:store:lintDebug
./gradlew :apps:store:connectedDebugAndroidTest
```

Step 2 ends at Store Home. Catalogue work begins in Step 3.

## Step 3 handoff

The Product Catalogue is a dedicated Navigation Compose destination. The Home search entry opens the Catalogue search field, and category tiles open prefiltered results. Buyers can sort by price or name, filter to saved products, clear empty results and add products to their brand’s basket.

The Catalogue and Home share the product card, brand theme and local product fixtures. `StoreScreenPreviews.kt` contains six Catalogue Compose previews for Bloom, Mono and Volt in light and dark mode. The catalogue links into Product Details in Step 4.

## Step 4 handoff

Product cards on Home and Catalogue open a dedicated Product Details route. The screen shows a full product photo and a swipeable close-up crop, stock and pricing, a quantity stepper, saved and share actions, and an expandable description. The basket action uses the selected quantity and enforces the fixture stock limit. After adding items, View basket opens the Basket screen introduced in Step 5.

`ProductDetailsPreviews.kt` defines six Compose previews for Bloom, Mono and Volt in light and dark mode. The full Basket screen is Step 5.

## Step 5 handoff

The Basket route replaces the preview dialog. It opens from Home, Catalogue or Product Details and returns to the invoking screen. Quantities stay within fixture stock, and the item menu removes a line. The summary uses integer pence and estimates standard delivery at £3.50, with free delivery from £25.00. A brand’s basket lives for the current app session.

`BasketPreviews.kt` defines six previews with sample baskets. Checkout opens the next milestone from a nonempty basket.

## Step 6 handoff

Checkout reads the current storefront’s basket through the same in-memory repository that Store uses. Its own Navigation Compose ViewModel holds contact and address fields, validation, delivery choice and the demo result. Standard delivery uses the Basket estimate, and Express costs £6.50. Prices stay in integer pence.

Submission uses sample contact and delivery details and requests no payment information. It clears only the reviewed basket for the active brand and passes a local demo receipt to Order Confirmation. The checkout form is held in memory for the route and cleared when the order is placed.

`CheckoutPreviews.kt` defines six previews for Bloom, Mono and Volt in light and dark mode.

## Step 7 handoff

A successful demo order opens a dedicated Order Confirmation destination. It shows the reference, purchased items, delivery method and estimate, and the final total. The receipt is a snapshot stored with the navigation entry, so the summary survives recreation after Checkout clears the basket. It contains no contact, address or payment fields.

Continue shopping and system Back return to the active storefront Home. `OrderConfirmationPreviews.kt` defines six previews covering all three brands in light and dark mode.

## Step 8 handoff

Store Settings opens from the Store navigation bar. It reuses the existing saved storefront and appearance preferences, updates the current theme immediately and returns to the screen that opened it. The Store app and shared design-system versions come from their respective build metadata. The accessibility section explains text scaling, TalkBack and where Android keeps those settings.

`StoreSettingsPreviews.kt` defines six Compose previews for Bloom, Mono and Volt in light and dark mode.

## Step 9 handoff

Browse components opens the Studio catalogue from the existing sampler. Search covers the names and use cases of all nine current shared components. Category filters refine the results, and each entry includes a live example, usage notes and API parameters. Theme changes apply across Studio, and navigating back restores the sampler’s state.

`ComponentCataloguePreviews.kt` defines six Compose previews for Bloom, Mono and Volt in light and dark mode.

## Step 10 handoff

The local [MarketKit MCP server](tooling/mcp-server/README.md) gives coding agents read-only access to the nine shared components, Kotlin API examples, semantic token guidance and accessibility notes. Its tests compare the metadata with Kotlin and call the tools over stdio. The Studio delivery summary preview demonstrates a screen built with the components found through the server.

## Step 11 handoff

Six screenshot tests compare Studio’s nine shared component examples across Bloom, Mono and Volt in light and dark mode. Gradle renders them with Android’s Compose Preview screenshot engine, so local comparison does not require an emulator. The Android checks workflow runs the visual comparisons, existing unit tests and Android lint and uploads their reports. The README explains how to review differences and update the reference images after intentional design changes.

## Step 12 handoff

The six brand colour palettes now live in `design-system/tokens/brand-colors.json`. Gradle validates the palette shape and RGB values, generates the Kotlin used by Compose, and catches stale or missing generated output during the token module’s `check` task. The README walks through a colour change in MarketKit Studio. The existing palettes, typography, spacing and shapes retain their original values.

## Step 13 handoff

The shared component library has a tracked API baseline generated from its compiled release classes. Gradle compares the public binary signatures during the module’s `check` task and in GitHub Actions. The README explains how to review the diff and update the baseline deliberately.

## Step 14 handoff

The Store runs two custom lint rules. Direct Material and Material 3 calls to `Button` and `OutlinedTextField` produce warnings pointing to `MkButton` and `MkTextField`. Both rules resolve the called function, so import aliases are covered and unrelated functions with the same name are allowed. The Android checks workflow runs the detector’s unit tests alongside Store lint.

## Step 15 handoff

The MkButton mapping documents how a single Figma component set maps its emphasis, size, state and label to the shared Compose API. The guide links to Studio’s live examples and provides Compose snippets. Connecting a live Dev Mode snippet requires the component set’s Figma link.
