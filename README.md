# URL Shortener - Android Technical Assessment

A modern Android application for URL shortening, built with a focus on **clean architecture**, **scalability**, and **maintainability**. 
## Project Overview

This application allows users to shorten URLs and manage their link history. The project emphasizes:

- Clean, testable code following SOLID principles
- Modular architecture enabling team scalability
- Modern Android development stack with Jetpack Compose
- Comprehensive separation of concerns across layers

## Tech Stack

| Category | Technology |
|----------|------------|
| Language | Kotlin |
| UI Framework | Jetpack Compose |
| Design System | Material 3 |
| Async | Kotlin Coroutines + Flow |
| DI | Hilt |
| Networking | Retrofit + OkHttp |
| Local Storage | Room |
| Navigation | Navigation Compose (Type-Safe) |
| Build System | Gradle (Version Catalog) |
| Static Analysis | Detekt |
| Unit Testing | JUnit, MockK, Turbine |
| UI Testing | Compose UI Testing, Robot Pattern |

## Architecture Overview

The project follows **Clean Architecture** principles with clear separation into three main layers:

- **Presentation Layer**: ViewModels, Compose UI, UI State management
- **Domain Layer**: Use Cases, Repository interfaces, Domain models
- **Data Layer**: Repository implementations, Data Sources (Remote/Local), Mappers

The architecture enforces **Unidirectional Data Flow (UDF)** where:
1. UI events flow down from the View to the ViewModel
2. State flows up from the ViewModel to the View
3. Side effects are handled through dedicated channels

### Architecture Diagram

![Architecture Diagram](./docs/img.png)

## Key Architectural Decisions

### Clean Architecture

Clean Architecture was chosen to ensure:
- **Independence from frameworks**: Business logic is not coupled to Android or any UI framework
- **Testability**: Each layer can be tested in isolation
- **Independence from UI**: The UI can change without affecting business rules
- **Independence from external agencies**: Database or network implementations can be swapped

### MVVM for Presentation

MVVM was selected for the presentation layer because:
- Native support through Android Architecture Components
- Clear separation between UI logic and business logic
- Lifecycle-aware components prevent memory leaks
- Seamless integration with Jetpack Compose through `StateFlow`

### Jetpack Compose

Compose was chosen as the UI toolkit for:
- Declarative UI paradigm reducing boilerplate
- Built-in state management with recomposition
- Easier testing with semantics and test tags
- Modern approach aligned with Android's future direction

### State Hoisting

State hoisting is applied consistently to:
- Keep composables stateless and reusable
- Enable easier testing of UI components
- Centralize state management in ViewModels
- Support preview functionality in Android Studio

### Explicit State Handling

UI states are modeled explicitly using sealed classes/data classes covering:
- Loading states (initial load, refresh, pagination)
- Success states with data
- Error states with recovery options
- Empty states with user guidance

## Modularization Strategy

The project is structured as a **multi-module** application to achieve:

```
:app                    -> Application entry point, Hilt setup
:shorthener             -> Feature module (URL shortening)
:core:common            -> Shared utilities and extensions
:core:networking        -> Retrofit configuration, API setup
:core:database          -> Room database, DAOs, entities
:core:designsystem      -> UI components, themes, design tokens
```

### Benefits of this approach

- **Build Performance**: Parallel compilation and incremental builds
- **Code Ownership**: Clear boundaries for team collaboration
- **Reusability**: Core modules can be shared across features
- **Encapsulation**: Implementation details are hidden within modules
- **Scalability**: New features can be added as independent modules
- **Testability**: Modules can be tested in isolation

## Design Patterns Used

### Repository Pattern
Abstracts data sources from the domain layer, allowing seamless switching between remote and local data without affecting business logic.

### Data Source Pattern
Separates concerns between remote (API) and local (Room) data operations, each with its own responsibility and error handling.

### Dependency Injection
Hilt provides compile-time dependency injection, ensuring proper scoping and lifecycle management of dependencies.

### Mapper Pattern
Dedicated mappers transform data between layers (API models to entities, entities to domain models), preventing layer coupling.

### State Holder Pattern
ViewModels act as state holders, exposing immutable `StateFlow` for UI consumption and handling user intents.

### Robot Pattern (UI Testing)
UI tests follow the Robot Pattern to:
- Separate **what** to test from **how** to test
- Create readable, maintainable test code
- Enable reuse of test actions across multiple tests
- Abstract away implementation details from test logic

Example structure:
```kotlin
@Test
fun givenValidUrl_whenSubmitClicked_thenLinkIsCreated() {
    robot
        .givenIdleState()
        .whenUserTypesUrl("https://example.com")
        .whenUserClicksSubmitButton()
        .thenLinkIsDisplayedInHistory()
}
```

## UI and Design Considerations

- **Jetpack Compose**: Fully declarative UI with no XML layouts
- **Material 3**: Following latest Material Design guidelines
- **Dark Mode**: Full support through dynamic color theming
- **Design System**: Centralized components in `:core:designsystem` for consistency
- **Skeleton Loading**: Shimmer effects for loading states
- **Responsive Layout**: Adaptable to different screen sizes
- **Accessibility**: Content descriptions and semantic properties

## Testing Strategy

### Philosophy

Testing focuses on **behavior over implementation**, prioritizing:
- Domain logic correctness
- Data flow integrity
- UI state transitions

### Unit Tests

- **Use Cases**: Verify business logic in isolation
- **Repositories**: Test data orchestration with mocked sources
- **ViewModels**: Validate state emissions and event handling
- **Mappers**: Ensure correct data transformation

### UI Tests

- **Compose Testing**: Using `ComposeTestRule` for UI assertions
- **Robot Pattern**: Encapsulating test actions for readability
- **Test Tags**: Semantic identifiers for reliable element location

### Tools

- **MockK**: Kotlin-first mocking library
- **Turbine**: Flow testing with explicit emission assertions
- **Coroutines Test**: Controlled dispatchers for deterministic tests

## Important Notes

### Intentional Decisions

- **Simplicity over complexity**: Avoided over-engineering for features not required by scope
- **Pragmatic patterns**: Applied patterns where they add value, not dogmatically
- **Incremental architecture**: Structure supports future expansion without refactoring

### Future Considerations

The architecture is prepared to accommodate:
- Additional features as new modules
- Offline-first capabilities with Room as source of truth
- Analytics and monitoring integration
- CI/CD pipeline integration

## How to Run the Project

### Requirements

- Android Studio Ladybug or newer
- JDK 17+
- Android SDK 24+ (target SDK 35)

### Steps

1. Clone the repository
2. Open the project in Android Studio
3. Sync Gradle dependencies
4. Run the app on an emulator or physical device
