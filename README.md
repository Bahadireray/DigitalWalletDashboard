# Digital Wallet Dashboard

This repository contains a Jetpack Compose implementation of the **Digital Wallet Dashboard** case study and a security-aware review / corrected implementation of the supplied `AuthManager.kt`.

The goal of the project is not only to build the requested UI, but also to demonstrate clean architecture decisions, predictable state handling, mock-to-real-service replaceability, and security-aware credential handling for a fintech wallet context.

---

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- MVVM
- Clean Architecture style package boundaries
- Hilt Dependency Injection
- KSP
- StateFlow + lifecycle-aware collection
- SavedStateHandle for lightweight state restoration
- Retrofit-ready data layer
- OkHttp
- Gson
- Android Keystore
- AndroidX Security Crypto
- BiometricPrompt with `BIOMETRIC_STRONG` and `CryptoObject`
- Timber for debug logging

---

## Build & Run

### Requirements

- Latest stable Android Studio
- JDK 17
- Android SDK 35
- minSdk 24+

### Run from Android Studio

Open the project in Android Studio and run the `app` configuration on an emulator or physical device.

### Run from Terminal

On macOS / Linux:

```bash
./gradlew :app:assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
```

---

## Case Coverage

## Q1 — Digital Wallet Dashboard

Implemented under:

```text
app/src/main/java/com/example/digitalwalletdashboard/presentation/wallet
```

The Wallet tab includes:

- Wallet balance card
- Top Up action placeholder
- Linked children horizontal list
- Recent transactions vertical list
- Income / expense visual separation
- Loaded state
- Empty state
- Error state with Retry
- Bottom navigation with Wallet, Activity and Profile tabs
- Placeholder screens for Activity and Profile
- Light and Dark mode support
- Lifecycle-aware state collection
- State survival through ViewModel and StateFlow

The final user-facing UI does not expose developer-only state switch controls. Loaded, Empty and Error states are represented through the shared `UiLoadState` model and are covered with dedicated Compose previews.

---

## Screenshots

The following screenshots show the main Wallet Dashboard UI states and visual layout.

| Dashboard 1 | Dashboard 2 | Dashboard 3 |
|---|---|---|
| ![Dashboard 1](docs/screenshots/dashboard_1.png) | ![Dashboard 2](docs/screenshots/dashboard_2.png) | ![Dashboard 3](docs/screenshots/dashboard_3.png) |

---

## Q2 — Security-Aware Code Review

Implemented and documented under:

```text
docs/security_review.md
app/src/main/java/com/example/digitalwalletdashboard/core/security/SecureAuthManager.kt
```

The security review document includes:

- Manual review findings
- AI-assisted review prompt
- AI-assisted review response
- Comparison between manual and AI findings
- Corrected implementation summary
- Security assumptions and trade-offs

The corrected implementation uses:

- Android Keystore for cryptographic key material
- AES/GCM/NoPadding
- Biometric-bound key usage
- `BIOMETRIC_STRONG`
- `BiometricPrompt.CryptoObject`
- Key invalidation after biometric enrollment changes
- EncryptedSharedPreferences for encrypted local persistence
- Logout that clears both encrypted preferences and the Keystore entry
- Structured authentication result models

Important security note: this implementation stores encrypted credentials because the case explicitly focuses on biometric login with a token and wallet PIN. In a real fintech product, locally storing a wallet PIN should be avoided where possible. A server-side challenge, short-lived access token, refresh token rotation, or full re-authentication flow would be safer.

---

## Architecture

The project follows a Clean Architecture inspired structure:

```text
app/             Application, Activity, Navigation
di/              Hilt modules
core/            Error handling, UI primitives, security, utilities
domain/          Models, repository interfaces, use cases
data/            DTOs, mock service, mappers, repository implementation
presentation/    Route, ViewModel, UI state/event, Compose screens
```

### Why MVVM + Clean Architecture?

The Wallet screen is a fintech-style dashboard that can grow over time. The UI layer should not depend directly on mock data, Retrofit, local persistence, or security implementation details.

The selected structure keeps responsibilities separated:

- Compose screens render immutable UI state and send user events.
- ViewModel owns screen state and event handling.
- UseCase represents the dashboard loading interaction.
- Repository hides data source details.
- Data layer can switch from mock data to a real API implementation without changing the UI or ViewModel.

---

## Data Flow

Current dashboard flow:

```text
WalletDashboardScreen
        ↓
WalletDashboardViewModel
        ↓
GetWalletDashboardUseCase
        ↓
WalletRepository
        ↓
WalletService
        ↓
MockWalletService
```

The repository depends on the `WalletService` abstraction. The current implementation binds `MockWalletService` for the case study. A future Retrofit-backed implementation can be bound to the same abstraction without changing the presentation layer.

---

## UI State Management

