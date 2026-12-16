const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_devotee_1";
const BOB_UID = "bob_devotee_2";
const ALLOWLIST_ADMIN_UID = "admin_allowlist_1";
const CLAIM_ADMIN_UID = "claim_admin_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    displayName: "Murugan Devotee",
    preferredLanguage: "ENGLISH",
    japaCountTotal: 108,
    japaTodayCount: 108,
    japaTarget: 108,
    readingStreakDays: 3,
    reminderEnabled: true,
    reminderTime: "06:00",
    subscriptionTier: "FREE",
    personalizationEnabled: true,
    reducedMotionEnabled: false,
    visitedTemples: ["palani"],
    favoriteStreamIds: ["stream_palani"],
    subscribedAlertTempleIds: ["palani_live"],
    bookmarkedVerseIds: ["ksk_1"],
    kavasamLastVerseIndex: 2,
    watchedVideoIds: ["vid_vel_birth"],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validBookingPayload(uid, status = "DRAFT_PENDING_PORTAL", ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    templeId: "palani",
    templeName: "Arulmigu Dhandayuthapani Swamy Temple, Palani",
    sevaName: "Panchamirtham Abhishekam",
    devoteeName: "Karthik Subramanian",
    gotra: "Bharadwaja",
    nakshatra: "Krittika",
    preferredDate: "2026-05-14",
    status,
    officialPortalUrl: "https://palanimurugan.hrce.tn.gov.in/",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validContentPayload(
  uid,
  {
    visibility = "PUBLIC",
    approvalStatus = "APPROVED",
    aiAssisted = false,
    contentType = "LIVE_STREAM",
    status = visibility === "PUBLIC" ? "PUBLISHED" : "DRAFT",
  } = {},
  ts = new Date(Date.now() - 2000)
) {
  return {
    contentType,
    title: "Palani Official Temple Channel",
    subtitle: "Dindigul, Tamil Nadu",
    description: "Official temple channel feed.",
    category: "Palani",
    language: "TAMIL",
    mediaUrl: "https://palanimurugan.hrce.tn.gov.in/",
    status,
    visibility,
    approvalStatus,
    aiAssisted,
    publishedBy: uid,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validAuditLogPayload(actorUid, ts = new Date(Date.now() - 2000)) {
  return {
    actorUid,
    action: "APPROVE_PUBLISH",
    targetType: "FESTIVAL",
    targetTitle: "Thaipusam Mahotsavam",
    createdAt: ts,
  };
}

function validKnowledgeSourcePayload(adminUid, ts = new Date(Date.now() - 2000)) {
  return {
    scripture: "Skanda Purana (Kashi Khanda)",
    tradition: "Kaumaram",
    topic: "Sacred Vel Worship",
    primarySummary: "Verified temple scholar summary of Vel worship across South Indian shrines.",
    traditionalCommentary: "Represents pure wisdom conquering illusion.",
    keywords: ["vel", "skanda", "wisdom"],
    verifiedBy: adminUid,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validSupportTicketPayload(uid, status = "OPEN", adminResponse = "", ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    userDisplayName: "Alice Devotee",
    category: "Temple Info",
    subject: "Palani Darshan Timings",
    message: "Please verify evening Deeparadhana schedule for Panguni Uthiram.",
    status,
    adminResponse,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validAnnouncementPayload(adminUid, ts = new Date(Date.now() - 2000)) {
  return {
    title: "Skanda Sashti Begins Tomorrow",
    message: "Join evening Kanda Sashti Kavasam chanting and Palani festival darshan schedule.",
    category: "Festival Alert",
    active: true,
    publishedBy: adminUid,
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("1. Unauthenticated users are denied reads and writes across all v4.0 collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("published_content").where("visibility", "==", "PUBLIC").where("approvalStatus", "==", "APPROVED").get());
  await assertFails(unauthDb.collection("ai_knowledge_sources").get());
  await assertFails(unauthDb.collection("admin_announcements").get());
  await assertFails(unauthDb.collection("support_tickets").get());
  await assertFails(unauthDb.collection("admin_audit_logs").get());
});

test("2. Owner profile CRUD validates v4.0 fields and blocks paid-tier forgery or ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created)));

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      japaCountTotal: 216,
      japaTodayCount: 216,
      preferredLanguage: "TAMIL",
      personalizationEnabled: false,
      reducedMotionEnabled: true,
      subscribedAlertTempleIds: ["palani_live", "tiruchendur_live"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Client CANNOT self-grant production paid tier on profile document
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      subscriptionTier: "ANNUAL",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow field injection fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      japaTodayCount: 300,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("3. Server-verified entitlements are strictly read-only for clients (anti-forgery)", async () => {
  const ts = new Date(Date.now() - 3000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("entitlements")
      .doc("play_sub_1")
      .set({
        planId: "ANNUAL",
        status: "ACTIVE",
        provider: "GOOGLE_PLAY",
        verifiedServerSide: true,
        updatedAt: ts,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(CLAIM_ADMIN_UID, { admin: true }).firestore();

  // Owner and admin can read verified entitlement
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("entitlements").doc("play_sub_1").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("entitlements").get());
  await assertSucceeds(adminDb.collection("users").doc(ALICE_UID).collection("entitlements").get());

  // Cross-user read denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("entitlements").get());

  // Client (and even admin client) CANNOT forge or tamper with entitlements
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("entitlements").doc("forged").set({
      planId: "FAMILY",
      status: "ACTIVE",
      provider: "CLIENT_FORGED",
      verifiedServerSide: true,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("entitlements").doc("play_sub_1").delete()
  );
});

test("4. Cross-user isolation protects profile, journal, saved answers, and booking drafts", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID, created));
    await db.collection("users").doc(BOB_UID).collection("journal").doc("j1").set({
      userId: BOB_UID,
      title: "Morning Puja",
      reflection: "Peaceful meditation on Lord Murugan.",
      mantraTag: "Om Saravana Bhava",
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(BOB_UID).collection("booking_requests").doc("b1").set(
      validBookingPayload(BOB_UID, "DRAFT_PENDING_PORTAL", created)
    );
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("journal").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("booking_requests").get());
});

test("5. Seva booking drafts enforce DRAFT_PENDING_PORTAL status and reject fake CONFIRMED bookings", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("booking_requests").doc("req_1")
      .set(validBookingPayload(ALICE_UID, "DRAFT_PENDING_PORTAL", ts))
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("booking_requests").doc("req_fake")
      .set(validBookingPayload(ALICE_UID, "CONFIRMED", ts))
  );
});

test("6. Pure server-controlled RBAC removes hardcoded email bypass and enforces AI approval gate", async () => {
  const ts = new Date(Date.now() - 4000);

  // Seed /admins/{ALLOWLIST_ADMIN_UID} via admin bypass
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admins").doc(ALLOWLIST_ADMIN_UID).set({ role: "ADMIN" });
  });

  // Previously hardcoded email WITHOUT custom claim or /admins/{uid} MUST FAIL
  const legacyEmailDb = testEnv
    .authenticatedContext("legacy_email_user", { email: "Moh.shanz@gmail.com", email_verified: true })
    .firestore();
  await assertFails(
    legacyEmailDb.collection("published_content").doc("legacy_fail").set(validContentPayload("legacy_email_user", {}, ts))
  );
  await assertFails(legacyEmailDb.collection("admin_audit_logs").get());

  // Custom claim admin: true succeeds
  const claimAdminDb = testEnv.authenticatedContext(CLAIM_ADMIN_UID, { admin: true }).firestore();
  await assertSucceeds(
    claimAdminDb.collection("published_content").doc("pub_1")
      .set(validContentPayload(CLAIM_ADMIN_UID, { visibility: "PUBLIC", approvalStatus: "APPROVED", aiAssisted: false }, ts))
  );

  // Allowlist /admins/{uid} admin succeeds
  const allowlistAdminDb = testEnv.authenticatedContext(ALLOWLIST_ADMIN_UID).firestore();
  await assertSucceeds(
    allowlistAdminDb.collection("published_content").doc("ai_draft_1")
      .set(validContentPayload(ALLOWLIST_ADMIN_UID, { visibility: "ADMIN_ONLY", approvalStatus: "PENDING_REVIEW", aiAssisted: true, status: "DRAFT" }, ts))
  );

  // AI-assisted draft cannot bypass human approval gate
  await assertFails(
    claimAdminDb.collection("published_content").doc("ai_bypass")
      .set(validContentPayload(CLAIM_ADMIN_UID, { visibility: "PUBLIC", approvalStatus: "APPROVED", aiAssisted: true }, ts))
  );

  // Human admin approves AI draft
  await assertSucceeds(
    allowlistAdminDb.collection("published_content").doc("ai_draft_1").update({
      status: "PUBLISHED",
      visibility: "PUBLIC",
      approvalStatus: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Regular devotee: filtered PUBLIC+APPROVED query succeeds; unfiltered query fails
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("published_content").where("visibility", "==", "PUBLIC").where("approvalStatus", "==", "APPROVED").get()
  );
  await assertFails(aliceDb.collection("published_content").get());
});

test("7. AI Knowledge Sources and Live Announcements are readable by devotees and writable only by admins", async () => {
  const ts = new Date(Date.now() - 3000);
  const adminDb = testEnv.authenticatedContext(CLAIM_ADMIN_UID, { admin: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    adminDb.collection("ai_knowledge_sources").doc("src_1").set(validKnowledgeSourcePayload(CLAIM_ADMIN_UID, ts))
  );
  await assertSucceeds(
    adminDb.collection("admin_announcements").doc("ann_1").set(validAnnouncementPayload(CLAIM_ADMIN_UID, ts))
  );

  // Devotees can read both
  await assertSucceeds(aliceDb.collection("ai_knowledge_sources").get());
  await assertSucceeds(aliceDb.collection("admin_announcements").get());

  // Devotees cannot write either
  await assertFails(
    aliceDb.collection("ai_knowledge_sources").doc("src_hack").set(validKnowledgeSourcePayload(ALICE_UID, ts))
  );
  await assertFails(
    aliceDb.collection("admin_announcements").doc("ann_hack").set(validAnnouncementPayload(ALICE_UID, ts))
  );
});

test("8. Support tickets enforce owner-scoped creation/reading and admin-only resolution", async () => {
  const ts = new Date(Date.now() - 3000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(CLAIM_ADMIN_UID, { admin: true }).firestore();

  // Owner submits OPEN ticket
  await assertSucceeds(
    aliceDb.collection("support_tickets").doc("t1").set(validSupportTicketPayload(ALICE_UID, "OPEN", "", ts))
  );

  // Owner cannot create a pre-resolved ticket
  await assertFails(
    aliceDb.collection("support_tickets").doc("t2").set(validSupportTicketPayload(ALICE_UID, "RESOLVED", "fake", ts))
  );

  // Owner can query own tickets; Bob cannot read Alice's ticket
  await assertSucceeds(aliceDb.collection("support_tickets").where("userId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("support_tickets").doc("t1").get());
  await assertFails(bobDb.collection("support_tickets").get());

  // Admin can list all tickets and resolve with adminResponse
  await assertSucceeds(adminDb.collection("support_tickets").get());
  await assertSucceeds(
    adminDb.collection("support_tickets").doc("t1").update({
      status: "RESOLVED",
      adminResponse: "Updated schedule verified with Palani temple calendar.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("9. Admin audit logs are admin-only and strictly immutable after creation", async () => {
  const ts = new Date(Date.now() - 3000);
  const adminDb = testEnv.authenticatedContext(CLAIM_ADMIN_UID, { admin: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    adminDb.collection("admin_audit_logs").doc("log_1").set(validAuditLogPayload(CLAIM_ADMIN_UID, ts))
  );
  await assertSucceeds(adminDb.collection("admin_audit_logs").get());

  // Immutable: no update or delete even by admin
  await assertFails(adminDb.collection("admin_audit_logs").doc("log_1").update({ action: "TAMPERED" }));
  await assertFails(adminDb.collection("admin_audit_logs").doc("log_1").delete());

  // Regular devotee denied
  await assertFails(aliceDb.collection("admin_audit_logs").get());
  await assertFails(aliceDb.collection("admin_audit_logs").doc("log_2").set(validAuditLogPayload(ALICE_UID, ts)));
});

test("10. Exhaustive element-by-element list validation rejects non-string, empty, or oversized items at ANY index", async () => {
  const ts = new Date(Date.now() - 4000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(CLAIM_ADMIN_UID, { admin: true }).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, ts)));

  // Valid multi-element list succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      visitedTemples: ["palani", "tiruchendur", "swamimalai", "thiruthani"],
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Smuggling a number at index 1 MUST FAIL (previously bypassed v4.0 [0]-only check!)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      visitedTemples: ["palani", 12345],
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Smuggling both "12345" (string) and 12345 (int) or boolean MUST ALSO FAIL
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      visitedTemples: ["12345", 12345],
      updatedAt: new Date(Date.now() - 1480),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      visitedTemples: ["palani", true],
      updatedAt: new Date(Date.now() - 1460),
    })
  );

  // Smuggling a map object at index 3 MUST FAIL
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      favoriteStreamIds: ["stream_palani", "stream_tiruchendur", "stream_swamimalai", { bad: true }],
      updatedAt: new Date(Date.now() - 1400),
    })
  );

  // Smuggling an empty string at index 2 MUST FAIL
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bookmarkedVerseIds: ["ksk_1", "ksk_2", ""],
      updatedAt: new Date(Date.now() - 1300),
    })
  );

  // Smuggling an oversized string (>64 chars) at index 14 (last allowed slot) MUST FAIL
  const fourteenValidPlusOneHuge = Array.from({ length: 14 }, (_, i) => `t_${i}`).concat(["x".repeat(65)]);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      visitedTemples: fourteenValidPlusOneHuge,
      updatedAt: new Date(Date.now() - 1200),
    })
  );

  // Exceeding 15 items in visitedTemples MUST FAIL
  const sixteenItems = Array.from({ length: 16 }, (_, i) => `t_${i}`);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      visitedTemples: sixteenItems,
      updatedAt: new Date(Date.now() - 1100),
    })
  );

  // AI Knowledge Source keywords must validate every element too
  const badRag = validKnowledgeSourcePayload(CLAIM_ADMIN_UID, ts);
  badRag.keywords = ["vel", "murugan", 999];
  await assertFails(adminDb.collection("ai_knowledge_sources").doc("rag_bad_kw").set(badRag));

  const hugeRagKw = validKnowledgeSourcePayload(CLAIM_ADMIN_UID, ts);
  hugeRagKw.keywords = ["vel", "a".repeat(49)];
  await assertFails(adminDb.collection("ai_knowledge_sources").doc("rag_huge_kw").set(hugeRagKw));
});

