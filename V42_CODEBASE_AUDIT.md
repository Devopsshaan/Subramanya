# MURUGAN BHAKTI 4.2 — COMPLETE CODEBASE AUDIT (BASELINE v4.1)

**Audit Date:** 2026-12-16  
**Baseline Preserved:** `.v4_1_backup/` (alongside `.v4_backup/` and `.v3_backup/`, all gitignored)  
**Application ID:** `com.aistudio.muruganbhakti.vkmrqp`

---

## 1. Repository Inventory Audited

| Layer | Files Audited | Current v4.1 State | Gaps Identified for v4.2 Upgrade |
| :--- | :--- | :--- | :--- |
| **3D Assets & Pipeline** | `tools/build_temple_glbs.py`, `app/src/main/assets/models/*.glb`, `manifest.json` | 5 procedural CAD GLB models (23,992 tris, 128×128 PNG textures, ~1.46 MB) | Needs 256×256 higher-detail PBR maps, additional temple flora/garland/arch GLB assets, dedicated 3rd deity iconography node (`MayuraVahanaAura`), and full asset origin/licence/bounding-box manifest. |
| **3D Renderer & Bridge** | `app/src/main/assets/temple3d.html`, `VirtualTempleScreen.kt` | WebGL 1 Cook-Torrance GGX PBR, 3 environments (`MANDAPAM`, `PALANI`, `TIRUCHENDUR`), 2 deity modes (`SHANMUKHA`, `VEL`) | Needs WebGL 2 auto-upgrade with WebGL 1 fallback, cinematic entrance dolly reveal, volumetric sun shafts, animated clouds & birds, wind-swaying garlands/grove, 5 sacred environments, 3 deity modes, and interactive architectural object inspection. |
| **App Animation System** | `SacredMotion.kt`, `HomeScreen.kt`, `BhaktiScreen.kt`, `ExploreScreen.kt` | Parallax crossfade, rising embers, audio visualizer, 108 Japa ring, tab fade | Needs reduced-motion-aware spring elevation cards, smoother Cinema fullscreen & subtitle controls, and updated v4.2 copy. |
| **Live Darshan & Cloud Functions** | `YouTubeLiveDiscoveryService.kt`, `LiveDarshanScreen.kt`, `functions/index.js` | Zero client keys, HTTPS proxy, oEmbed check, 5 statuses (`LIVE`, `UPCOMING`, `OFFLINE`, `RECORDED`, `SOURCE_UNAVAILABLE`) | Missing `VERIFICATION_REQUIRED` status, recorded-archive YouTube channel discovery fallback in `functions/index.js`, server-side response cache TTL & per-UID rate limiting, Recent Streams strip, and Cloud Functions automated unit tests. |
| **Gemini AI & Voice** | `HinduAiAssistantViewModel.kt`, `HinduKnowledgeCorpus.kt`, `BhaktiScreen.kt` | Official BoM 35.1.0+ models (`gemini-4-hydrogen`, `gemini-3.8-flash`, `gemini-3.5-flash-lite`), 16+ RAG passages, voice STT + TTS | Needs prompt-level response caching, automatic voice-reply interruption handling when speaking while listening, language selector in Admin AI Studio, and consent-aware study journey integration. |
| **Billing & Commerce** | `GooglePlayBillingManager.kt`, `functions/index.js`, `ProfileAndAdminScreen.kt` | `billing-ktx:7.1.1`, 4 Play SKUs, zero-trust `EntitlementResolver`, server `verifyPlayPurchase` | Needs `REFUNDED`/`PAUSED` state mapping and immutable server-written `/users/{uid}/subscription_history/{eventId}` ledger in backend & Firestore rules. |
| **Security & Firestore** | `firestore.rules`, `firebase-blueprint.json`, `firestore.test.js`, `MuruganFirestoreRepository.kt` | Exhaustive O(1)-expression element-wise list validation, zero hardcoded admin emails, 13/13 emulator tests passing | Needs `VERIFICATION_REQUIRED` added to `/live_channel_status` rule, read-only `/users/{uid}/subscription_history/{eventId}` rule, and expanded emulator tests covering all new rules. |
| **End-to-End QA** | `MuruganBhaktiUnitTest.kt`, `firestore.test.js` | 14 JVM unit tests + 13 Firestore emulator rules tests | Needs explicit coverage of all 12 User Journeys, local HTTP server tests for `YouTubeLiveDiscoveryService`, and Node unit tests for `/functions/index.js`. |

---

## 2. Preserved Working Functionality (No Regressions Permitted)

- Firebase Auth with Google Sign-In (`CredentialManager`) + Guest Mode with full Back/Cancel navigation.
- Firebase App Check (`AppCheckConfig.kt`) wired in `MainActivity.onCreate()` before Compose content.
- Pure server-controlled Admin RBAC (`/admins/{uid}` or custom claim `admin == true`; zero hardcoded emails).
- All 6 Arupadai Veedu abodes, 12 Live Darshan temples, 10 Devotional Cinema collections, 4 Classical Tamil/Sanskrit Scripture works across 6 languages, 108 Japa Mala, Family Journeys, and Seva Booking drafts.
- Real-time Firestore snapshot listeners with proper lifecycle cleanup and full account data deletion (`deleteAllUserData`).
