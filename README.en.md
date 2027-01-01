<p align="center">
  <a href="https://rlujancreations.es/">
    <img src="./githubimages/logo.png" width="300" alt="RLujanCreations">
  </a>
</p>

[![MIT License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

> Versión en español: [README.md](README.md).

# KMMTemplateMM

A Kotlin Multiplatform template for Android and iOS applications. It includes a
Compose Multiplatform sample app, `core` modules, Gradle convention plugins, and
a Konsist architecture test. It is a starting point: several modules contain
configuration and minimal examples, not complete production features.

## Requirements

- JDK 21 (the wrapper uses Gradle 9.8.2).
- Android Studio and Android SDK Platform 37 to build Android.
- macOS and Xcode to work with the iOS app and Kotlin/Native targets.

The project configures Android with `minSdk 26`, `compileSdk 37`, and
`targetSdk 37`.

## Getting started

Clone the repository and build the Android app:

```bash
git clone https://github.com/kmorfo/KMMTemplateMM.git
cd KMMTemplateMM
./gradlew :androidApp:assembleDebug
```

For iOS, open `iosApp/iosApp.xcodeproj` in Xcode after syncing the Gradle
project. The integration uses a shared Kotlin framework. Distribution signing
and publishing steps are not included here.

## Modules

| Module | Current responsibility |
|---|---|
| `androidApp` | Android entry point and platform dependencies. |
| `composeApp` | Shared application; connects `core` modules and contains the Compose sample. |
| `core:domain` | Shared domain types and errors. It does not contain use cases yet. |
| `core:data` | HTTP client utilities/configuration and BuildKonfig; it does not contain repositories yet. |
| `core:database` | Room example, DAO, entity, and database factories; also configures DataStore. |
| `core:designsystem` | Shared Compose theme and resources. |
| `core:presentation` | Shared presentation utilities and error-to-text conversion. |
| `core:navigation` | Common navigation types, state, and components based on Navigation 3. |
| `commonTest` | Organization point for multiplatform tests; currently has no test cases of its own. |
| `architecture-tests` | JVM architecture tests with Konsist against `core:domain` sources. |
| `build-logic/convention` | Repository Gradle convention plugins. |

### Module dependencies

The diagram shows project dependencies declared in Gradle files. Arrows point
from the consumer to the required module.

```mermaid
graph TD
    androidApp --> composeApp
    composeApp --> core_data["core:data"]
    composeApp --> core_database["core:database"]
    composeApp --> core_domain["core:domain"]
    composeApp --> core_designsystem["core:designsystem"]
    composeApp --> core_presentation["core:presentation"]
    composeApp --> core_navigation["core:navigation"]
    core_data --> core_domain
    core_database --> core_domain
    core_presentation --> core_domain
    core_presentation --> core_designsystem
```

Gradle module dependencies currently use `implementation`; there are no `api`
declarations. `implementation` avoids exposing implementation dependencies to
consumers as part of their compile-time API. This alone is not a complete
API/Impl architecture and does not enforce every boundary: the current Konsist
test only prevents imports of `core:data` and `core:presentation` from
`core:domain`.

In practice, the separation keeps domain types independent from data and
presentation, while `composeApp` acts as the module composition point. This
makes responsibilities easier to locate and implementations easier to change
without implying that complete repositories or use cases already exist.

## Gradle and dependencies

Library and plugin versions and aliases are centralized in
`gradle/libs.versions.toml`. `build-logic/convention` implements reusable
conventions for Android, KMP/Compose, Koin, Ktor, Room, BuildKonfig, and tests.
Modules apply the conventions they need to reduce repeated configuration; the
catalog centralizes versions, not module dependency rules.

### Integrated technologies

- Kotlin Multiplatform and Compose Multiplatform.
- Koin for dependency injection.
- Ktor Client for HTTP infrastructure.
- Room and DataStore for configured/sample persistence.
- Navigation 3 and Material 3 Adaptive for navigation and adaptive components.
- Coil for image loading in the design system module.
- Napier for logging.
- `kotlin.test`, JUnit 5, and Konsist for JVM/architecture tests.

Moko Permissions is listed in the version catalog, but is not applied or used by
the current modules. A dependency being available in the catalog does not mean
the template already includes a feature that uses it.

## Tests and code quality

Run the architecture test:

```bash
./gradlew :architecture-tests:test
```

Check Kotlin and Kotlin DSL style with ktlint:

```bash
./gradlew ktlintCheck
```

On Apple Silicon, Gradle disables the `iosX64` test target because of the
architecture mismatch; the iOS Simulator ARM64 target is configured. The
repository has no detekt configuration or CI workflows. `commonTest` is set up
as a shared test module, but it does not yet contain product tests.
At the current revision, `ktlintCheck` still reports a pre-existing violation
in `composeApp/src/commonMain/kotlin/es/rlujancreations/mmkmptemplate/navigation/MainNavigationRoot.kt:27`;
it was left unchanged because it is outside the approved scope.

## License

This project is distributed under the [MIT License](LICENSE).
