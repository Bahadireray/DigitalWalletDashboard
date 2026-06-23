# Q2 — Security-Aware Code Review

## 1. Manual Review

Reviewed file: `AuthManager.kt`

### Critical security issues

1. `saveUserCredentials(token, pin)` stores the authentication token and wallet PIN in plain `SharedPreferences`.
   - Impact: On a compromised, backed-up, debugged, or rooted device, the token and PIN can be extracted.
   - Fintech risk: Account takeover and unauthorized wallet access.

2. `Log.d("AuthManager", "Saved credentials token=$token pin=$pin")` logs secrets.
   - Impact: Secrets can leak through Logcat, crash reports, device debugging, or third-party log collectors.
   - Fintech risk: Direct credential exposure.

3. `walletPin` is stored locally.
   - Impact: A wallet PIN should ideally be verified server-side or transformed into a non-reversible verifier. If the case requires local storage, it must be encrypted with hardware-backed key material and biometric gating.
   - Fintech risk: Local PIN compromise.

4. Biometric authentication returns only `Boolean` and does not use a `CryptoObject`.
   - Impact: A hooked or tampered callback could call `completion(true)` without unlocking any cryptographic key.
   - Fintech risk: Biometric prompt becomes a UI gate, not a cryptographic proof.

5. `BIOMETRIC_WEAK or DEVICE_CREDENTIAL` is too permissive for wallet credential release.
   - Impact: Weak biometrics are Class 2; they are not appropriate for decrypting wallet credentials.
   - Fintech risk: Lower assurance unlock path.

6. No Android Keystore usage.
   - Impact: There is no hardware-backed or OS-protected key material.
   - Fintech risk: Encrypted-at-rest requirement is not met.

7. No biometric enrollment invalidation.
   - Impact: If a new fingerprint or face is enrolled, previously stored credentials remain valid.
   - Fintech risk: A newly enrolled biometric could unlock old wallet data.

8. `logout()` only clears in-memory fields.
   - Impact: Token and PIN remain in SharedPreferences and are reloaded on next app start.
   - Fintech risk: Logout is not real logout.

### Architectural and Android best-practice issues

9. `AuthManager.getInstance(context)` uses the passed `Context` directly.
   - Impact: If an Activity context is passed, the singleton can leak it.
   - Fix: Store `context.applicationContext`.

10. Public mutable `currentToken` and `walletPin` fields keep secrets in memory.
    - Impact: Any caller can read or mutate them; memory lifetime is uncontrolled.
    - Fix: Return credentials only after successful cryptographic biometric authentication.

11. Uses `commit()` on the main thread and ignores its result.
    - Impact: Synchronous disk I/O can block UI; failed persistence is not handled.
    - Fix: Use encrypted storage and handle save result.

12. `Executors.newSingleThreadExecutor()` is created per authentication and never shut down.
    - Impact: Thread leaks.
    - Fix: Use `ContextCompat.getMainExecutor(activity)`.

13. Biometric callback may run off the main thread.
    - Impact: UI state updates from callback can be unsafe.
    - Fix: Use the main executor.

14. `onAuthenticationFailed()` is not handled.
    - Impact: Failed biometric attempts are invisible to the app.
    - Fix: Handle failed attempts separately from terminal errors.

15. There is no biometric availability check.
    - Impact: The app launches biometric prompt without checking if the device can authenticate.
    - Fix: Use `BiometricManager.canAuthenticate(BIOMETRIC_STRONG)`.

16. Error states are collapsed into `false`.
    - Impact: Cancellation, lockout, hardware unavailable, no enrollment, and cryptographic failure are indistinguishable.
    - Fix: Return typed results.

17. Persistence, biometric UI, session state, and logging are mixed in one singleton.
    - Impact: Hard to test and hard to reason about.
    - Fix: Prefer injected dependencies; keep the class small and explicit.

## 2. AI-Assisted Review

### Prompt used

```text
Review the following Android Kotlin AuthManager class for a consumer-facing fintech wallet app. Focus on security vulnerabilities, Android best practices, biometric authentication correctness, sensitive data storage, logout behavior, architectural problems, and production readiness. Be specific and propose a corrected approach using Android Keystore, EncryptedSharedPreferences or DataStore, and BiometricPrompt with CryptoObject.

[AuthManager.kt pasted here]
```

### AI response summary

The AI correctly identified these issues:

- Plain SharedPreferences for token and PIN.
- Logging secrets.
- Logout does not clear persisted data.
- BiometricPrompt uses no CryptoObject.
- BIOMETRIC_WEAK is not enough for high-risk wallet access.
- Device credential fallback weakens biometric-bound assumptions.
- Context leak risk through singleton.
- Public mutable token and PIN fields.
- No biometric availability checks.
- No typed error handling.

The AI suggested:

- Android Keystore.
- EncryptedSharedPreferences.
- BIOMETRIC_STRONG.
- CryptoObject.
- Clearing data and deleting Keystore alias on logout.

### Comparison

The manual review focused more on fintech-specific impact: account takeover, wallet PIN handling, and why a Boolean biometric result is not enough. The AI added value by quickly grouping Android-specific fixes and reminding about `BiometricManager.canAuthenticate()`.

The AI's first answer was slightly too optimistic about just using `EncryptedSharedPreferences`. For this case, encrypted preferences alone are not enough because the biometric must unlock cryptographic key material through a `CryptoObject`. The approved implementation therefore stores ciphertext in encrypted preferences, but decryption requires a biometric-bound Android Keystore key.

## 3. Corrected Implementation

See:

```text
app/src/main/java/com/example/DigitalWalletDashboard/core/security/SecureAuthManager.kt
```

The corrected implementation:

- Uses `AndroidKeyStore` for AES key material.
- Uses AES/GCM/NoPadding.
- Requires user authentication for every key use.
- Uses `BIOMETRIC_STRONG`.
- Uses `BiometricPrompt.CryptoObject`.
- Uses `setInvalidatedByBiometricEnrollment(true)`.
- Stores encrypted payload and IV in `EncryptedSharedPreferences`.
- Uses `ContextCompat.getMainExecutor(activity)`.
- Returns typed results instead of raw Boolean.
- Clears encrypted preferences and deletes the Keystore alias on logout.

Note: In a real fintech product, I would avoid storing the wallet PIN locally if the backend can verify it. Since the case explicitly asks to handle token and wallet PIN storage, the implementation stores them only as biometric-bound encrypted payload.
