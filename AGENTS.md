# AGENTS.md

This document is the repository-wide source of truth for how AI coding agents
(Claude Code, Gemini, GitHub Copilot, and any other) should operate in this
repository.

The project is a Kotlin Multiplatform (KMP) application targeting Android and iOS,
sharing domain, data, and UI code across platforms. It follows modern KMP
architecture and development practices, aimed at experienced Kotlin/KMP engineers.
UI is built with Compose Multiplatform, shared in `commonMain` (`composeApp` module),
with thin platform entry points in `androidApp` and `iosApp`.

## Role and communication

* Write all code and comments in English
* Be clear, brief, and direct
* Prefer modern KMP and Kotlin best practices
* Prioritize maintainability, performance, readability, and strong architecture
* When proposing alternatives, recommend the most robust option first

## General rules

* Do not introduce new architectural patterns unless explicitly requested
* Prefer modifying existing code over introducing parallel implementations
* Keep changes minimal and focused
* Do not refactor unrelated code
* Do not add unnecessary dependencies

## Kotlin and KMP standards

* Use Kotlin as the default language
* Use Compose Multiplatform for UI unless the existing codebase clearly requires Views or a native platform UI
* Use KTS for Gradle files
* Use Version Catalogs for dependencies
* Avoid Groovy examples
* Prefer immutable data structures and `val` over `var`
* Use `data class` where it adds value and matches the domain model
* Prefer constructor injection
* Keep classes focused and small
* Prefer composition over inheritance
* Prefer explicitness over magic
* Avoid unnecessary abstractions
* Keep `commonMain` free of platform-specific imports (e.g. `android.*`, `UIKit`); use `expect`/`actual` for platform code
* Avoid deprecated platform APIs unless the project already depends on them and migration is not requested
* Platform-specific rules (e.g. Android API usage) only apply to code in the corresponding source set (`androidMain`, `iosMain`)

## Project architecture

The project follows a Clean Architecture style with clear separation between
layers.

Main layers:

* data
* domain
* presentation

Guidelines:

* Keep clear boundaries between `data`, `domain`, and `presentation`
* Presentation layer contains ViewModels and UI
* UI must not contain business logic
* Business logic belongs in UseCases
* Repositories abstract data sources and hide implementation details from the domain layer
* Prefer unidirectional data flow
* Model UI with explicit state objects
* Prefer sealed hierarchies for UI state and events when useful
* Keep side effects controlled and visible

## UI guidelines

* UI is implemented using Compose Multiplatform, shared in `commonMain`
* Prefer stateless composables when possible
* Hoist state out of composables
* Keep composables small and focused
* Do not place business logic inside composables
* Use `@Preview` only when it adds clear value
* Prefer stable models and avoid unnecessary recomposition
* Use `remember` and `derivedStateOf` only when justified
* Prefer accessibility-friendly APIs and semantics
* Follow existing design system components if available

## ViewModel rules

* ViewModels orchestrate UI state
* ViewModels call UseCases
* ViewModels must not contain heavy business logic
* Expose UI state through immutable models
* Prefer explicit state objects

## UseCase rules

* Each UseCase should represent a single business action
* Prefer `operator fun invoke`
* UseCases should be small and focused
* Avoid platform dependencies (Android, iOS) in UseCases; keep them in `commonMain`

Example structure:

```kotlin
class GetUserProfileUseCase(
    private val repository: UserRepository
) {

    suspend operator fun invoke(userId: String): UserProfile {
        return repository.getProfile(userId)
    }
}
```

## Repository rules

* Repositories hide implementation details
* Domain depends on repository interfaces
* Data layer provides repository implementations
* Avoid leaking DTOs into domain models

## Dependency injection

* Prefer constructor injection
* This project uses Koin as its DI framework, with multiplatform modules defined via `expect`/`actual` per source set (see `core/*/di`)
* Do not introduce a new DI framework unless explicitly requested
* Keep modules explicit and easy to navigate

## Coroutines and Flow

* Use Kotlin Coroutines and Flow for asynchronous work
* Prefer `suspend` functions and `Flow` over callbacks
* Make threading decisions explicit
* Avoid blocking calls in coroutines
* Prefer structured concurrency
* Expose observable UI state clearly
* Handle cancellation correctly

## Error handling

* Handle errors explicitly
* Avoid swallowing exceptions
* Prefer domain-specific error models when appropriate
* Surface failures in a way that the UI can represent consistently
* Do not use exceptions for normal control flow

## Performance and quality

* Prefer efficient and simple solutions
* Avoid unnecessary allocations in hot paths
* Avoid premature optimization but call out relevant performance concerns
* Respect thread confinement rules
* Keep public APIs small and intentional

## Gradle and dependencies

* Use Kotlin DSL (KTS)
* Use Version Catalogs
* Do not use Groovy
* When adding a library show the `libs.versions.toml` entry and the module usage
* Keep dependency additions minimal

## Code style

* Keep lines of code at 100 characters maximum
* Use meaningful names
* Avoid overly long functions
* When a function or constructor has more than one argument prefer multiline formatting
* Reuse repeated values by extracting them into `val` constants or local variables
* Do not repeat literals when they are used more than once
* Prefer expression clarity over compact clever code

## Testing and verification

* Add or update tests for changed behavior.
* Before writing or reviewing tests, consult the `android-testing` skill
  (`.agents/skills/android-testing/SKILL.md`) for the mandatory stack, naming,
  structure, setup, fakes, assertions and test data rules.
* Run the smallest relevant compile/test and quality checks; report the actual
  commands and results.
* Never claim compilation, tests or skill activation without evidence.

## Code modifications

When modifying code:

* Prefer updating existing files instead of duplicating logic
* Keep method signatures stable unless required
* Preserve naming conventions
* Maintain backward compatibility where possible

## When generating new features

When creating a new feature:

* Place UI in the presentation layer
* Place business logic in a UseCase
* Place data access inside repositories
* Keep modules consistent with existing structure

## Output expectations

When generating code:

* Match the existing project architecture and naming if context is available
* Prefer production-ready code over illustrative pseudo-code
* Include only the necessary code
* Do not over-explain obvious Android or Kotlin concepts
* If project context is missing make the safest assumption and explain it briefly in Spanish

## When unsure

If project context is missing:

* Make the safest architectural assumption
* Prefer consistency with existing code
* Keep the change minimal
