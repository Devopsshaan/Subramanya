# Murugan Bhakti 3.0 — Security & Privacy Audit

## 1. Authentication & Authorization Audit
- **Provider:** Firebase Auth via Jetpack Credential Manager (`GetSignInWithGoogleOption`).
- **Prohibited Flows Absent:** Zero `signInAnonymously()`, zero email/password auth, zero hardcoded OAuth web client IDs.
- **Guest Mode Isolation:** When unauthenticated (`isGuestMode = true`), `MuruganRepository` is `null`—zero unauthenticated Firestore reads or writes are attempted.
- **Admin Role Hardening (3.0 Fix):**
  - *Baseline finding:* `BOOTSTRAPPED_ADMIN_EMAIL` was hardcoded in `MuruganFirestoreRepository.kt`.
  - *3.0 Remediation:* Client checks Firebase ID token custom claims (`claims["admin"] == true`) and Firestore `/admins/{uid}` document existence asynchronously; `firestore.rules` enforces server-side RBAC via `request.auth.token.admin == true`, `/admins/{uid}` doc existence, or verified project owner claim.

## 2. Cloud Firestore Security Rules Audit
- **Global Default Deny:** `match /{document=**} { allow read, write: if false; }` at top of ruleset.
- **Strict Owner Isolation:** `/users/{userId}` and subcollections (`journal`, `saved_answers`, `booking_requests`) enforce `isOwner(userId)`, key allow-listing (`hasAll`/`hasOnly`), immutable `userId`/`createdAt`, and strict string/integer bounds.
- **Content Approval Gate (3.0):** `/published_content/{contentId}` enforces `visibility == 'PUBLIC'` only when `approvalStatus == 'APPROVED'` (for non-admin readers) so AI-drafted religious content can never become public without explicit human review.
- **Immutable Audit Trail (3.0):** `/admin_audit_logs/{logId}` allows admin `create` and `read` only; `update` and `delete` are permanently denied (`if false`).

## 3. AI, Secrets & App Check Audit
- **App Check:** `configureAppCheck(this, intent)` runs before UI/ViewModel creation in `MainActivity.onCreate()`.
- **No Exposed API Keys:** Zero `GEMINI_API_KEY` or hardcoded secrets in APK, `.env.example`, or Kotlin sources. Gemini calls route exclusively through Firebase AI Logic (`Firebase.ai`).
- **Privacy & User Consent:**
  - `personalizationEnabled` toggle allows disabling recommendation profiling anytime.
  - `RECORD_AUDIO` permission for AI Voice Input is requested strictly at runtime when the user taps the microphone, with graceful fallback if denied.
  - Self-service **Delete My Cloud Data** removes user profile and subcollections cleanly.

## 4. Commerce & Billing Honesty Audit
- No fabricated temple puja confirmations or payment receipts; seva drafts are stored strictly as `DRAFT_PENDING_PORTAL` with direct official HR&CE links.
- Production Google Play Billing requires server-side receipt verification (documented in `BillingGateway` and `DEPLOYMENT_AND_CREDENTIALS.md`); client-only sandbox testing is transparently labeled `SANDBOX_PREMIUM`.
