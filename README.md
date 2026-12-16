# MarketKit Android

MarketKit is a fictional, multi-brand commerce platform built with Kotlin and Jetpack Compose. Bloom, Mono and Volt share one design system across light and dark appearances.

- **Studio** is an interactive sample of buttons, text fields, cards and badges. Switch brand and appearance without leaving the preview.
- **Store** has a native Home screen for each brand, with promotions, categories, featured products, saved products and a dedicated Basket. Its Catalogue supports search, filters, sorting and quick add. Product Details adds a photo gallery, availability, quantity selection and a basket action. Basket supports quantity changes, removal, estimated delivery and totals for each brand. Checkout validates sample delivery details and places a simulated order. Order Confirmation shows the demo reference and the reviewed items, delivery and total. Settings lets shoppers switch storefronts and appearance and find accessibility and version information.

Store Home captures for [Bloom](docs/screenshots/store/bloom-home.png), [Mono](docs/screenshots/store/mono-home.png), and [Volt](docs/screenshots/store/volt-home.png). The [Catalogue](docs/screenshots/catalogue), [Product Details](docs/screenshots/details), [Basket](docs/screenshots/basket), [Checkout](docs/screenshots/checkout), [Order Confirmation](docs/screenshots/confirmation) and [Store Settings](docs/screenshots/settings) captures show all three brands in light and dark mode.

![Bloom, Mono and Volt in light and dark appearances on the Android emulator](docs/screenshots/studio/comparison.png)

## Run the project

Open the repository in Android Studio with JDK 17 and Android SDK platform 37 installed. Select **store** or **studio** in Android Studio, or build and install from the terminal with an emulator or device connected.

```sh
./gradlew :apps:store:installDebug
./gradlew :apps:studio:installDebug
```

### Android Studio previews

Select the **debug** build variant, open [StoreScreenPreviews.kt](apps/store/src/debug/kotlin/dev/marketkit/store/preview/StoreScreenPreviews.kt), [ProductDetailsPreviews.kt](apps/store/src/debug/kotlin/dev/marketkit/store/preview/ProductDetailsPreviews.kt), [BasketPreviews.kt](apps/store/src/debug/kotlin/dev/marketkit/store/preview/BasketPreviews.kt), [CheckoutPreviews.kt](apps/store/src/debug/kotlin/dev/marketkit/store/preview/CheckoutPreviews.kt), [OrderConfirmationPreviews.kt](apps/store/src/debug/kotlin/dev/marketkit/store/preview/OrderConfirmationPreviews.kt), [StoreSettingsPreviews.kt](apps/store/src/debug/kotlin/dev/marketkit/store/preview/StoreSettingsPreviews.kt) or [StudioScreenPreviews.kt](apps/studio/src/debug/kotlin/dev/marketkit/studio/preview/StudioScreenPreviews.kt), and choose **Split** or **Design**. Each screen has six Compose previews covering Bloom, Mono and Volt in light and dark mode. Run the Store app to try search, filters and basket interactions.

### Source layout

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
| [Studio `ui/`](apps/studio/src/main/kotlin/dev/marketkit/studio/ui) | Studio screen and interactive component sampler |

Tests follow their feature packages in `src/test` and `src/androidTest`. Screen previews live in `src/debug`. Both apps share the existing Gradle modules in `design-system/tokens`, `design-system/foundation` and `design-system/components`.

See the [project plan](PROJECT_PLAN.md) for the current scope and verification commands. Original code is licensed under [Apache 2.0](LICENSE). See [asset provenance](docs/asset-provenance.md) for artwork and screenshot details.
