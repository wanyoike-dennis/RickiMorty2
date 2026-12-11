# RickiMorty 2.0 — Delivery Roadmap

This roadmap is the project source of truth. Update checkboxes only after implementation and verification.

## Phase 1 — Project foundation and architecture
- [x] Create separate repository and preserve original.
- [x] Establish application identity, package ID and branch workflow.
- [x] Configure multi-module structure and separate app/core/domain/data/feature modules.
- [x] Establish theme, Hilt/KSP, network client and Room foundation.
- [x] Verify initial debug build and unit tests.

## Phase 2 — Design system and navigation
- [x] Reusable palette, typography, spacing, shapes and components.
- [x] Navigation for Home, Characters, Locations, Episodes, Favourites and Settings.
- [x] Responsive layouts and shared loading/error/empty states.

**Verification:** User confirmed build, tests and visual review.

## Phase 3 — Character explorer
**Status: implemented and locally verified on feature/character-explorer.**
- [x] API-backed search and status/species/gender filters.
- [x] Room-backed Paging 3 and offline character cache.
- [x] Mapping, Hilt bindings and unit tests.

## Phase 4 — Character details
**Status: implemented and automated verification complete on feature/character-details.**
- [x] Profile, status, origin, last-known location and episode appearances.
- [x] Loading, error, retry, click-through and back navigation.
- [x] ViewModel success/error tests.
- [ ] Connect episode rows to episode detail navigation.
- [ ] Manual review of character details.

## Phase 5 — Locations and episodes
**Locations:** Implemented and locally verified on feature/locations-explorer. User approved restored cosmic redesign.
**Episodes:** Implemented and manually verified on feature/episodes-explorer. User confirmed loading, search, season filters, pagination, episode details, character appearances and character navigation.
- [x] Location list, details and resident-to-character navigation.
- [x] Episode list, search, season filtering and pagination.
- [x] Episode details and character appearances.
- [x] Character navigation, automated tests and manual verification.

## Phase 6 — Favourites and offline support
**Status: implemented on feature/favourites-offline; build, tests and offline behaviour locally verified by the user. PR #8 remains open and unmerged.**
- [x] Persist character and location favourites independently of paged API caches.
- [x] Add saved-item controls to explorer cards and detail screens.
- [x] Implement searchable saved collection with navigation and removal.
- [x] Support offline detail snapshots for saved characters and locations.
- [x] Add Room-backed Paging 3 caches for location and episode lists, isolated by filter query.
- [x] Cache full location details and resident snapshots after opening a location online.
- [x] Cache full episode details and character appearance snapshots after opening an episode online.
- [x] Refresh location/episode list caches when their explorer opens without discarding cached detail snapshots.
- [x] Isolate character cache membership by filter query and preserve previous query caches.
- [x] Add persistence, repository, ViewModel and offline fallback tests.
- [x] Verify Room migrations, build, tests and manual offline behaviour.

## Phase 7 — Discovery enhancements
**Status: core discovery implementation verified on feature/discovery-enhancements. User confirmed successful local unit tests, debug build and manual device testing. Explorer search/filter refinements remain for the quality review.**

### Recently viewed
- [x] Add a Room-backed recently viewed history for characters, locations and episodes.
- [x] Record an item only after its detail request succeeds.
- [x] Deduplicate repeat visits and keep the most recent items first.
- [x] Display recent items on Home and navigate to their existing detail routes.
- [x] Preserve history across app restarts and make it available offline.

### Random discovery
- [x] Add a domain discovery contract and use case for random characters, locations and episodes.
- [x] Select random results using API pagination metadata; do not hardcode record counts.
- [x] Add a Home-screen "Surprise me" experience with loading, error and retry states.
- [x] Navigate random results to the existing detail routes.

### Verification
- [x] Add repository, ViewModel and persistence tests; verify Room migration 5 to 6.
- [x] Verify build and unit tests.
- [x] Manually verify random discovery, detail navigation, recent history persistence and offline/error behaviour on an Android device.

### Explorer refinements
- [ ] Review search/filter UX across all three explorers.
- [ ] Improve filter discoverability and reset/active-filter feedback without regressing Paging 3 or offline query caches.

## Phase 8 — Quality and accessibility
- [ ] Unit/integration/UI tests, accessibility, performance and edge cases.

## Phase 9 — Release preparation
- [ ] Branding, signing, APK/AAB, screenshots, release notes and setup documentation.

## Working rules
1. Keep modules focused and avoid circular dependencies.
2. UI consumes domain models, never API DTOs or database entities.
3. Keep network and database implementations behind repository contracts.
4. Add tests alongside business logic.
5. Do not mark work complete until builds, tests and manual verification pass.
