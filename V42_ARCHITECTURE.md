# MURUGAN BHAKTI 4.2 — SYSTEM ARCHITECTURE

**Application ID:** `com.aistudio.muruganbhakti.vkmrqp`  
**Platform:** Android (Kotlin, Jetpack Compose, Material 3, Edge-to-Edge) + Firebase (Auth, Firestore, AI Logic, App Check, Cloud Functions v2)

---

## 1. 3D Rendering Engine Evaluation & Architectural Decision

| Engine Option | Strengths | Trade-offs for Existing Codebase | Verdict |
| :--- | :--- | :--- | :--- |
| **WebGL 2 / WebGL 1 Custom glTF 2.0 PBR Engine (`temple3d.html`)** | Already integrated with `VirtualTempleScreen.kt` via hardened virtual-origin `WebView`; zero native `.so` APK bloat (~18+ MB saved vs Filament); instant JS bridge for interactive rituals; full control over Cook-Torrance GGX PBR, glTF 2.0 binary `.glb` streaming, volumetric rays, clouds, water, particles, and 2D Compose fallback. | Runs inside Android System WebView GPU process; requires disciplined draw-call budgeting and GLSL ES 1.00 compatibility. | **SELECTED (Upgraded to WebGL 2 auto-detect + WebGL 1 fallback + 7 bundled `.glb` assets with 256×256 PBR maps)** |
| **Android Filament** | Native Vulkan/OpenGL ES PBR renderer. | Adds large native ABIs, requires rewriting the entire interactive bridge, camera, particle, sky, and water systems, and duplicates rendering stacks. | Deferred — avoid maintaining two separate 3D engines. |
| **Three.js Bundle** | Broad ecosystem. | Adds ~650 KB+ external JS dependency without adding capabilities missing from our bespoke glTF 2.0 Cook-Torrance engine. | Not required. |

---

## 2. Multi-Layer Application Architecture

```
┌──────────────────────────────────────────────────────────────────────┐
│                      Jetpack Compose UI Layer                        │
│  HomeScreen · VirtualTempleScreen · LiveDarshanScreen · BhaktiScreen │
│  ExploreScreen · ProfileAndAdminScreen · SacredMotion (ReducedMotion)│
└───────────────────────────────┬──────────────────────────────────────┘
                                │ StateFlow / Events
┌───────────────────────────────▼──────────────────────────────────────┐
│                         ViewModel Layer                              │
│  MuruganViewModel (Profile, Japa, Live, Admin, Seva, Entitlements)   │
│  HinduAiAssistantViewModel (Firebase AI Logic, RAG, Cache, Cost)     │
└──────┬────────────────────┬────────────────────┬─────────────────────┘
       │                    │                    │
┌──────▼──────────┐ ┌───────▼──────────┐ ┌───────▼─────────────────────┐
│ Sacred 3D & SFX │ │ Data & Discovery │ │ Cloud, AI & Commerce        │
│ • 7 GLB 2.0 PBR │ │ • MuruganCatalog │ │ • Firebase Auth + App Check │
│ • temple3d.html │ │ • HinduRAG (16+) │ │ • Cloud Firestore (Hardened)│
│ • Spatial Audio │ │ • YouTubeProxy   │ │ • Firebase AI Logic (Gemini)│
│ • TTS + STT     │ │ • oEmbed Verify  │ │ • Google Play Billing 7.1.1 │
└─────────────────┘ └──────────────────┘ └───────┬─────────────────────┘
                                                 │ HTTPS Bearer Auth
                                         ┌───────▼─────────────────────┐
                                         │ Firebase Cloud Functions v2 │
                                         │ • discoverLiveDarshan (v3)  │
                                         │ • verifyPlayPurchase (v3)   │
                                         │ • Server Cache & Rate Limit │
                                         └─────────────────────────────┘
```

---

## 3. Data & Security Boundaries

1. **Zero Client Secrets:** Neither `YOUTUBE_DATA_API_KEY`, `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON`, nor any Gemini API key ever ships in the Android APK. Gemini uses Firebase AI Logic + App Check; YouTube Data API v3 and Google Play Developer API execute strictly inside `/functions/index.js`.
2. **Zero-Trust Entitlements:** Paid subscription tiers are resolved exclusively by `EntitlementResolver` from server-written `/users/{uid}/entitlements/{productId}` (`verifiedServerSide == true`), with immutable audit history under `/users/{uid}/subscription_history/{eventId}`.
3. **Human-in-the-Loop Religious Governance:** Every AI-assisted studio draft is enforced by Firestore rules as `approvalStatus == 'PENDING_REVIEW'` and `visibility == 'ADMIN_ONLY'` until an authorized human administrator approves it.
4. **Future Deity & Temple Extensibility:** Environments (`MANDAPAM`, `PALANI`, `TIRUCHENDUR`, `THIRUPARANKUNDRAM`, `PAZHAMUDIRCHOLAI`), deity iconography nodes (`SHANMUKHA`, `VEL`, `MAYURA`), and Firestore-published content collections are data-driven so new deities and temples can be added without architectural rewrites.
