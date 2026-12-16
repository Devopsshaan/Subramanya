# Murugan Bhakti 3.0 — System Architecture

## 1. Architectural Overview
Murugan Bhakti 3.0 follows a modular **Clean MVVM + Unidirectional Data Flow (UDF)** architecture built on Kotlin, Jetpack Compose (Material 3), Kotlin Coroutines/Flow, Firebase AI Logic, and Cloud Firestore.

```
┌──────────────────────────────────────────────────────────────────────────┐
│                     Presentation Layer (Jetpack Compose)                 │
│  HomeScreen · VirtualTempleScreen · LiveDarshanScreen · ExploreScreen    │
│  BhaktiScreen (Academy, Sadhana, Audio, AI 3.0) · ProfileAndAdminScreen  │
│  Shared Motion & Visualizers: ui/components/SacredMotion.kt              │
└──────────────────────────────────┬───────────────────────────────────────┘
                                   │ StateFlow<UiState> / Events
┌──────────────────────────────────▼───────────────────────────────────────┐
│                         ViewModel & Domain Layer                         │
│  MuruganViewModel (Sadhana, Commerce Requests, Billing, Admin, Streams)  │
│  HinduAiAssistantViewModel (RAG Engine, 5 Study Modes, Voice, Failover)  │
│  AdminAiStudioHelper (AI Content Drafting with Mandatory Human Review)   │
└──────────────┬───────────────────────────────────────────┬───────────────┘
               │                                           │
┌──────────────▼───────────────────────┐   ┌───────────────▼───────────────┐
│       Data & Services Layer          │   │     Engines & Rendering       │
│  MuruganRepository (interface)       │   │  WebGL 1 PBR Temple Engine    │
│  MuruganFirestoreRepository (impl)   │   │   (assets/temple3d.html)      │
│  BillingGateway / SandboxBilling     │   │  SacredAudioEngine (PCM +     │
│  HinduKnowledgeCorpus (RAG Index)    │   │   Tanpura + Bell + TTS + STT) │
│  MuruganCatalog (Verified Content)   │   │  OkHttp Stream Verifier       │
└──────────────┬───────────────────────┘   └───────────────────────────────┘
               │
┌──────────────▼───────────────────────────────────────────────────────────┐
│               Cloud Backend (Firebase Named Firestore + AI Logic)        │
│  Firebase Auth (Google Credential Manager) · App Check (Play Integrity)  │
│  Firestore Named DB: users/{uid}, journal, saved_answers,                │
│    booking_requests, published_content (approval gated), admin_audit_logs│
│  Gemini API via Firebase AI Logic (gemini-4-hydrogen / 3.5-flash-lite)   │
└──────────────────────────────────────────────────────────────────────────┘
```

## 2. 3D Engine Architectural Decision (Phase 2)
Evaluated options for Android:
- **Android Filament / glTF:** Excellent native PBR quality, but bundling high-poly `.glb` temple meshes + KTX2 textures adds 40–80 MB to APK size and requires external licensed 3D models not present in this repository.
- **External CDN Three.js / React Three Fiber:** Unreliable offline and vulnerable to WebView CSP/network failures.
- **Selected Architecture — Self-Contained WebGL 1 PBR Procedural Engine (`temple3d.html`) + Native 2D Photorealistic Fallback:**
  - Zero external CDN dependencies; boots in <150ms offline and on budget/mid-range Android GPUs.
  - Strict GLSL ES 1.00 compliance with procedural granite normal perturbation, ambient occlusion shading, metallic antique gold specular highlights, sculpted octagonal pillars, 7-tier Rajagopuram, golden Vel & Shanmukha Prabhavali darshan modes, sculpted Peacock (`Mayil`), animated Theppakulam water ripples, drifting clouds, birds, swaying temple palms, oil-lamp flicker, incense smoke, and 3 adaptive quality tiers (`ECO`, `BALANCED`, `ULTRA`).
  - Clean `window.templeApi` bridge designed to swap in glTF/Filament scene loaders in future releases without modifying ViewModels or Compose controls.

## 3. Data & Privacy Architecture
- **Guest Mode (Zero Unauthenticated Cloud Calls):** Runs locally on-device with full feature access and zero Firestore calls; never uses `signInAnonymously()`.
- **Authenticated Mode (Google Credential Manager):** Syncs profile, Japa streaks, journal, saved AI answers, and draft seva requests to the provisioned named Firestore database with strict owner-only security rules.
- **User Controls:** `personalizationEnabled` toggle, `reducedMotionEnabled` toggle, and complete cloud account data deletion.
