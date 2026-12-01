# Repository Guidelines

## Project Tech Stack
- Android
- Kotlin
- Compose
- Hilt
- Retrofit
- Room Database
- JUnit
- MockK
- Turbine

## App Clean Architecture
Presentation layer:
- ViewModels
- Compose UI
- Navigation
- Compose previews
- Unit tests
- Integration tests
- UIAction/UIState classes

Domain layer:
- Entity Model
- UseCase
- Repository

Data layer:
- ResponseDTO
- APIService
- RepositoryImpl
- Hilt module
- Room DAO/Entity/Database

## Project Structure & Module Organization

This repository is a single-module Android application. App code lives in `app/src/main/java/com/bharatlagad/productlistapp`; the entry activity is `MainActivity.kt`, and shared Compose styling is in `ui/theme/`. Android manifests and resources are under `app/src/main/`. Host-side unit tests belong in `app/src/test/java/`, while device or emulator tests belong in `app/src/androidTest/java/`. Root and app build configuration use Kotlin DSL (`*.gradle.kts`); dependency versions are centralized in `gradle/libs.versions.toml`.

## Build, Test, and Development Commands

Run commands from the repository root with the Gradle wrapper:

- `./gradlew assembleDebug` builds the debug APK.
- `./gradlew installDebug` installs the debug app on a connected device or emulator.
- `./gradlew test` runs local JVM unit tests.
- `./gradlew connectedAndroidTest` runs instrumented tests on a connected device or emulator.
- `./gradlew lint` runs Android lint checks.

Use Android Studio for emulator management and Compose previews. Do not commit local SDK settings such as `local.properties`.

## Coding Style & Naming Conventions

Follow Kotlin conventions: four-space indentation, `UpperCamelCase` for classes and composables, and `lowerCamelCase` for functions, properties, and parameters. Keep packages aligned with the existing namespace. Prefer small, focused composables with state passed explicitly, and add `@Preview` functions for reusable UI where useful. Use descriptive resource names in lowercase `snake_case`; keep dependency declarations in the version catalog rather than hardcoding versions in module files.

## Testing Guidelines

Use JUnit tests under `app/src/test` for logic that does not require Android, and AndroidX/JUnit tests under `app/src/androidTest` for device-dependent behavior or UI. Name test classes with a `Test` suffix and methods for the behavior they verify. Run `./gradlew test` for local changes; run `./gradlew connectedAndroidTest` when changing Android integration or UI behavior. Add regression coverage alongside bug fixes.

## Commit & Pull Request Guidelines

No existing commit history is available to establish a convention. Use concise imperative commit subjects, such as `Add product list screen` or `Fix empty state spacing`. Pull requests should explain the user-visible change, list relevant validation commands, link any related issue, and include screenshots for UI changes. Keep changes scoped and call out any configuration or migration steps.

## Security & Configuration

Never commit credentials, signing keys, or machine-specific SDK paths. Store secrets outside source control and review resource/configuration changes before submitting.