The dashboard uses one immutable UI state object:

```kotlin
data class WalletDashboardUiState(
    val scenario: DashboardScenario = DashboardScenario.Loaded,
    val dashboardState: UiLoadState<WalletDashboard> = UiLoadState.Loading
)
```

The loading result is modeled with a sealed interface:

```kotlin
sealed interface UiLoadState<out T> {
    data object Loading : UiLoadState<Nothing>
    data class Success<T>(val data: T) : UiLoadState<T>
    data class Error(val message: UiText) : UiLoadState<Nothing>
}
```

This makes the screen predictable because every UI branch is rendered from a single source of truth.

---

## Configuration Change & Process Death Handling

The dashboard state survives configuration changes through `ViewModel` and `StateFlow`.

`SavedStateHandle` is used for lightweight state restoration where needed, while the full dashboard response is not persisted unnecessarily. This keeps the screen resilient without introducing local cache complexity outside the case scope.

---

## Error Handling

The project uses a small shared error mapping layer:

```text
Throwable
   ↓
AppError
   ↓
UiText
   ↓
Snackbar / ErrorScreen
```

This keeps user-facing messages consistent across the app. The dashboard error state shows a friendly message and a Retry action.

### Session Expiration Handling

HTTP 401 responses are mapped into a dedicated `AppError.SessionExpired` state through the shared `ErrorMapper`.

This keeps unauthorized/session-expired handling centralized instead of spreading HTTP status checks across ViewModels or repositories.

In a real production application, this state would trigger secure logout, local credential cleanup and navigation to the login flow. A full token refresh flow is intentionally not implemented because authentication endpoints are outside the scope of this case study.

---

## Network Layer

The project includes a Retrofit-ready network setup under the Hilt `NetworkModule`.

The network layer provides:

- `Gson`
- `OkHttpClient`
- `Retrofit`
- request timeout configuration
- debug-only basic HTTP logging

The current dashboard implementation uses mock data, but the network module is intentionally kept ready so that a real API-backed `WalletService` can replace the mock implementation later.

---

## Mock Data Strategy

The mock provider supports the required case scenarios:

- Loaded dashboard
- Empty dashboard
- Error dashboard

Amount fields are represented as `BigDecimal` in DTO/domain mapping to avoid floating-point precision problems in a wallet context.

---

## Security Findings Summary

The original `AuthManager.kt` was treated as a pull request that should not be approved for a fintech wallet application.

Critical issues identified:

- Plain SharedPreferences usage for token and wallet PIN
- Sensitive token / PIN logging
- Biometric authentication not cryptographically bound to the stored credentials
- Weak or broad authenticator usage
- Logout not clearing persisted credentials
- In-memory sensitive state with unclear lifecycle
- Missing key invalidation handling
- Missing structured result/error modeling

The corrected implementation improves this by requiring strong biometric authentication and using a biometric-bound Keystore key before decrypting locally stored credentials.

Full manual review, AI-assisted review prompt, AI response and comparison are documented in:

```text
docs/security_review.md
```

---

## UI / UX Notes

The UI follows a clean wallet dashboard style:

- Clear balance presentation
- Card-based layout
- Strong visual distinction between income and expense
- Linked child wallet cards
- Empty state for new wallet users
- Error state with retry action
- Material 3 components
- Light / Dark mode support
- Non-functional tabs clearly presented as placeholders

---

## Known Trade-offs

The following items are intentionally kept simple because they are outside the case scope:

- Activity and Profile tabs are placeholders.
- Top Up action currently shows a message instead of starting a payment flow.
- The repository uses mock data instead of a real backend.
- No offline cache is implemented.
- No pagination is implemented for transactions.
- A full login/session lifecycle is outside the scope.
- A full refresh-token flow is not implemented because authentication endpoints are not part of the case.
- The security implementation is production-oriented for local credential protection, but a real fintech product should still prefer server-side verification for highly sensitive operations.

---

## Suggested Future Improvements

- Add a real Retrofit-backed wallet API implementation
- Add pull-to-refresh
- Add ViewModel unit tests
- Add mapper tests for amount, date, transaction type and status conversion
- Add Compose UI tests for Loaded, Empty and Error states
- Add screenshot tests for light/dark mode
- Add transaction filtering
- Add child detail navigation
- Add real Top Up flow
- Add token expiration and refresh handling
- Add secure logout navigation for session expiration
- Replace local PIN storage with server-side challenge verification in a real fintech product

---

## Project Summary

This project demonstrates:

- Production-oriented Compose screen structure
- Clean separation between UI, domain and data layers
- Replaceable mock data source
- Predictable UI state handling
- Dedicated Loaded, Empty and Error state handling
- Centralized error mapping including session expiration
- Security-aware Android credential handling
- Clear documentation of architecture, limitations and trade-offs
