# RickiMorty 2.0

A modern Android companion for exploring the Rick and Morty multiverse, powered by the public Rick and Morty API.

## Project identity

- **App name:** RickiMorty 2.0
- **Application ID:** com.inventsolutions.rickimorty
- **Platform:** Android
- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Navigation:** Navigation Compose 2.10.2
- **Initial visual direction:** Dark sci-fi with portal-green accents
- **Minimum Android version:** API 24

The original [RickiMorty repository](https://github.com/wanyoike-dennis/RickiMorty) is intentionally preserved and is not used as the working repository for this rewrite.

## Architecture

The application is organized as a multi-module project with clear boundaries:

- app: application entry point, Hilt application graph and app-level composition.
- core/*: shared infrastructure, network client, Room database, testing utilities and design system.
- domain/*: business models, repository contracts and use cases.
- data/*: remote/local data sources, mapping and repository implementations.
- feature/*: independent user-facing feature modules.

Presentation features depend on domain contracts, not directly on Retrofit DTOs or Room entities. Data implementations translate external and persisted representations into domain models.

## Foundation technology

- **Dependency injection:** Hilt with KSP.
- **Networking:** Retrofit, OkHttp and Kotlin Serialization.
- **Persistence:** Room with KSP.
- **Testing:** JUnit, MockK, Turbine, kotlinx-coroutines-test and MockWebServer are catalogued for shared test setup.
- **Build:** Gradle Kotlin DSL, version catalog, Android Gradle Plugin built-in Kotlin support and Jetpack Compose compiler plugin.

The public API base URL is `https://rickandmortyapi.com/api/`. Network and database dependencies are provided from Hilt's application-wide `SingletonComponent`.

The app shell now has a shared portal-themed design system and top-level destinations for Home, Characters, Locations, Episodes, Favourites and Settings. These feature screens are navigation/UI foundations; live API-backed content is planned for the character, location and episode implementation phases.

## Planned features

- Character discovery with pagination, search and filters.
- Character details, origin and location information, and episode appearances.
- Location and episode exploration.
- Favourites and offline access.
- Recently viewed and random discovery.
- Loading, empty, error and retry states.
- Accessible layouts and dark/light theme support.

## Development workflow

- main: stable, verified code.
- develop: integration branch.
- feature/*: focused implementation branches.

Changes are developed on feature branches, verified locally, and then proposed for integration into develop. Only tested integration milestones should move to main.

## Build

Open the project in Android Studio and allow Gradle sync to complete. Then run:

~~~powershell
.\gradlew.bat :app:assembleDebug
~~~

Run unit tests with:

~~~powershell
.\gradlew.bat test
~~~

## Roadmap

See docs/ROADMAP.md for the phase-by-phase delivery plan and completion status. Foundation items remain unchecked until the current branch passes local Gradle sync, build and tests.
