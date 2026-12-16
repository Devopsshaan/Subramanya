# MURUGAN BHAKTI 4.1 — VERIFICATION & TEST RESULTS

**Date:** 2026-12-16  
**Target Package:** `com.aistudio.muruganbhakti.vkmrqp`

---

## 1. Android Build & Debug APK Assembly

| Check | Command / Tool | Result | Artifact / Details |
| :--- | :--- | :--- | :--- |
| Applet Compile | `compile_applet` | **PASSED** | Zero Kotlin/Compose/Resource errors |
| Debug APK Assembly | `./gradlew :app:assembleDebug` | **PASSED** | `app/build/outputs/apk/debug/app-debug.apk` (**35 MB**) |
| Backups Preserved | `.v3_backup/`, `.v4_backup/` | **VERIFIED** | Both snapshots intact and excluded in `.gitignore` |

---

## 2. JVM Unit Test Suite (`MuruganBhaktiUnitTest`)

**Command:**
```bash
./gradlew :app:testDebugUnitTest --tests "com.example.MuruganBhaktiUnitTest" --console=plain
```

**Result:** **14 / 14 PASSED** (`0 failures`, `0 errors`, `0 skipped`, `0.542s`)

Verified test cases:
1. `all 5 bundled temple GLB binaries are spec-compliant glTF 2_0 assets with embedded PBR textures`
2. `temple3d html renderer parses binary GLB assets, streams by priority, enforces GPU tiers, and obeys strict GLSL ES 1_00`
3. `youtube live discovery service sanitizes IDs, validates channel IDs, enforces HTTPS, and parses secure backend JSON`
4. `live darshan catalog covers 12 Murugan temples with zero search-query URLs and zero fabricated LIVE streams`
5. `viewmodel mergedLiveChannels applies verified server statuses and converts valid admin YouTube IDs while blocking search URLs`
6. `ai model registry enforces official Firebase AI Logic models, ThinkingLevels, rate limits, and cost telemetry`
7. `hindu knowledge corpus v4 has 16 verified passages and merges admin-curated RAG sources`
8. `zero-trust entitlement resolver never trusts client profile for paid tiers and handles active, grace, cancelled, expired, and sandbox states`
9. `billing gateway exposes canonical Google Play product SKUs and safe sandbox recovery`
10. `devotional cinema catalog spans all 10 collections and all 4 formats without search-query URLs`
11. `scripture catalog includes all four classical works with translations across all 6 languages`
12. `arupadai veedu catalog contains all six sacred abodes in canonical order`
13. `guest mode viewmodel supports japa, temple alerts, support tickets, privacy toggles, seva drafts, and full reset`
14. `enum deserializers fall back safely on schema drift`

---

## 3. Firestore Security Rules Emulator Test Suite (`firestore.test.js`)

**Command:**
```bash
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

**Result:** **13 / 13 PASSED** (`0 failures`)

Verified security guarantees:
- Unauthenticated access denied on all user subcollections; public read-only enforced on approved `/content_items` and `/live_channel_status`.
- Cross-user read/write isolation enforced across `/users/{uid}` and all subcollections (`japa_sessions`, `seva_bookings`, `support_tickets`, `subscriptions`, `ai_usage`).
- Exhaustive element-by-element list validation rejects non-strings, maps, oversized strings, and duplicate string+number smuggling (`["12345", 12345]`) at any index (including index > 0).
- Client tampering of `membershipTier` or direct creation of `verifiedServerSide: true` subscriptions rejected.
- Admin-only writes enforced on `/live_channel_status/{channelId}` (with strict `UC...` 24-char channel ID and 11-char `videoId` validation) and `/admin_audit_logs`.
- Full owner account data deletion (including `/users/{uid}/ai_usage/{dayKey}`) succeeds.

**Live Rules Deployment:**
- Deployed `/firestore.rules` to Firebase database `ai-studio-android-muruganb-703a9de2-9631-496f-8b98-bcb9011c776a` via `fax.DeployRules`: **SUCCEEDED**.

---

## 4. Asset, Backend Syntax & Static Security Audits

| Audit | Command / Validator | Result |
| :--- | :--- | :--- |
| GLB 2.0 Structural + PBR Texture Audit | Node GLB binary parser across `app/src/main/assets/models/*.glb` | **PASSED** — `5 models, 1,465,888 bytes, 23,992 tris, 36 embedded PNG PBR textures` |
| Cloud Functions Syntax Check | `node --check functions/index.js` | **PASSED** (exit code 0) |
| Static Secret & Auth Regression Grep | Regex scan across `app/src/main/` for `signInAnonymously`, `signInWithEmailAndPassword`, `.apps.googleusercontent.com`, `youtubeDataApiKey`, `AIzaSy`, hardcoded admin emails | **SECURITY_GREP_CLEAN** (0 matches) |

---

## 5. Honest Disclosure of Environment Limitations

1. **No Live Android Emulator / ADB in Container**: This cloud build environment does not provide `adb` or an Android emulator device, so live device screenshots, on-device WebGL FPS profiling, interactive Google Play Billing sheet testing, and live YouTube playback inside the WebView could not be captured from within the container.
2. **Offline Robolectric SDK Download**: `ExampleRobolectricTest` requires Robolectric's `MavenArtifactFetcher` to download an Android SDK JAR from Maven Central over the public internet, which is blocked in this offline build sandbox. All business logic, security, billing, AI registry, GLB asset, and ViewModel tests are verified locally via `MuruganBhaktiUnitTest` (14/14 passing) and the local Firestore Emulator (13/13 passing).
3. **External Cloud & Play Console Provisioning**: `/functions/index.js` (`discoverLiveDarshan`, `verifyPlayPurchase`) is syntax-verified and ready, but deploying Cloud Functions, setting `YOUTUBE_DATA_API_KEY` / `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON` secrets, and creating the 4 Google Play Console SKUs require project owner credentials outside this container.
