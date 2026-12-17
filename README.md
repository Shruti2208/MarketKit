# MarketKit Android

MarketKit is a fictional commerce platform built with Kotlin and Jetpack Compose. Its two Android apps share the same components across Bloom, Mono and Volt in light and dark mode.

[View the MarketKit showcase](https://shruti2208.github.io/MarketKit/) · [Download the demo APKs](https://shruti2208.github.io/MarketKit/#downloads)

## Studio component catalogue

Open **MarketKit Studio → Browse components** to explore the nine shared components. Search by name or use case, such as `basket count`, or narrow the list with a category filter. Expand an entry for a live example, usage notes and API parameters. The theme control switches brand and appearance while keeping you in the catalogue.

The screenshots below are from the Android emulator. Select one to see it full size.

| Appearance | Bloom | Mono | Volt |
| --- | --- | --- | --- |
| Light | <a href="docs/screenshots/studio-catalogue/bloom-light.png"><img src="docs/screenshots/studio-catalogue/bloom-light.png" alt="Bloom component catalogue in light mode" width="220"></a> | <a href="docs/screenshots/studio-catalogue/mono-light.png"><img src="docs/screenshots/studio-catalogue/mono-light.png" alt="Mono component catalogue in light mode" width="220"></a> | <a href="docs/screenshots/studio-catalogue/volt-light.png"><img src="docs/screenshots/studio-catalogue/volt-light.png" alt="Volt component catalogue in light mode" width="220"></a> |
| Dark | <a href="docs/screenshots/studio-catalogue/bloom-dark.png"><img src="docs/screenshots/studio-catalogue/bloom-dark.png" alt="Bloom component catalogue in dark mode" width="220"></a> | <a href="docs/screenshots/studio-catalogue/mono-dark.png"><img src="docs/screenshots/studio-catalogue/mono-dark.png" alt="Mono component catalogue in dark mode" width="220"></a> | <a href="docs/screenshots/studio-catalogue/volt-dark.png"><img src="docs/screenshots/studio-catalogue/volt-dark.png" alt="Volt component catalogue in dark mode" width="220"></a> |

Studio also includes an [interactive sampler](docs/screenshots/studio/comparison.png) for the shared form, badge and button states.

## Figma component mapping

The [MkButton mapping](docs/figma/mk-button.md) shows how Figma choices for emphasis, size, state and label translate into Compose, with examples you can compare in Studio.

## MarketKit MCP

Coding agents can search the nine shared Compose components and look up Kotlin APIs, usage examples, semantic tokens and accessibility guidance.

### Delivery summary demo

These screenshots show the Compose demo running on the Android emulator in Bloom light mode.

| Before tapping **Continue** | After tapping **Continue** |
| --- | --- |
| <a href="docs/screenshots/mcp-demo/bloom-light-before.png"><img src="docs/screenshots/mcp-demo/bloom-light-before.png" alt="Bloom delivery summary with a Continue button" width="220"></a> | <a href="docs/screenshots/mcp-demo/bloom-light-after.png"><img src="docs/screenshots/mcp-demo/bloom-light-after.png" alt="Bloom delivery summary showing Delivery option confirmed" width="220"></a> |

To try the UI, select the **debug** build variant in Android Studio and open [McpDeliverySummaryPreviews.kt](apps/studio/src/debug/kotlin/dev/marketkit/studio/preview/McpDeliverySummaryPreviews.kt). Choose **Split** or **Design** to see the three brands in light and dark mode. Enable **Interactive Mode**, then click **Continue**. The button is replaced by **Delivery option confirmed**.

To test component discovery, run these commands from the repository root with Node.js 22 or newer and npm installed:

```sh
npm --prefix tooling/mcp-server ci
npm --prefix tooling/mcp-server test
npm --prefix tooling/mcp-server run demo
```

The test command builds the server and checks it against the shared Kotlin API. The demo runs a local MCP client and returns `MkCard` for **delivery summary** and `MkButton` for **checkout**. See the [MCP setup guide](tooling/mcp-server/README.md) to connect your own coding agent.

## Store

MarketKit Store demonstrates the design system in a shopping flow. Browse or search the catalogue, open product details, add items to your brand’s basket and place a demo order. Checkout uses sample delivery details and simulated payment. Settings saves the current storefront and appearance.

| Bloom | Mono | Volt |
| --- | --- | --- |
| <a href="docs/screenshots/store/bloom-home.png"><img src="docs/screenshots/store/bloom-home.png" alt="Bloom Store Home" width="220"></a> | <a href="docs/screenshots/store/mono-home.png"><img src="docs/screenshots/store/mono-home.png" alt="Mono Store Home" width="220"></a> | <a href="docs/screenshots/store/volt-home.png"><img src="docs/screenshots/store/volt-home.png" alt="Volt Store Home" width="220"></a> |

More Store screenshots are available for [Catalogue](docs/screenshots/catalogue), [Product Details](docs/screenshots/details), [Basket](docs/screenshots/basket), [Checkout](docs/screenshots/checkout), [Order Confirmation](docs/screenshots/confirmation) and [Settings](docs/screenshots/settings).

## Run locally

Open the repository in Android Studio with JDK 17, Android SDK platform 37 and Build Tools 36 installed. The apps run on Android 8.0 (API 26) or newer. Select **store** or **studio** in Android Studio, or install either app from the terminal with an emulator or device connected.

```sh
./gradlew :apps:store:installDebug
./gradlew :apps:studio:installDebug
```

### Android Studio previews

Select the **debug** build variant, open a preview file, then choose **Split** or **Design**. Each screen has six Compose previews covering Bloom, Mono and Volt in light and dark mode.

| App | Preview files |
| --- | --- |
| Studio | [Component catalogue](apps/studio/src/debug/kotlin/dev/marketkit/studio/preview/ComponentCataloguePreviews.kt), [Sampler](apps/studio/src/debug/kotlin/dev/marketkit/studio/preview/StudioScreenPreviews.kt) |
| Store | [Home and Catalogue](apps/store/src/debug/kotlin/dev/marketkit/store/preview/StoreScreenPreviews.kt), [Product Details](apps/store/src/debug/kotlin/dev/marketkit/store/preview/ProductDetailsPreviews.kt), [Basket](apps/store/src/debug/kotlin/dev/marketkit/store/preview/BasketPreviews.kt), [Checkout](apps/store/src/debug/kotlin/dev/marketkit/store/preview/CheckoutPreviews.kt), [Order Confirmation](apps/store/src/debug/kotlin/dev/marketkit/store/preview/OrderConfirmationPreviews.kt), [Settings](apps/store/src/debug/kotlin/dev/marketkit/store/preview/StoreSettingsPreviews.kt) |

## Source layout

| Location | What belongs there |
| --- | --- |
| [Store `home/`](apps/store/src/main/kotlin/dev/marketkit/store/home) | Home, its header, promotion and featured products |
| [Store `catalogue/`](apps/store/src/main/kotlin/dev/marketkit/store/catalogue) | Catalogue screen, filters, sorting and query state |
| [Store `details/`](apps/store/src/main/kotlin/dev/marketkit/store/details) | Product gallery, information and add-to-basket UI |
| [Store `basket/`](apps/store/src/main/kotlin/dev/marketkit/store/basket) | Basket lines, delivery estimates and order summary |
| [Store `checkout/`](apps/store/src/main/kotlin/dev/marketkit/store/checkout) | Checkout form, delivery options and route-scoped ViewModel |
| [Store `order/`](apps/store/src/main/kotlin/dev/marketkit/store/order) | Shared order summary, demo receipt snapshot and confirmation screen |
| [Store `settings/`](apps/store/src/main/kotlin/dev/marketkit/store/settings) | Storefront and appearance preferences, accessibility and version information |
| [Store `product/`](apps/store/src/main/kotlin/dev/marketkit/store/product) | Product UI shared by Home and Catalogue |
| [Store `navigation/`](apps/store/src/main/kotlin/dev/marketkit/store/navigation) | Routes, bottom navigation and app-level dialogs |
| [Store `state/`](apps/store/src/main/kotlin/dev/marketkit/store/state) and [`data/`](apps/store/src/main/kotlin/dev/marketkit/store/data) | App state, actions and local product data |
| [Studio `catalogue/`](apps/studio/src/main/kotlin/dev/marketkit/studio/catalogue) | Component search, usage notes and live examples |
| [Studio `ui/`](apps/studio/src/main/kotlin/dev/marketkit/studio/ui) | Studio screen and interactive component sampler |
| [MCP server](tooling/mcp-server) | Versioned component metadata, tool handlers and protocol tests |

The shared modules layer from [tokens](design-system/tokens) through [foundation](design-system/foundation) to [components](design-system/components). Both apps consume the component library. Screen previews live in `src/debug`, and tests follow their feature packages in `src/test` and `src/androidTest`.

## Brand colours

[Brand colours](design-system/tokens/brand-colors.json) is the source for the light and dark palettes for Bloom, Mono and Volt. Each palette names the colours by purpose, such as `action` for a primary button and `onAction` for its label.

1. Edit a colour in `brand-colors.json` using `#RRGGBB` format.
2. Generate the Kotlin and run the token checks from the repository root.

   ```sh
   ./gradlew :design-system:tokens:generateBrandColors :design-system:tokens:check
   ```

3. Run **MarketKit Studio** and select the edited brand and appearance. For example, change `Bloom.light.action` from `#15552F` to `#0C5962` and watch the **Apply label** button and selected theme controls change from green to teal.

Commit the JSON and [generated Kotlin](design-system/tokens/src/main/kotlin/dev/marketkit/tokens/GeneratedBrandColors.kt) together. To check that the files match without changing them, run `./gradlew :design-system:tokens:checkBrandColors`. The same freshness check runs as part of the token module’s `check` task in GitHub Actions.

## Shared component screenshot tests

The visual checks reuse all nine examples from Studio’s component catalogue. The tests render the same set for Bloom, Mono and Volt in light and dark mode, then compare those renders with the six [reference screenshots](apps/studio/src/screenshotTestDefaultDebug/reference/dev/marketkit/studio/screenshot/SharedComponentsScreenshotKt). No emulator is needed.

1. **Compare the screenshots.** Run the check below from the repository root. GitHub Actions uses JDK 25 on Apple Silicon macOS to match the environment used for the reference screenshots.

   ```sh
   ./gradlew :apps:studio:testDebugScreenshotTestDefaultTestSuite
   ```

2. **Review any differences.** Open `apps/studio/build/reports/tests/testDebugScreenshotTestDefaultTestSuite/index.html`. The report identifies the changed theme, and the image files in `apps/studio/build/intermediates/debug/testDebugScreenshotTestDefaultTestSuite/results/` show the current render and the difference.
3. **Update the references for an intentional change.** Review the differences, then run the update command and commit the updated images with the UI change.

   ```sh
   ./gradlew :apps:studio:updateDebugScreenshotTestDefaultTestSuite
   ```

The [Android checks workflow](.github/workflows/android.yml) runs on pull requests and pushes to `main`. It compares the screenshots, runs unit tests and Android lint, and makes the reports available under **Artifacts → android-check-reports**.

## Shared component API compatibility

The [API baseline](design-system/components/api/components.api) records the public binary signatures from the release build of the shared component library.

1. **Check a change.** Run the command below from the repository root. Gradle compares the compiled library with the saved signatures and shows a diff when they change.

   ```sh
   ./gradlew :design-system:components:checkComponentApi
   ```

2. **Review the diff.** Removing a function or changing its compiled signature can break apps built against the previous version. Additions also appear in the diff. This check covers compiled signatures. Changes to behaviour or Kotlin named arguments need separate review.
3. **Update the baseline after review.** For an intended API change, run the command below and commit the updated baseline with the code change.

   ```sh
   ./gradlew :design-system:components:updateComponentApi
   ```

The comparison also runs as part of the component module’s `check` task and the Android checks workflow.

## Store component lint rules

Use shared components from `dev.marketkit.components` so Store controls follow the active brand. The Store flags two direct Material or Material 3 calls.

| Direct call | Shared component |
| --- | --- |
| `Button` | `MkButton` |
| `OutlinedTextField` | `MkTextField` |

Run the rule tests and check the Store from the repository root.

```sh
./gradlew :tooling:lint:test :apps:store:lintDebug
```

## Verify changes

Run the token checks, unit tests and Android lint from the repository root.

```sh
./gradlew :design-system:tokens:check :apps:store:testDebugUnitTest :apps:studio:testDebugUnitTest
./gradlew :apps:store:lintDebug :apps:studio:lintDebug
```

With an emulator or device connected, run the UI tests for both apps.

```sh
./gradlew :apps:store:connectedDebugAndroidTest :apps:studio:connectedDebugAndroidTest
```

See the [project plan](PROJECT_PLAN.md) for milestone scope and verification notes. Original code is licensed under [Apache 2.0](LICENSE). See [asset provenance](docs/asset-provenance.md) for artwork and screenshot details.
