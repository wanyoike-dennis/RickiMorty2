# RickiMorty 2.0 — Delivery Roadmap

This roadmap is the project source of truth. Update checkboxes only after implementation and verification.

## Phase 1 — Project foundation and architecture

- [x] Create a separate public repository; preserve the original repository.
- [x] Establish the Android application identity and package ID.
- [x] Establish the main, develop and feature-branch workflow.
- [x] Configure the initial multi-module Gradle structure.
- [x] Separate app, core, domain, data and feature modules.
- [x] Establish the dark sci-fi / portal-green theme foundation.
- [x] Add dependency injection and verify module wiring (Hilt/KSP application graph; debug build passed).
- [x] Add the network client and API configuration (OkHttp, Retrofit, Kotlin Serialization and Rick and Morty endpoints; debug build passed).
- [x] Add the database foundation and persistence configuration (Room database, character entity/DAO and Hilt providers; debug build passed).
- [x] Run Gradle sync, debug build and unit tests on the updated branch (user-confirmed successful build and test run).

## Phase 2 — Design system and navigation

- [x] Build reusable colors, typography, spacing, shapes and components (shared portal palette, typography, cards, section headings and search field; debug build and tests passed).
- [x] Establish app navigation and top-level destinations (Compose navigation shell with Home, Characters, Locations, Episodes, Favourites and Settings; all screens manually reviewed and confirmed working).
- [x] Add responsive layouts and shared loading/error/empty states (shared feedback components and screen layouts; build, tests and user visual review passed).

**Phase 2 verification:** User confirmed `:app:assembleDebug` and `test` both completed successfully, and confirmed every screen looks good on device/emulator. The native-library strip warning did not prevent packaging or build success.

## Phase 3 — Character explorer

**Status: complete on `feature/character-explorer`.** The implementation includes domain character/filter models, repository contract and use case; API query filters; Room-backed Paging 3 RemoteMediator; page-aware local cache; mapping; Hilt bindings; debounced search; status/species/gender filters; character grid and image loading; and mapper/filter unit tests.

- [x] Implement and verify the remote data source and repository.
- [x] Implement and verify Paging 3 character pagination and Room cache.
- [x] Implement and verify search and status/species/gender filters.
- [x] Add and pass unit tests for pagination, mapping and ViewModel state.

**Phase 3 verification:** User confirmed `:app:assembleDebug` and `test` both completed successfully, launched the app successfully, and manually verified character loading, search, all three filters, pagination and offline caching.

## Phase 4 — Character details

**Status: implementation and automated verification complete on `feature/character-details`; stacked PR #4 is ready for review.**

- [x] Character profile and status.
- [x] Origin and last-known location.
- [x] Episode appearances with episode titles, codes and air dates.
- [x] Loading, error and retry states.
- [x] Character-card click-through, detail route and back navigation.
- [x] Add and pass ViewModel success/error tests.
- [ ] Connect episode rows to episode detail navigation when Phase 5 introduces episode detail destinations.
- [ ] Manual on-device review of the details screen.

**Phase 4 verification:** User confirmed `.\gradlew.bat :app:assembleDebug` completed successfully in 3m 48s and `.\gradlew.bat test` completed successfully in 52s. Manual visual verification of the new details screen remains outstanding.

## Phase 5 — Locations and episodes

- [ ] Location list, detail and resident navigation.
- [ ] Episode list, detail and character navigation.

## Phase 6 — Favourites and offline support

- [ ] Add feature-specific cache policies and database migrations.
- [ ] Favourite management.
- [ ] Cached content, sync strategy and offline states.

## Phase 7 — Discovery enhancements

- [ ] Random character discovery.
- [ ] Recently viewed content.
- [ ] Improved search and filters.

## Phase 8 — Quality and accessibility

- [ ] Unit, integration and Compose UI tests.
- [ ] Accessibility review.
- [ ] Performance and memory review.
- [ ] Error handling and edge-case review.

## Phase 9 — Release preparation

- [ ] App icon and final branding.
- [ ] Release signing and build configuration.
- [ ] Generate and verify APK/AAB.
- [ ] Screenshots, release notes and setup documentation.

## Working rules

1. Keep modules focused and avoid circular dependencies.
2. UI consumes domain models, never API DTOs or database entities.
3. Keep network and database implementations behind domain repository contracts.
4. Add tests alongside business logic, not only at the end.
5. Do not mark a roadmap item complete until its build/tests or manual verification pass.


## Visual redesign — in progress on `feature/visual-redesign`

- [x] Establish the multiverse visual direction and cosmic palette.
- [x] Redesign the Home discovery experience with portal artwork and expedition cards.
- [x] Redesign the Characters explorer and character cards while preserving search, filters and paging.
- [x] User-confirmed local debug build, tests and manual review of Home and Characters.
- [x] Apply the visual direction to the Locations, Episodes, Saved and Settings placeholder screens.
- [ ] User-confirmed build, tests and manual review of Locations, Episodes, Saved and Settings.
- [ ] Review and refine the app navigation shell and shared screen transitions.

The visual redesign is intentionally separate from implementing the Locations and Episodes data features. Their screens remain presentation placeholders until their feature phases begin.
