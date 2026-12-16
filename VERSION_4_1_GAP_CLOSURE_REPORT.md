# MURUGAN BHAKTI 4.1 — CRITICAL GAP CLOSURE REPORT

**Application ID:** `com.aistudio.muruganbhakti.vkmrqp`  
**Baseline Preserved:** `.v3_backup/` and `.v4_backup/` (both untouched and gitignored)  
**Date:** 2026-12-16

---

## Executive Summary

Version 4.1 closes the five critical engineering, security, and production-readiness gaps identified in the independent Version 4.0 audit while preserving all working functionality, Firebase integration, Kotlin/Compose architecture, content catalogues, and navigation.

---

## Priority 1 — Asset-Based 3D Architecture (GLB / glTF 2.0)

### What Was Built
- **Spec-Compliant Bundled Binary GLB 2.0 Assets (`/app/src/main/assets/models/`)**:
  Generated deterministically via `/tools/build_temple_glbs.py` and indexed by `manifest.json`:
  - `sanctum_vel_murti.glb` — 410,200 bytes · 8,040 triangles (garbhagriha sanctum arch, sculpted Vel, lotus peetham, ornamental prabhavali)
  - `rajagopuram.glb` — 482,152 bytes · 8,936 triangles (multi-tiered South Indian Dravidian gopuram with kalasams and sculpted niches)
  - `temple_doors_bell.glb` — 299,476 bytes · 4,280 triangles (carved teakwood doors with brass studs and suspended temple bell)
  - `brass_kuthuvilakku.glb` — 112,860 bytes · 1,912 triangles (traditional South Indian brass standing oil lamp)
  - `carved_pillar.glb` — 161,200 bytes · 824 triangles (granite mandapam pillar with plinth, carved shaft, and corbel capital)
  - **Totals:** 5 `.glb` binaries · **1,465,888 bytes (~1.4 MB)** · **23,992 unique triangles** · **36 embedded PNG PBR textures** (albedo, normal, metallic-roughness maps).
- **Binary GLB 2.0 WebGL Streaming Renderer (`/app/src/main/assets/temple3d.html`)**:
  - Parses binary `glTF 2.0` (`0x46546C67` magic, JSON + BIN chunks, accessor/bufferView decoding, embedded PNG image extraction) via `parseAndUploadGLB`.
  - Progressive priority streaming (`streamAssets`) loads the sanctum first, then architectural enclosures and decorative props, emitting progress callbacks over `AndroidTempleBridge`.
  - Cook-Torrance GGX PBR shader strictly compliant with GLSL ES 1.00 (no WebGL 2-only intrinsics).
  - Adaptive GPU quality tiers (`setQuality`: `LOW`, `MEDIUM`, `HIGH`) adjusting pixel ratio, shadow/lighting complexity, and particle counts, plus graceful automatic fallback to 2D Temple Mode on WebGL failure.
- **Hardened Android WebView Integration (`/app/src/main/java/com/example/ui/screens/VirtualTempleScreen.kt`)**:
  - Disabled `allowFileAccess` / `allowUniversalAccessFromFileURLs`.
  - Serves `temple3d.html` and `/assets/models/*.glb` exclusively through a path-traversal-guarded `shouldInterceptRequest` virtual origin (`https://appassets.muruganbhakti.local/assets/...`).

### Honest Scope Disclosure
- These 5 `.glb` models are **procedural-CAD glTF 2.0 binaries with generated PBR texture maps** created in-repo so the entire GLB streaming, PBR shading, and GPU tiering pipeline works reliably offline with zero licensing risk.
- They are **not** photogrammetry scans or sculptor-authored high-poly studio meshes of living temple murtis. Replacing any `.glb` in `/app/src/main/assets/models/` (or hosting remote CDN `.glb` URLs in `manifest.json`) requires zero shader or Kotlin code changes.

---

## Priority 2 — Live Darshan Production Readiness

### What Was Built
- **Zero Client-Side API Keys (`/app/src/main/java/com/example/data/YouTubeLiveDiscoveryService.kt`)**:
  - Removed all client-side YouTube Data API key usage.
  - Added strict validation (`isValidYouTubeChannelId`, `extractYouTubeVideoId`, `buildAuthorizedEmbedUrl`, `isSafeHttpsEndpoint`) blocking search-query redirects (`results?search_query=`), non-HTTPS URLs, and loopback/private IP SSRF targets.
  - Migrated `parseBackendDiscoveryJson` to a zero-dependency pure-Kotlin RFC-8259 parser so Android and JVM unit tests produce identical results.
  - Refuses to report `LIVE` without a validated 11-character YouTube video ID; preserves honest `OFFLINE`, `UPCOMING`, and `SOURCE_UNAVAILABLE` states and verifies direct embed availability via public YouTube oEmbed.
- **Secure Backend Discovery Function (`/functions/index.js`)**:
  - Added `discoverLiveDarshan` Cloud Function reading `YOUTUBE_DATA_API_KEY` exclusively from Firebase Functions secrets (`process.env.YOUTUBE_DATA_API_KEY`), querying YouTube Data API v3 for `eventType=live` and `eventType=upcoming`, and caching verified results to Firestore `/live_channel_status/{channelId}`.
- **UI Bug Fix & Admin Verification Workflow**:
  - Fixed the `"Arupadai Veedu"` filter chip bug in `/app/src/main/java/com/example/ui/screens/LiveDarshanScreen.kt`.
  - Added an **Admin Live Darshan Verification Workflow** in `AdminStudioScreen` (`Queue & Streams` tab in `ProfileAndAdminScreen.kt`) wired through `MainActivity.kt` -> `MuruganViewModel.verifyAndUpsertLiveStream(...)` -> `/live_channel_status/{channelId}` + immutable `/admin_audit_logs` entry.