test("11. Per-user AI daily usage ledger enforces official model IDs, quota bounds, monotonicity, and cross-user isolation", async () => {
  const ts = new Date(Date.now() - 3000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(CLAIM_ADMIN_UID, { admin: true }).firestore();

  const validUsage = {
    userId: ALICE_UID,
    dayKey: "2026-12-16",
    requestCount: 1,
    estimatedTokens: 420,
    estimatedCostMicrosUsd: 168,
    lastModelId: "gemini-3.8-flash",
    updatedAt: ts,
  };

  // Owner create & monotonic increment succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_usage").doc("2026-12-16").set(validUsage)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_usage").doc("2026-12-16").set({
      ...validUsage,
      requestCount: 2,
      estimatedTokens: 910,
      estimatedCostMicrosUsd: 364,
      lastModelId: "gemini-4-hydrogen",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin can monitor usage; Bob CANNOT read or write Alice's usage
  await assertSucceeds(adminDb.collection("users").doc(ALICE_UID).collection("ai_usage").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("ai_usage").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("ai_usage").doc("2026-12-16").set({
      ...validUsage,
      userId: BOB_UID,
    })
  );

  // Unverified / deprecated model ID DENIED
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_usage").doc("2026-12-17").set({
      ...validUsage,
      dayKey: "2026-12-17",
      lastModelId: "gemini-2.5-flash",
    })
  );

  // Exceeding daily request quota (>100) DENIED
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_usage").doc("2026-12-17").set({
      ...validUsage,
      dayKey: "2026-12-17",
      requestCount: 101,
    })
  );

  // Decrementing requestCount DENIED
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_usage").doc("2026-12-16").set({
      ...validUsage,
      requestCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner can delete own AI usage during account deletion
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_usage").doc("2026-12-16").delete()
  );
});

