# Murugan Bhakti 4.2 — Verification & QA Test Report

**Project:** Murugan Bhakti (`com.aistudio.muruganbhakti.vkmrqp`)  
**Release:** Version 4.2  
**Date:** 2026-12-16  
**Overall Automated Verification Status:** **ALL EXECUTABLE SUITES PASSED (38/38 automated tests + APK build + GLB binary verification + live Firestore rules deploy)**

---

## 1. Execution Summary

| Verification Gate | Command / Tool | Result | Details |
| :--- | :--- | :---: | :--- |
| **Android Compilation** | `compile_applet` | **PASS** | Clean Kotlin + Compose + KSP + Resources build |
| **Debug APK Assembly** | `./gradlew :app:assembleDebug` | **PASS** | `app/build/outputs/apk/debug/app-debug.apk` (**38 MB**) |
| **JVM 12-Journey Unit Tests** | `./gradlew :app:testDebugUnitTest --tests "com.example.MuruganBhaktiUnitTest"` | **18 / 18 PASS** | Covers J1–J12 including local HTTP `ServerSocket` Live Darshan test |
| **Firestore Security Rules** | `FIRESTORE_EMULATOR_HOST=127.0.0.1:8085 node --test firestore.test.js` | **15 / 15 PASS** | All collections, RBAC, O(1) list validation, `VERIFICATION_REQUIRED`, `subscription_history` |
| **Cloud Functions Unit Tests** | `node --check functions/index.js && node --test functions/functions.test.js` | **5 / 5 PASS** | Syntax check, ID validators, Play Billing `PAUSED`/`REFUNDED`, 60s TTL cache, 20 req/min rate limit |
| **3D GLB Binary Verification** | Node glTF 2.0 header/chunk/mesh/texture validator | **7 / 7 PASS** | `3,915,576` bytes (`3.73 MB`), `34,726` unique tris, `57` embedded 256×256 PNG PBR maps |
| **Static Security Grep** | `grep -rnIE` across `app/src/main/`, `functions/`, `firestore.rules` | **CLEAN** | Zero API keys, zero `results?search_query=` links, zero `signInAnonymously`, zero broad storage perms, zero hardcoded admin emails |
| **Live Firestore Rules Deploy** | `deploy_firebase` | **PASS** | `firestore.rules` deployed to live project database |

---

## 2. 12-User-Journey Coverage Matrix

| Journey | Scope | Automated Coverage | Result |
| :---: | :--- | :--- | :---: |
| **J1** | First-time Guest Mode onboarding & profile defaults | `MuruganBhaktiUnitTest` (guest mode ViewModel lifecycle, profile state, full reset) | **PASS** |
| **J2** | 6-Language switching & schema-drift enum safety | `MuruganBhaktiUnitTest` (`AppLanguage` across all 6 languages & fallback deserializer) | **PASS** |
| **J3** | Virtual 3D Temple v4.2 (7 GLBs, WebGL2/1, 5 environments, 3 deity modes, volumetric light, inspection) | `MuruganBhaktiUnitTest` (J3 GLB binary + `manifest.json` + `temple3d.html`) + Node GLB validator | **PASS** |
| **J4** | Live Darshan 4.2 discovery, Bearer auth, `LIVE`/`RECORDED`/`VERIFICATION_REQUIRED`/503 fallback | `MuruganBhaktiUnitTest` (J4 local `ServerSocket` HTTP test + `mergedLiveChannels`) + `functions.test.js` (Tests 1, 4, 5) | **PASS** |
| **J5** | Gemini AI 4.2 official models, RAG retrieval, LRU cache normalization, `cacheHits`, continuous voice toggle | `MuruganBhaktiUnitTest` (J5 AI registry, RAG, tracker, LRU cache key, `voiceAutoSpeak`) + `firestore.test.js` (Test 11) | **PASS** |
| **J6** | Scripture Academy (4 classical works × 6 languages) & 108 Japa Mala | `MuruganBhaktiUnitTest` (scripture translations & guest Japa progression) | **PASS** |
| **J7** | Devotional Cinema (10 collections, 4 formats, Continue Watching & 6-language subtitles) | `MuruganBhaktiUnitTest` (cinema catalog & format validation) + `compile_applet` (`ExploreScreen.kt`) | **PASS** |
| **J8** | Arupadai Veedu 6 shrines & transparent `DRAFT_PENDING_PORTAL` Seva sankalpam | `MuruganBhaktiUnitTest` (6 abodes + seva portal links) + `firestore.test.js` (Test 5) | **PASS** |
| **J9** | Family Devotional Routines & Festival Calendar | `MuruganBhaktiUnitTest` (J9 routines, seva options, festival calendar) | **PASS** |
| **J10** | Google Play Billing SKUs, zero-trust entitlements, `ACTIVE`/`GRACE`/`CANCELLED`/`PAUSED`/`REFUNDED` | `MuruganBhaktiUnitTest` (entitlement resolver, J10 PAUSED/REFUNDED, billing gateway) + `functions.test.js` (Tests 2, 3) + `firestore.test.js` (Tests 3, 15) | **PASS** |
| **J11** | Admin Studio 4.2 RBAC, AI human approval gate, RAG curation, live status, immutable audit log | `firestore.test.js` (Tests 6, 7, 8, 9, 12, 14) + `compile_applet` (`ProfileAndAdminScreen.kt`) | **PASS** |
| **J12** | Privacy (`personalizationEnabled`), Accessibility (`reducedMotionEnabled`), & full account erasure | `MuruganBhaktiUnitTest` (guest toggles + `deleteAllMyData`) + `firestore.test.js` (Tests 2, 10, 13) | **PASS** |

---

## 3. Verified 3D `.glb` Asset Inventory

| Asset File | Size (Bytes) | Unique Triangles | Embedded 256×256 PNG PBR Maps |
| :--- | ---: | ---: | ---: |
| `sanctum_vel_murti.glb` | 944,224 | 11,370 | 12 |
| `rajagopuram.glb` | 856,260 | 8,936 | 9 |
| `temple_doors_bell.glb` | 640,772 | 4,280 | 9 |
| `garland_mandapam_arch.glb` | 468,160 | 5,524 | 9 |
| `carved_pillar.glb` | 440,348 | 824 | 6 |
| `temple_banyan_lotus_pond.glb` | 317,316 | 1,880 | 9 |
| `brass_kuthuvilakku.glb` | 248,496 | 1,912 | 3 |
| **TOTAL (7 Models)** | **3,915,576** | **34,726** | **57** |

---

## 4. Honest Environment Limitations & Manual Post-Deployment Checks

To maintain complete engineering transparency, the following items cannot execute inside this offline cloud build container and should be verified on a physical Android device or the AI Studio Streaming Emulator:
1. **No Local ADB / Android Emulator in Container:** Interactive GPU frame-rate profiling of WebGL 2.0 vs. WebGL 1.0 rendering, touch orbiting, microphone `SpeechRecognizer` audio capture, and visual screenshots could not be captured inside the headless build container.
2. **Offline Robolectric Maven Cache Limit:** `ExampleRobolectricTest` requires downloading the Robolectric Android framework JAR from Maven Central, which is unavailable offline in this container; all pure JVM logic, asset, HTTP, and ViewModel journeys were verified via `MuruganBhaktiUnitTest` (18/18 PASS).
3. **External Live Cloud Services:** Live YouTube Data API v3 calls, live Google Play Billing sandbox purchases, and live Firebase AI Logic network round-trips require running on a network-connected Android device after deploying `functions/` to a Blaze-enabled Firebase project and configuring Play Console SKUs.
