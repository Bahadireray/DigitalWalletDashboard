# Security Review — AuthManager.kt

## 1. Scope

This document is prepared for **Q2 — Security-Aware Code Review with AI Assistance** of the Digital Wallet Dashboard.

The supplied `AuthManager.kt` was reviewed as if it had been opened as a pull request for a fintech digital wallet application. The goal was to evaluate whether the implementation is safe enough to store and retrieve a user's authentication token and wallet PIN after biometric login.

This document includes:

- Manual review findings
- AI-assisted review prompt
- AI-assisted review response
- Manual review vs AI review comparison
- Corrected implementation summary
- Comparison between the initial risky approach and the corrected `SecureAuthManager`
- Remaining trade-offs and future improvements

---

## 2. Case Requirement Summary

The case expects two separate abilities to be demonstrated:

1. **Manual security review ability**

   Before using AI, the submitted authentication manager should be reviewed manually. The review should identify security vulnerabilities, architectural problems, missing functionality, Android best-practice violations and fintech-specific risks.

2. **AI-assisted review workflow**

   The same code should then be reviewed with AI assistance. The exact prompt and AI response should be documented. The AI findings should be compared with the manual findings.

3. **Corrected implementation**

   A production-oriented replacement should be written using:

   - Android Keystore for key material
   - `EncryptedSharedPreferences` or DataStore + Keystore for sensitive storage
   - `BiometricPrompt`
   - `BIOMETRIC_STRONG`
   - `CryptoObject`
   - A biometric-bound key invalidated by new biometric enrollment
   - A logout flow that actually clears stored credentials

---

## 3. Manual Review Findings

The original `AuthManager.kt` was treated as a pull request that should not be approved for a fintech wallet application.

### 3.1 Plain SharedPreferences usage for sensitive credentials

**Finding**

The original approach stores sensitive values such as token and wallet PIN in regular `SharedPreferences`.

**Why this is a problem**

Regular `SharedPreferences` are not encrypted by default. In a fintech context, storing an access token or wallet PIN in plain local storage is a critical risk.

**Impact**

If the device is compromised, rooted, backed up insecurely, or inspected through debug tooling, sensitive authentication material may be exposed.

**Recommended fix**

Use encrypted local storage. In this case, `EncryptedSharedPreferences` backed by AndroidX Security Crypto is appropriate. For stronger control, the actual credential payload should also be protected by an Android Keystore key that requires user authentication.

---

### 3.2 Token and wallet PIN should not be logged

**Finding**

Sensitive authentication values such as token or wallet PIN should never be written to logs.

**Why this is a problem**

Logs may be collected by crash reporting tools, viewed in Logcat, persisted by OEM tooling, or exposed during debugging.

**Impact**

A leaked token or PIN can lead to account takeover, unauthorized wallet access or fraudulent actions.

**Recommended fix**

Remove all logs that contain token, PIN, decrypted credential payloads or encryption material. Only generic event logs should be allowed, such as `biometric_auth_started` or `credential_save_failed`, without sensitive values.

---

### 3.3 Biometric success should not be treated as a simple boolean gate

**Finding**

A weak implementation usually checks biometric success and then reads credentials from storage. This makes biometric authentication only a UI gate.

**Why this is a problem**

If credentials can be read without being cryptographically bound to biometric authentication, an attacker may bypass the UI flow and access stored values directly.

**Impact**

The biometric prompt gives a false sense of security. The actual stored credentials are not protected by the biometric operation itself.

**Recommended fix**

Use `BiometricPrompt.CryptoObject`. Credentials should only be encrypted/decrypted through a `Cipher` initialized with a Keystore key that requires biometric authentication.

---

### 3.4 Strong biometric authentication is required for a wallet context

**Finding**

A fintech wallet should not rely on weak biometric modes or broad authenticator options unless explicitly justified.

**Why this is a problem**

Weak biometric modes may have lower security guarantees. Device credential fallback may be acceptable in some products, but for this case the requirement is specifically `BIOMETRIC_STRONG`.

**Impact**

The wallet login flow may be easier to bypass or less aligned with the case security requirement.

**Recommended fix**

Use:

```kotlin
BiometricManager.Authenticators.BIOMETRIC_STRONG
```

and configure the prompt with the same authenticator class.

---

### 3.5 No Android Keystore key binding