### Deployment Prerequisite
- Deploy `/functions/index.js` to a Firebase Blaze project and configure the `YOUTUBE_DATA_API_KEY` server secret, then set the deployed HTTPS endpoint URL in `.env` / BuildConfig (`LIVE_DARSHAN_DISCOVERY_ENDPOINT`).

---

## Priority 3 — Valid Gemini AI Integration & Telemetry

### What Was Built
- **Officially Supported Firebase AI Logic Models (`/app/src/main/java/com/example/viewmodel/HinduAiAssistantViewModel.kt`)**:
  - Enforced `AiModelRegistry` strictly to officially supported Firebase AI Logic models for Firebase BoM 35.1.0+:
    - `gemini-4-hydrogen` (`ThinkingLevel.LOW`) — Scholarly Pro
    - `gemini-3.8-flash` (`ThinkingLevel.LOW`) — Balanced Flash
    - `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`) — Swift Lite / automatic failover
  - Removed deprecated/unverified Gemini 1.x/2.x identifiers (`AiModelRegistry.isOfficiallySupported` rejects them).
- **RAG Citations, Multilingual Support & Human Review**:
  - Preserved 16-passage curated Hindu scripture RAG corpus merged with approved admin sources and inline citations across 6 languages.
  - Retained the mandatory human-approval gate (`DRAFT` -> `APPROVED` / `REJECTED`) before AI-assisted studio content is published.
- **Usage & Cost Monitoring (`/users/{uid}/ai_usage/{dayKey}`)**:
  - Tracks per-minute & per-session rate limits, estimated tokens, and micro-USD cost (`estimatedCostDisplay`), persisting daily cloud telemetry via `setCloudUsageRecorder` to `/users/{uid}/ai_usage/{dayKey}`.
  - Surfaced active model ID & estimated cost in `BhaktiScreen.kt` and added an **AI Usage & Cost Telemetry** card to `ProfileScreen`.

---

## Priority 4 — Production Payments (Google Play Billing)

### What Was Built
- **Real Google Play Billing Library (`com.android.billingclient:billing-ktx:7.1.1`)**:
  - Added to `/gradle/libs.versions.toml` and `/app/build.gradle.kts`.
  - Implemented `/app/src/main/java/com/example/billing/GooglePlayBillingManager.kt` with canonical Play SKUs (`PlayBillingProductIds`), `BillingClient` connection/retry lifecycle, `launchBillingFlow`, `restorePurchases`, and Google Play subscription management deep links.
- **Server-Side Receipt Verification (`/functions/index.js`)**:
  - Added `verifyPlayPurchase` Cloud Function verifying Firebase ID tokens, validating Google Play purchase tokens via Google Play Developer API (`androidpublisher` v3) using server-side `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON`, and writing authoritative entitlements to `/users/{uid}/subscriptions/{entitlementId}` (handling `ACTIVE`, `GRACE_PERIOD`, `CANCELLED`, `EXPIRED`).
- **Zero-Trust Entitlement Resolution**:
  - `EntitlementResolver.resolve(...)` **never trusts client-side profile fields** for paid tiers (`MONTHLY`, `ANNUAL`, `FAMILY`, `LIFETIME`). Paid access requires `verifiedServerSide == true` and valid non-expired status/timestamp.
  - Clearly separates **Production Play Verified** status from **Sandbox Preview** in `ProfileAndAdminScreen.kt`.

### Deployment Prerequisite
- Create the 4 matching SKUs in Google Play Console, configure `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON` in Firebase Functions secrets, deploy `/functions/index.js`, and set `PLAY_BILLING_VERIFY_ENDPOINT`.

---

## Priority 5 — Security Hardening & Live Rules Deployment

### What Was Built & Deployed
- **Exhaustive Element-by-Element Firestore List Validation (`/firestore.rules`)**:
  - Replaced v4.0's `[0]`-only check with an O(1)-expression mathematical proof (`isValidStringList64`, `isValidStringList48`):
    - Checks size cap, `join(',').matches('^[^,]{1,N}(,[^,]{1,N})*$')`, `listVal.hasAll(listVal.join(',').split(','))`, and `listVal.toSet().size() == listVal.join(',').split(',').toSet().size()`.
    - Because $T \subseteq S \land |S| = |T| \implies S = T$ over finite sets, **every single element at every index** is proven to be a non-empty, length-bounded string (rejecting ints, booleans, maps, oversized strings, and duplicate string+int smuggling like `["12345", 12345]`) while staying comfortably below Firestore's 1,000-expression evaluation cap.
- **Zero Identity-Based Admin Fallbacks & Least Privilege**:
  - Confirmed zero hardcoded admin emails, zero `signInAnonymously`, zero client API keys across `app/src/main/`.
  - Added locked-down rules for `/users/{uid}/ai_usage/{dayKey}` (owner-only read/write, schema-checked) and `/live_channel_status/{channelId}` (public read, admin-only write with strict `UC[A-Za-z0-9_-]{22}` and 11-char `videoId` validation).
  - Updated `MuruganFirestoreRepository.deleteAllUserData` to purge `/users/{uid}/ai_usage` during account deletion.
  - Updated `/firebase-blueprint.json` and deployed `/firestore.rules` live to Firebase via `fax.DeployRules`.
