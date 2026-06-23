# Architecture Notes

## Q1 — Wallet Dashboard

I used the same architecture style as the reference project: `app`, `core`, `data`, `domain`, `di`, and `presentation` packages.

## Why MVVM + Clean boundaries

A fintech wallet screen is likely to grow into top-up flows, card operations, spending controls, approvals, statements, and profile restrictions. For that reason, I avoided placing data-fetching or formatting decisions directly inside composables.

The presentation layer uses:

- `WalletDashboardRoute` for collecting state and connecting the ViewModel to the UI.
- `WalletDashboardViewModel` for state ownership and user events.
- `WalletDashboardUiState` and `WalletDashboardUiEvent` for one-directional state and event flow.
- Stateless composables for rendering.

The domain layer owns:

- `Wallet`, `ChildProfile`, `WalletTransaction`, and `WalletDashboard` models.
- `WalletRepository` interface.
- `GetWalletDashboardUseCase`.

The data layer owns:

- DTOs matching the mock JSON.
- `WalletService` abstraction.
- `MockWalletService`, which can be replaced by a Retrofit-backed implementation.
- `WalletRepositoryImpl`, which maps DTOs into domain models.

## State management

I used `MutableStateFlow` in the ViewModel and `collectAsStateWithLifecycle()` in Compose. This matches production Compose usage because it is lifecycle-aware, testable, coroutine-friendly, and keeps business state outside the UI tree.

## Configuration changes and process death

Configuration changes are handled by the ViewModel. The dashboard state is exposed as `StateFlow`, so rotation does not recreate the state from the composable.

For process death, the selected dashboard scenario is saved in `SavedStateHandle`. The actual dashboard payload is intentionally reloaded from the repository rather than stored entirely in the saved state because wallet data is financial and can become stale quickly.

## Error handling

The ViewModel reuses the reference-style `BaseViewModel` and `ErrorMapper`. Exceptions are mapped to `UiText`, and the screen receives a `UiLoadState.Error` with a user-friendly message and Retry action.

## Money handling

Amounts are represented with `BigDecimal`, not `Double`, to avoid floating-point surprises in a fintech context.

## Improvements with more time

- Add repository-level disk cache with Room.
- Add UI tests for loaded, empty, and error states.
- Add screenshot tests for light/dark mode.
- Add analytics only for non-sensitive screen events.
- Add accessibility audit for TalkBack and dynamic font sizes.
