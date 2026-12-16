# Murugan Bhakti 4.2 — Security & Privacy Audit Report

**Project:** Murugan Bhakti (`com.aistudio.muruganbhakti.vkmrqp`)  
**Firestore Database:** `ai-studio-android-muruganb-703a9de2-9631-496f-8b98-bcb9011c776a`  
**Audit Date:** 2026-12-16  
**Live Firestore Rules Deployment:** Completed (`deploy_firebase`)

---

## 1. Security Controls Verified in Version 4.2

### 1.1 Zero Client-Side Secrets & API Key Isolation
- **Verification:** Static grep across `app/src/main/`, `functions/`, and `firestore.rules` confirmed **0** hardcoded Google/YouTube/Gemini API keys (`AIza...`), **0** service account keys, and **0** hardcoded admin emails.
- **Gemini AI:** Uses **Firebase AI Logic** (`Firebase.ai`) authenticated with Firebase App Check — no `GEMINI_API_KEY` is shipped in the APK.
- **YouTube Data API v3:** Kept exclusively inside Firebase Cloud Functions (`functions/index.js`) via Google Cloud Secret Manager (`defineSecret("YOUTUBE_API_KEY")`).
- **Google Play Receipt Verification:** Kept exclusively inside Firebase Cloud Functions (`defineSecret("GOOGLE_PLAY_SERVICE_ACCOUNT_JSON")`).

### 1.2 Zero-Trust Authentication & Pure Server-Controlled RBAC
- **Authentication:** Google Sign-In via Jetpack `CredentialManager` (`GetSignInWithGoogleOption`) + offline local-only Guest Mode. `signInAnonymously()` is completely absent from the codebase.
- **Admin RBAC:** `isAdmin()` in `firestore.rules` strictly requires either Firebase Auth custom claim `request.auth.token.admin == true` OR a server-provisioned `/admins/{uid}` allowlist document. Legacy hardcoded email checks are permanently removed and regression-tested (`firestore.test.js` Test 6).
- **Mandatory Human AI Approval Gate:** Any AI-assisted content (`aiAssisted == true`) created in `/published_content/{contentId}` is blocked by Firestore rules from entering `visibility == 'PUBLIC'` or `approvalStatus == 'APPROVED'` until an admin performs a separate review update.

### 1.3 Zero-Trust Subscription & Billing Integrity
- **Anti-Forgery Profile Rules:** Client writes to `/users/{userId}` can only set `subscriptionTier` to `FREE` or `SANDBOX_PREMIUM`. Attempting to write `MONTHLY`, `ANNUAL`, `FAMILY`, or `LEARNING_PASS` directly to the profile fails at Firestore Rules (`Test 2`) and is ignored by `EntitlementResolver` (`MuruganBhaktiUnitTest`).
- **Read-Only Server Entitlements & History Ledger:** Both `/users/{userId}/entitlements/{entitlementId}` and `/users/{userId}/subscription_history/{eventId}` enforce `allow create, update, delete: if false;` — even admin clients cannot tamper with billing records (`Tests 3, 15`).
- **Inactive Lifecycle Enforcement:** `PAUSED`, `REFUNDED`, `REVOKED`, `ON_HOLD`, `EXPIRED`, and `verifiedServerSide == false` entitlements are strictly denied active paid access (`functions.test.js` Tests 2–3, `MuruganBhaktiUnitTest` J10).

### 1.4 Exhaustive O(1) Element-by-Element List Validation
- `isValidStringList64` and `isValidStringList48` mathematically validate **every** element at **every** index in `visitedTemples`, `favoriteStreamIds`, `subscribedAlertTempleIds`, `bookmarkedVerseIds`, `watchedVideoIds`, and `ai_knowledge_sources.keywords` (rejecting integers, booleans, maps, empty strings, and oversized strings at any slot — verified in `firestore.test.js` Test 10).

### 1.5 Backend Endpoint Hardening & SSRF Protections
- **Android Client (`YouTubeLiveDiscoveryService.isSafeHttpsEndpoint`):** Strictly requires `https://` and rejects `localhost`, `127.*`, `10.*`, `192.168.*`, and `169.254.*` in production code paths.
- **Cloud Functions (`functions/index.js`):**
  - Verifies Firebase Auth ID tokens (`admin.auth().verifyIdToken`) on both `discoverLiveDarshan` and `verifyPlayPurchase`.
  - Enforces strict regex validation for `channelId` (`^UC[A-Za-z0-9_-]{22}$`) and `videoId` (`^[A-Za-z0-9_-]{11}$`).
  - Enforces per-UID discovery rate limiting (`20 requests/minute`) and a 60-second TTL cache to prevent YouTube API quota exhaustion (`functions.test.js` Tests 4–5).
  - Never promotes `RECORDED` archive videos to `LIVE` status.

### 1.6 Google Play Policy & Privacy Compliance
- **Zero Broad Storage Permissions:** Static scan verified zero occurrences of `READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, or `READ_MEDIA_VIDEO`.
- **Transparent Seva Drafts:** `/users/{userId}/booking_requests/{requestId}` enforces `status == 'DRAFT_PENDING_PORTAL'` and rejects client-fabricated `CONFIRMED` booking records (`firestore.test.js` Test 5).
- **Full Right-to-Erasure:** Users can permanently delete their profile, journal, saved answers, seva drafts, AI usage logs, and support tickets (`firestore.test.js` Test 13), while cross-user deletion is strictly denied.
- **Privacy & Accessibility Preferences:** `personalizationEnabled` and `reducedMotionEnabled` are explicitly schema-validated booleans on user profiles.

---

## 2. Live Rules & Automated Security Test Summary

| Suite | Tests Executed | Passed | Failed | Target |
| :--- | :---: | :---: | :---: | :--- |
| Firestore Security Rules (`firestore.test.js`) | 15 | 15 | 0 | Local Firestore Emulator (`127.0.0.1:8085`) |
| Cloud Functions Security & Rate-Limit (`functions/functions.test.js`) | 5 | 5 | 0 | Node.js 20 test runner |
| Static Secret / Policy / Search-URL Scan | 7 patterns | 7 clean | 0 violations | `app/src/main/`, `functions/`, `firestore.rules` |
| Live Firestore Rules Deploy (`deploy_firebase`) | 1 deploy | Success | 0 | Live project database |