**Finding**

The original approach does not sufficiently bind credential encryption/decryption to a non-exportable Keystore key.

**Why this is a problem**

Without Android Keystore, key material may be stored or derived in application space. This is not suitable for protecting wallet credentials.

**Impact**

If key material is recoverable, the encrypted payload may be decrypted outside the intended biometric flow.

**Recommended fix**

Generate a `SecretKey` in `AndroidKeyStore` with:

- AES
- GCM block mode
- no padding
- user authentication required
- biometric enrollment invalidation enabled

---

### 3.6 Missing biometric enrollment invalidation handling

**Finding**

When a new biometric is enrolled, previously trusted biometric-bound keys should be invalidated.

**Why this is a problem**

If the key remains valid after biometric enrollment changes, a newly added fingerprint or face may gain access to existing wallet credentials.

**Impact**

A malicious or unauthorized biometric enrollment could unlock already stored wallet credentials.

**Recommended fix**

Use:

```kotlin
setInvalidatedByBiometricEnrollment(true)
```

and handle:

```kotlin
KeyPermanentlyInvalidatedException
```

by clearing stored credentials and requiring the user to log in again.

---

### 3.7 Logout must clear persisted credentials

**Finding**

Logout must clear both runtime state and stored credential data.

**Why this is a problem**

If logout only clears memory but leaves token/PIN in local storage, credentials may be reused after the user believes they have logged out.

**Impact**

User logout becomes incomplete and unsafe. Another session or attacker may recover persisted credentials.

**Recommended fix**

Logout should:

- clear encrypted preferences
- remove the Keystore entry
- clear in-memory state
- require a fresh login for the next session

---

### 3.8 Missing structured result and error handling

**Finding**

Authentication flows should not return only a generic boolean or raw error string.

**Why this is a problem**

Biometric login has multiple distinct outcomes:

- success
- cancellation
- no saved credentials
- biometric unavailable
- key invalidated
- generic failure

Treating them as one generic error makes the UI and recovery flow unclear.

**Impact**

The app may show the wrong message, retry incorrectly, or fail to clear invalid credentials.

**Recommended fix**

Use sealed result models such as:

```kotlin
sealed interface SecureAuthResult
sealed interface SecureSaveResult
```

---

### 3.9 Wallet PIN local storage is still a product-level risk

**Finding**

Even if encrypted, storing a wallet PIN locally is a sensitive design decision.

**Why this is a problem**

A wallet PIN is usually a high-risk secret. In many fintech products, PIN verification should be server-side or challenge-based.

**Impact**

Local PIN storage increases the blast radius if the local credential protection is ever bypassed.

**Recommended fix**

For this case, encrypted storage is acceptable because the requirement explicitly focuses on token and wallet PIN handling after biometric login. In a real production fintech system, a server-side challenge or re-authentication flow would be safer.

---

## 4. AI-Assisted Review Prompt

The same authentication code was then reviewed with AI assistance using the following prompt:

```text
You are reviewing an Android Kotlin AuthManager.kt file for a fintech digital wallet application.

Please review the code as if it were submitted in a pull request.

Focus especially on:
- token storage
- wallet PIN storage
- SharedPreferences usage
- biometric authentication
- Android Keystore usage
- whether biometric authentication is cryptographically bound
- logging of sensitive data
- logout behavior
- key invalidation when biometric enrollment changes
- error handling
- production readiness

List all security issues you find.
For each issue, explain:
1. why it is a problem,
2. what the risk is in a fintech wallet context,
3. how it should be fixed.

Then suggest a safer implementation approach using Android Keystore, EncryptedSharedPreferences and BiometricPrompt with BIOMETRIC_STRONG and CryptoObject.
```

---

## 5. AI-Assisted Review Response

The AI-assisted review identified the following issues and recommendations.

### 5.1 Plain SharedPreferences is unsafe for token and PIN storage

The AI noted that regular `SharedPreferences` should not be used for token or wallet PIN storage because values are not encrypted by default.

**AI recommendation**

Use `EncryptedSharedPreferences` or DataStore combined with Android Keystore.

---

### 5.2 Sensitive data should never be logged

The AI identified token/PIN logging as a critical issue.

**AI recommendation**

Remove any logs that contain:

