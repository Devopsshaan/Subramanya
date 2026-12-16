# Murugan Bhakti 3.0 — Deployment, Provisioning & External Credentials Guide

## 1. Provisioned & Active Today (Zero Manual Setup Required)
- **Firebase Authentication (Google Sign-In via Jetpack Credential Manager)** + full offline-capable **Guest Mode** (no `signInAnonymously()`).
- **Cloud Firestore** (provisioned named database `ai-studio-android-muruganb-703a9de2-9631-496f-8b98-bcb9011c776a` in project `gen-lang-client-0879258429`) with hardened zero-trust rules deployed via `firestore.rules`.
- **Firebase AI Logic (`Firebase.ai`) + App Check** powering **Hindu Knowledge AI 3.0** (RAG-grounded via `HinduKnowledgeCorpus`, 5 study modes, Pro/Flash model selection) and the **Admin AI Editorial Drafter** — no client-side `GEMINI_API_KEY` required.
- **On-Device Android Capabilities**: Runtime-gated `RECORD_AUDIO` voice input (`SpeechRecognizer`), multilingual `TextToSpeech`, synthesized PCM Tanpura drone & temple bell, and procedural WebGL 1 3D Virtual Temple.

## 2. External Credentials Required for Full Production Launch
These integrations are intentionally architected with clean boundaries (`RepositoryContracts.kt`, `BillingGateway`, `LiveDarshanChannel`, `SevaBookingRequest`) and never fabricate live data until real credentials are configured:

| Capability | Current 3.0 Status | Required Production Setup |
| :--- | :--- | :--- |
| **Live YouTube Stream Detection** | Verified official temple portals + Admin-curated live status + 5 honest availability states (`LIVE`, `UPCOMING`, `OFFLINE`, `RECORDED`, `SOURCE_UNAVAILABLE`). | Configure a server-side Cloud Function polling **YouTube Data API v3** (`YOUTUBE_API_KEY` stored in server secrets) to update `published_content` live states automatically. |
| **Google Play Billing & Subscriptions** | Clean `BillingGateway` interface backed by transparent `SandboxBillingGateway` (`isLiveBillingConfigured = false`, `serverReceiptVerified = false`). | Register subscription SKUs in **Google Play Console**, add Play Billing Library v7 implementation of `BillingGateway`, and verify purchase tokens on a backend using **Google Play Developer API**. |
| **Direct Authorized Temple Seva Checkout** | Structured Sankalpam draft composer (`DRAFT_PENDING_PORTAL` saved per user) with direct handoff to official HR&CE / temple booking portals. | Obtain written authorization and API credentials from respective temple trusts / Tamil Nadu HR&CE before enabling in-app checkout or payment collection. |
| **Custom-Claim Admin Role Provisioning** | `firestore.rules` already honors `request.auth.token.admin == true`, `/admins/{uid}`, and the verified owner email fallback; client Kotlin contains zero hardcoded admin emails. | Provision additional administrators via Firebase Admin SDK (`setCustomUserClaims(uid, { admin: true })`) or by creating `/admins/{uid}` documents via Admin SDK. |
| **Licensed 4K Cinema & Audio CDN** | 10 collections across 4 formats with interactive multilingual storyboards & official links. | Upload licensed HLS/DASH streams and studio audio recordings to a signed CDN and point `mediaUrl` entries via Admin Studio 3.0. |
