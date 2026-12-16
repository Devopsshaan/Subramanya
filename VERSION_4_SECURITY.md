# Murugan Bhakti 4.0 — Security & Compliance Audit

## 1. Hardened Security Changes Implemented in 4.0
1. **Eliminated All Hardcoded Admin Identity Fallbacks**:
   - Previously, `firestore.rules` allowed a hardcoded email string fallback in `isAdmin()`.
   - In Version 4.0, `isAdmin()` enforces **strictly server-controlled roles**:
     - Firebase Auth custom claim: `request.auth.token.admin == true`, OR
     - Admin SDK–provisioned allowlist document: `exists(/databases/$(database)/documents/admins/$(request.auth.uid))` (client writes to `/admins/{uid}` are permanently denied).
   - Zero admin emails exist anywhere in Kotlin source files or `firestore.rules`.
2. **Anti-Tamper Subscription Entitlements**:
   - Added `/users/{userId}/entitlements/{entitlementId}` with `allow get, list: if isOwner(userId) || isAdmin();` and `allow create, update, delete: if false;`.
   - Clients can **never** grant themselves `MONTHLY`, `ANNUAL`, `FAMILY`, or `LEARNING_PASS` entitlements in Firestore; only a verified backend server (validating Google Play Developer API purchase tokens) may write entitlements via Firebase Admin SDK.
   - Client profile `subscriptionTier` remains strictly restricted to `['FREE', 'SANDBOX_PREMIUM']` in `firestore.rules` so sandbox previews are explicitly separated from real paid entitlements.
3. **Human Approval Gate for AI-Generated Religious Content**:
   - Any `published_content` entry with `aiAssisted == true` is server-enforced to start as `approvalStatus == 'PENDING_REVIEW'` and `visibility == 'ADMIN_ONLY'`.
   - Public list/get queries strictly require `visibility == 'PUBLIC' && approvalStatus == 'APPROVED'`.
4. **Immutable Admin Audit Trail**:
   - `/admin_audit_logs/{logId}` is append-only (`allow update, delete: if false;`) and admin-only.
5. **Scoped User Support & AI Knowledge Governance**:
   - `/support_tickets/{ticketId}`: Owner can create (forced `status == 'OPEN'`) and read only their own tickets (`whereEqualTo("userId", uid)`); only verified Admins can list all tickets or update `status` / `adminResponse`.
   - `/ai_knowledge_sources/{sourceId}` and `/admin_announcements/{announcementId}`: Authenticated read-only; strictly Admin-only writes.
6. **Zero-Trust Auth & Account Deletion**:
   - Zero `signInAnonymously()` or `signInWithEmailAndPassword()` calls anywhere in `app/src/main/`.
   - Guest Mode never initializes or queries Firestore.
   - Self-service data deletion removes all Firestore user subcollections (`journal`, `saved_answers`, `booking_requests`), the user profile document, and attempts Firebase Auth `user.delete()` (guiding the user to re-authenticate if a fresh login token is required).
7. **API Credential Protection**:
   - Gemini AI runs through Firebase AI Logic (`Firebase.ai`) + App Check with zero client-side `GEMINI_API_KEY`.
   - Optional external provider keys (YouTube Data API v3, Play Billing receipt verifier backend URL) are injected via configuration/server boundaries and never hardcoded in source code.

## 2. Admin Role Provisioning Command (Production Operations)
To grant administrator privileges to a verified account via Firebase Admin SDK:
```js
// Option A: Custom Auth Claim (Recommended)
await admin.auth().setCustomUserClaims(targetUid, { admin: true });

// Option B: Trusted Firestore Allowlist Document (in named database)
await db.collection("admins").doc(targetUid).set({ role: "ADMIN" });
```