- token values
- wallet PIN values
- decrypted credential payloads
- encryption keys
- IV/cipher payloads unless strictly needed and non-sensitive

---

### 5.3 Biometric authentication must be cryptographically bound

The AI noted that biometric success alone should not be used as permission to read credentials.

**AI recommendation**

Use `BiometricPrompt.CryptoObject` and decrypt credentials only through the authenticated cipher returned by the biometric prompt.

---

### 5.4 Android Keystore should hold cryptographic keys

The AI recommended generating a non-exportable key in Android Keystore.

**AI recommendation**

Use a Keystore-backed AES key with:

- GCM mode
- no padding
- user authentication required
- biometric enrollment invalidation enabled

---

### 5.5 Use BIOMETRIC_STRONG

The AI recommended using `BIOMETRIC_STRONG` for this fintech wallet case.

**AI recommendation**

Check availability with:

```kotlin
BiometricManager.Authenticators.BIOMETRIC_STRONG
```

and configure the prompt with the same authenticator.

---

### 5.6 Logout must remove stored credentials

The AI identified incomplete logout as a security risk.

**AI recommendation**

Logout should clear encrypted storage and delete the Keystore key entry.

---

### 5.7 Handle key invalidation

The AI noted that biometric enrollment changes can invalidate keys.

**AI recommendation**

Catch `KeyPermanentlyInvalidatedException`, clear stored data and require re-login.

---

### 5.8 Use explicit result models

The AI suggested modeling authentication results explicitly instead of relying on booleans or generic callbacks.

**AI recommendation**

Create result types for:

- success
- no saved credentials
- biometric unavailable
- cancelled
- key invalidated
- generic error

---

## 6. Manual Review vs AI Review Comparison

| Review Area | Manual Review | AI-Assisted Review | Result |
|---|---|---|---|
| Plain SharedPreferences risk | Found | Found | Confirmed |
| Token/PIN logging | Found | Found | Confirmed |
| Biometric used only as UI gate | Found | Found | Confirmed |
| Missing CryptoObject | Found | Found | Confirmed |
| Missing Android Keystore usage | Found | Found | Confirmed |
| Weak/broad authenticator risk | Found | Found | Confirmed |
| Missing logout cleanup | Found | Found | Confirmed |
| Missing biometric enrollment invalidation | Found | Found | Confirmed |
| Missing structured result modeling | Found | Found | Confirmed |
| Product-level risk of storing wallet PIN locally | Found | Partially found | Human review added more context |
| Fintech-specific trade-off explanation | Found | Partially found | Human review added stronger judgment |

### 6.1 Where AI added value

AI was useful for validating the manual findings and organizing them into clear categories. It also helped turn the review into an actionable checklist.

### 6.2 Where human judgment added value

Human judgment was more useful for fintech-specific trade-offs. The most important example is wallet PIN storage. AI correctly suggested encrypted storage, but the human review adds that a real fintech product should avoid local PIN storage where possible and prefer a server-side challenge or re-authentication flow.

### 6.3 Misleading or incomplete AI feedback

The AI response was generally aligned with the manual review. However, AI advice should not be applied blindly. For example, simply saying "use EncryptedSharedPreferences" is not enough if biometric authentication is not cryptographically bound to the decryption operation. The corrected implementation therefore uses both encrypted preferences and a biometric-bound Keystore key.

---

## 7. Corrected Implementation Summary

The corrected implementation is provided in:

```text
app/src/main/java/com/example/DigitalWalletDashboard/core/security/SecureAuthManager.kt
```

The implementation introduces the following improvements.

### 7.1 Encrypted local persistence

Credentials are persisted through `EncryptedSharedPreferences`.

This protects preference keys and values at rest and is safer than regular `SharedPreferences`.

### 7.2 Android Keystore key

The credential payload is encrypted/decrypted with an AES key generated in `AndroidKeyStore`.

The key is configured with:

- `KeyProperties.KEY_ALGORITHM_AES`
- `KeyProperties.BLOCK_MODE_GCM`
- `KeyProperties.ENCRYPTION_PADDING_NONE`
- `setUserAuthenticationRequired(true)`
- `setInvalidatedByBiometricEnrollment(true)`

For Android R and above, the key also uses:

```kotlin
setUserAuthenticationParameters(
    0,
    KeyProperties.AUTH_BIOMETRIC_STRONG
)
```

