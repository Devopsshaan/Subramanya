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
const ADMIN_UID = "admin_devotee_1";
const CLAIM_ADMIN_UID = "claim_admin_2";
const ADMIN_EMAIL = "Moh.shanz@gmail.com";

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

test("Unauthenticated users are denied reads and writes across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb
      .collection("published_content")
      .where("visibility", "==", "PUBLIC")
      .where("approvalStatus", "==", "APPROVED")
      .get()
  );
  await assertFails(unauthDb.collection("admin_audit_logs").get());
});

test("Authenticated owner can create and update devotional profile including privacy and reduced-motion fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  // Partial update mirroring Kotlin repository update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      japaCountTotal: 216,
      japaTodayCount: 216,
      preferredLanguage: "TAMIL",
      personalizationEnabled: false,
      reducedMotionEnabled: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow update test: injecting unexpected ghost field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt tamper fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp tamper fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      japaTodayCount: 300,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Self-service cloud data deletion succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("Cross-user isolation blocks reading or modifying another devotee's profile, journal, saved answers, and booking drafts", async () => {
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
    await db.collection("users").doc(BOB_UID).collection("saved_answers").doc("a1").set({
      userId: BOB_UID,
      question: "Who is Murugan?",
      answer: "Lord Subramanya Swamy is the deity of wisdom and courage.",
      language: "ENGLISH",
      createdAt: created,
      updatedAt: created,
    });
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("booking_requests")
      .doc("b1")
      .set(validBookingPayload(BOB_UID, "DRAFT_PENDING_PORTAL", created));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("journal").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("saved_answers").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("booking_requests").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("booking_requests").doc("b1").delete()
  );
});

test("Seva booking drafts enforce DRAFT_PENDING_PORTAL status and owner-only CRUD", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("booking_requests")
      .doc("req_1")
      .set(validBookingPayload(ALICE_UID, "DRAFT_PENDING_PORTAL", ts))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("booking_requests").get()
  );

  // Client cannot fabricate a CONFIRMED or PAID temple booking
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("booking_requests")
      .doc("req_fake")
      .set(validBookingPayload(ALICE_UID, "CONFIRMED", ts))
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("booking_requests")
      .doc("req_1")
      .delete()
  );
});

test("Journal and saved AI answers CRUD succeed for owner and reject @DocumentId id key", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("journal").doc("entry_1").set({
      userId: ALICE_UID,
      title: "Thaipusam Reflection",
      reflection: "Chanted Kanda Sashti Kavasam at dawn.",
      mantraTag: "Vel Vel Muruga",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_answers").doc("ans_1").set({
      userId: ALICE_UID,
      question: "Significance of Arupadai Veedu?",
      answer: "The six sacred abodes celebrated in Nakkeerar's Tirumurugatruppadai.",
      language: "ENGLISH",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Extra @DocumentId `id` field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("journal").doc("entry_2").set({
      id: "entry_2",
      userId: ALICE_UID,
      title: "Invalid",
      reflection: "Should fail because id field is present.",
      mantraTag: "Vel",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Admin published content enforces RBAC, human approval gate for AI drafts, and filtered public reads", async () => {
  const ts = new Date(Date.now() - 4000);

  // Verified admin (custom claim `admin: true`) can publish approved public content & AI drafts
  const claimAdminDb = testEnv
    .authenticatedContext(CLAIM_ADMIN_UID, { admin: true })
    .firestore();

  await assertSucceeds(
    claimAdminDb
      .collection("published_content")
      .doc("pub_1")
      .set(
        validContentPayload(
          CLAIM_ADMIN_UID,
          { visibility: "PUBLIC", approvalStatus: "APPROVED", aiAssisted: false, contentType: "SCRIPTURE" },
          ts
        )
      )
  );

  // AI-assisted draft MUST start as PENDING_REVIEW + ADMIN_ONLY
  await assertFails(
    claimAdminDb
      .collection("published_content")
      .doc("ai_bypass")
      .set(
        validContentPayload(
          CLAIM_ADMIN_UID,
          { visibility: "PUBLIC", approvalStatus: "APPROVED", aiAssisted: true },
          ts
        )
      )
  );

  await assertSucceeds(
    claimAdminDb
      .collection("published_content")
      .doc("ai_draft_1")
      .set(
        validContentPayload(
          CLAIM_ADMIN_UID,
          { visibility: "ADMIN_ONLY", approvalStatus: "PENDING_REVIEW", aiAssisted: true, status: "DRAFT" },
          ts
        )
      )
  );

  // Human admin can explicitly approve & publish the AI draft after review
  await assertSucceeds(
    claimAdminDb.collection("published_content").doc("ai_draft_1").update({
      status: "PUBLISHED",
      visibility: "PUBLIC",
      approvalStatus: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Email spoofing test: unverified email matching admin fails
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  await assertFails(
    spoofedAdminDb
      .collection("published_content")
      .doc("spoof_1")
      .set(validContentPayload("spoof_uid", {}, ts))
  );

  // Regular devotee: filtered PUBLIC+APPROVED query succeeds; unfiltered query fails; writes fail
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb
      .collection("published_content")
      .where("visibility", "==", "PUBLIC")
      .where("approvalStatus", "==", "APPROVED")
      .get()
  );
  await assertFails(
    aliceDb.collection("published_content").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(aliceDb.collection("published_content").get());
  await assertFails(
    aliceDb.collection("published_content").doc("hack_1").set(validContentPayload(ALICE_UID, {}, ts))
  );
});

test("Admin audit logs are admin-only and strictly immutable after creation", async () => {
  const ts = new Date(Date.now() - 3000);
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    adminDb
      .collection("admin_audit_logs")
      .doc("log_1")
      .set(validAuditLogPayload(ADMIN_UID, ts))
  );
  await assertSucceeds(adminDb.collection("admin_audit_logs").get());

  // Audit logs cannot be modified or deleted even by an admin
  await assertFails(
    adminDb.collection("admin_audit_logs").doc("log_1").update({ action: "TAMPERED" })
  );
  await assertFails(adminDb.collection("admin_audit_logs").doc("log_1").delete());

  // Regular devotee cannot read or write audit logs
  await assertFails(aliceDb.collection("admin_audit_logs").get());
  await assertFails(
    aliceDb
      .collection("admin_audit_logs")
      .doc("log_2")
      .set(validAuditLogPayload(ALICE_UID, ts))
  );
});