test("12. Live Darshan channel statuses are readable by devotees and strictly admin-verified with videoId enforcement", async () => {
  const ts = new Date(Date.now() - 3000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const adminDb = testEnv.authenticatedContext(CLAIM_ADMIN_UID, { admin: true }).firestore();

  const validLive = {
    templeName: "Palani Dhandayuthapani Swamy Temple",
    youtubeChannelId: "UC1234567890abcdefghijkl",
    verifiedVideoId: "dQw4w9WgXcQ",
    status: "LIVE",
    scheduledStartNote: "Sayarakshai Deeparadhana Live",
    officialPortalUrl: "https://palanimurugan.hrce.tn.gov.in/",
    verifiedBy: CLAIM_ADMIN_UID,
    updatedAt: ts,
  };

  // Unauthenticated read denied
  await assertFails(unauthDb.collection("live_channel_status").get());

  // Non-admin write denied
  await assertFails(
    aliceDb.collection("live_channel_status").doc("stream_palani").set({
      ...validLive,
      verifiedBy: ALICE_UID,
    })
  );

  // Admin valid LIVE with 11-char verifiedVideoId succeeds
  await assertSucceeds(adminDb.collection("live_channel_status").doc("stream_palani").set(validLive));

  // Signed-in devotee can read live statuses
  await assertSucceeds(aliceDb.collection("live_channel_status").get());

  // Admin CANNOT mark status LIVE without a verified 11-char videoId
  await assertFails(
    adminDb.collection("live_channel_status").doc("stream_tiruchendur").set({
      ...validLive,
      templeName: "Tiruchendur Temple",
      verifiedVideoId: "",
      status: "LIVE",
    })
  );

  // Admin invalid YouTube channel ID (not UC + 22 chars) denied
  await assertFails(
    adminDb.collection("live_channel_status").doc("stream_bad_ch").set({
      ...validLive,
      youtubeChannelId: "INVALID_CHANNEL",
    })
  );

  // Admin honest OFFLINE or SOURCE_UNAVAILABLE with empty videoId succeeds
  await assertSucceeds(
    adminDb.collection("live_channel_status").doc("stream_tiruchendur").set({
      ...validLive,
      templeName: "Tiruchendur Temple",
      youtubeChannelId: "",
      verifiedVideoId: "",
      status: "SOURCE_UNAVAILABLE",
    })
  );
});

test("13. Full account deletion cleans all user-owned collections while blocking cross-user deletion", async () => {
  const ts = new Date(Date.now() - 4000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, ts)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("journal").doc("j1").set({
      userId: ALICE_UID,
      title: "Vel Worship",
      reflection: "Chanted Kanda Sashti Kavasam at sunrise.",
      mantraTag: "Om Saravana Bhava",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_answers").doc("a1").set({
      userId: ALICE_UID,
      question: "Who is Lord Murugan?",
      answer: "Lord Subramanya Swamy, son of Shiva and Parvati.",
      language: "ENGLISH",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("booking_requests").doc("b1").set(
      validBookingPayload(ALICE_UID, "DRAFT_PENDING_PORTAL", ts)
    )
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_usage").doc("2026-12-16").set({
      userId: ALICE_UID,
      dayKey: "2026-12-16",
      requestCount: 1,
      estimatedTokens: 300,
      estimatedCostMicrosUsd: 120,
      lastModelId: "gemini-3.5-flash-lite",
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("support_tickets").doc("t_alice").set(validSupportTicketPayload(ALICE_UID, "OPEN", "", ts))
  );

  // Cross-user deletion MUST fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("journal").doc("j1").delete());
  await assertFails(bobDb.collection("support_tickets").doc("t_alice").delete());

  // Owner deletes every piece of own data cleanly
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("journal").doc("j1").delete());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("saved_answers").doc("a1").delete());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("booking_requests").doc("b1").delete());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("ai_usage").doc("2026-12-16").delete());
  await assertSucceeds(aliceDb.collection("support_tickets").doc("t_alice").delete());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("14. Live Darshan status allows admin VERIFICATION_REQUIRED flag while blocking non-admin tampering", async () => {
  const ts = new Date(Date.now() - 3000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(CLAIM_ADMIN_UID, { admin: true }).firestore();

  const verificationRequiredDoc = {
    templeName: "Swamimalai Swaminatha Swamy Temple",
    youtubeChannelId: "",
    verifiedVideoId: "",
    status: "VERIFICATION_REQUIRED",
    scheduledStartNote: "Official YouTube channel ID pending HR&CE verification",
    officialPortalUrl: "https://swamimalaimurugan.hrce.tn.gov.in/",
    verifiedBy: CLAIM_ADMIN_UID,
    updatedAt: ts,
  };

  await assertSucceeds(
    adminDb.collection("live_channel_status").doc("stream_swamimalai").set(verificationRequiredDoc)
  );
  await assertSucceeds(
    aliceDb.collection("live_channel_status").doc("stream_swamimalai").get()
  );
  await assertFails(
    aliceDb.collection("live_channel_status").doc("stream_swamimalai").set({
      ...verificationRequiredDoc,
      verifiedBy: ALICE_UID,
    })
  );
});

test("15. Server-written subscription_history ledger is strictly read-only to owner and admins and isolated across users", async () => {
  const ts = new Date(Date.now() - 3000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("subscription_history")
      .doc("evt_play_1")
      .set({
        eventType: "PLAY_VERIFICATION_ACTIVE",
        planId: "ANNUAL",
        productId: "murugan_bhakti_premium_annual",
        status: "ACTIVE",
        provider: "GOOGLE_PLAY",
        expiresAtMillis: Date.now() + 86_400_000,
        createdAt: ts,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(CLAIM_ADMIN_UID, { admin: true }).firestore();

  // Owner and admin can read history
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("subscription_history").doc("evt_play_1").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("subscription_history").get());
  await assertSucceeds(adminDb.collection("users").doc(ALICE_UID).collection("subscription_history").get());

  // Cross-user read denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("subscription_history").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("subscription_history").doc("evt_play_1").get());

  // Strictly read-only: owner AND admin client writes/updates/deletes MUST FAIL
  const forgedEvent = {
    eventType: "PLAY_VERIFICATION_ACTIVE",
    planId: "FAMILY",
    productId: "murugan_bhakti_family_annual",
    status: "ACTIVE",
    provider: "CLIENT_FORGED",
    createdAt: ts,
  };
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("subscription_history").doc("forged").set(forgedEvent));
  await assertFails(adminDb.collection("users").doc(ALICE_UID).collection("subscription_history").doc("forged").set(forgedEvent));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("subscription_history").doc("evt_play_1").update({ status: "REFUNDED" }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("subscription_history").doc("evt_play_1").delete());
  await assertFails(adminDb.collection("users").doc(ALICE_UID).collection("subscription_history").doc("evt_play_1").delete());
});