### 7.3 BiometricPrompt with CryptoObject

The corrected implementation does not treat biometric success as a simple boolean.

Instead:

- encryption uses a cipher passed to `BiometricPrompt.CryptoObject`
- decryption also uses a cipher passed to `BiometricPrompt.CryptoObject`
- credentials are only encrypted/decrypted after successful biometric-backed authentication

### 7.4 Strong biometric requirement

The implementation checks biometric availability with:

```kotlin
BiometricManager.Authenticators.BIOMETRIC_STRONG
```

and configures the prompt with the same requirement.

### 7.5 Key invalidation handling

If the biometric-bound key is invalidated, the implementation catches `KeyPermanentlyInvalidatedException`, clears stored data and returns a `KeyInvalidated` result.

### 7.6 Secure logout

The corrected `logout()` calls `clearStoredData()`.

That method clears:

- encrypted preferences
- the Android Keystore entry

This prevents old credentials from surviving after logout.

### 7.7 Structured result models

The corrected implementation defines:

```kotlin
sealed interface SecureAuthResult
sealed interface SecureSaveResult
```

This makes authentication outcomes explicit and easier for UI code to handle safely.

---

## 8. Comparison: Initial Risky Approach vs Corrected SecureAuthManager

| Area | Initial Risky Approach | Corrected SecureAuthManager |
|---|---|---|
| Credential storage | Plain or weak local storage risk | `EncryptedSharedPreferences` |
| Key storage | No strong Keystore binding | Android Keystore AES key |
| Biometric usage | Boolean-style gate risk | `BiometricPrompt.CryptoObject` |
| Authenticator strength | Weak/broad authenticator risk | `BIOMETRIC_STRONG` |
| PIN/token logging | Sensitive logging risk | No sensitive credential logging |
| Logout | May leave persisted data | Clears encrypted preferences and Keystore key |
| Biometric enrollment change | Not handled | Handles key invalidation |
| Error handling | Generic/ambiguous | Explicit sealed result types |
| Fintech readiness | Not approvable | Acceptable for case scope, with trade-offs |

---

## 9. Remaining Trade-Offs

The corrected implementation is significantly safer than the initial approach, but there are still important trade-offs.

### 9.1 Local wallet PIN storage

The implementation stores the wallet PIN in encrypted form because the case asks for token and wallet PIN handling after biometric login.

For a real fintech production app, local PIN storage should be avoided if possible. A safer approach would be:

- server-side PIN verification
- challenge-response authentication
- short-lived access tokens
- refresh token rotation
- risk-based re-authentication
- device binding

### 9.2 Full session lifecycle is outside this class

This class protects stored credentials, but a full fintech authentication design also needs:

- token expiration handling
- refresh-token rotation
- backend revocation
- suspicious device detection
- app integrity checks
- secure network layer
- certificate pinning decision
- root/debug/emulator risk policy

### 9.3 Error messages should be productized

The current implementation returns structured results, which is good. In a real product, raw exception messages should be mapped to generic user-facing messages and detailed errors should be sent only to safe internal telemetry.

### 9.4 Dependency Injection could replace singleton access

The current `SecureAuthManager` uses a singleton-style `getInstance()` accessor. This is acceptable for the case scope, but in the wider app architecture, providing it through Hilt would make testing and lifecycle management cleaner.

---

## 10. Final Review Decision

The original `AuthManager.kt` should not be approved for a fintech wallet application because it has critical risks around sensitive credential storage, biometric handling and logout behavior.

The corrected `SecureAuthManager` is acceptable for the case study because it addresses the main requirements:

- encrypted storage
- Android Keystore
- biometric-bound cryptographic operation
- `BIOMETRIC_STRONG`
- key invalidation handling
- secure logout
- structured result modeling

For a real production fintech system, I would still recommend avoiding local wallet PIN storage entirely and replacing it with a server-side challenge or re-authentication flow.

---

## 11. Files

Corrected implementation:

```text
app/src/main/java/com/example/DigitalWalletDashboard/core/security/SecureAuthManager.kt
```

Result models:

```text
app/src/main/java/com/example/DigitalWalletDashboard/core/security/SecureAuthResult.kt
app/src/main/java/com/example/DigitalWalletDashboard/core/security/SecureSaveResult.kt
```

