# MarketKit Android

MarketKit is a fictional, multi-brand commerce platform built with Kotlin and Jetpack Compose. Its first milestone demonstrates how Bloom, Mono and Volt share one design system across light and dark appearances.

- **Studio** is an interactive sample of buttons, text fields, cards and badges. Switch brand and appearance without leaving the preview.
- **Store** is a launchable Android shell for the upcoming Home milestone.

![Bloom, Mono and Volt in light and dark appearances on the Android emulator](docs/screenshots/studio/comparison.png)

## Run the project

Open the repository in Android Studio with JDK 17 and Android SDK platform 37 installed. Select the **studio** run configuration, or build and install it from the terminal with an emulator or device connected.

```sh
./gradlew :apps:studio:installDebug
```

The shared layer flows from `design-system/tokens` to `design-system/foundation` to `design-system/components`. Both app modules consume the component library.

See the [project plan](PROJECT_PLAN.md) for the current scope and verification commands. Original code is licensed under [Apache 2.0](LICENSE). See [asset provenance](docs/asset-provenance.md) for artwork and screenshot details.
