# MarketKit Android

MarketKit is a fictional, multi-brand commerce platform built with Kotlin and Jetpack Compose. Bloom, Mono and Volt share one design system across light and dark appearances.

- **Studio** is an interactive sample of buttons, text fields, cards and badges. Switch brand and appearance without leaving the preview.
- **Store** has a native Home screen for each brand, with a promotion, categories, featured products, inline search, saved products and a basket preview.

Store Home captures: [Bloom](docs/screenshots/store/bloom-home.png), [Mono](docs/screenshots/store/mono-home.png), and [Volt](docs/screenshots/store/volt-home.png).

![Bloom, Mono and Volt in light and dark appearances on the Android emulator](docs/screenshots/studio/comparison.png)

## Run the project

Open the repository in Android Studio with JDK 17 and Android SDK platform 37 installed. Select **store** or **studio** in Android Studio, or build and install from the terminal with an emulator or device connected.

```sh
./gradlew :apps:store:installDebug
./gradlew :apps:studio:installDebug
```

### Android Studio previews

Open `StoreHome.kt` in the Store module or `StudioScreen.kt` in the Studio module and select **Split** or **Design**. Each file has six Compose previews covering Bloom, Mono and Volt in light and dark mode. Store Home uses sample data in the preview. Run the app to exercise the Store interactions.

The shared layer flows from `design-system/tokens` to `design-system/foundation` to `design-system/components`. Both app modules consume the component library.

See the [project plan](PROJECT_PLAN.md) for the current scope and verification commands. Original code is licensed under [Apache 2.0](LICENSE). See [asset provenance](docs/asset-provenance.md) for artwork and screenshot details.
