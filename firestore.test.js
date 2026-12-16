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
    visitedTemples: ["palani"],
    favoriteStreamIds: ["stream_palani"],
    bookmarkedVerseIds: ["ksk_1"],
    kavasamLastVerseIndex: 2,
    watchedVideoIds: ["vid_vel_birth"],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validContentPayload(uid, visibility = "PUBLIC", ts = new Date(Date.now() - 2000)) {
  return {
    contentType: "LIVE_STREAM",
    title: "Palani Official Temple Channel",
    subtitle: "Dindigul, Tamil Nadu",
    description: "Official temple channel feed.",
    category: "Palani",
    language: "TAMIL",
    mediaUrl: "https://www.youtube.com/@PalaniMuruganTemple",
    status: visibility === "PUBLIC" ? "PUBLISHED" : "DRAFT",
    visibility,
    publishedBy: uid,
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

test("Unauthenticated users are denied reads and writes across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("published_content").where("visibility", "==", "PUBLIC").get()
  );
});

test("Authenticated owner can create and partially update devotional profile; shadow fields and immutable mutations fail", async () => {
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
});

test("Cross-user isolation blocks reading or modifying another devotee's profile, journal, and saved answers", async () => {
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
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("journal").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("saved_answers").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("journal").doc("j1").delete()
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
    aliceDb.collection("users").doc(ALICE_UID).collection("journal").get()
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

test("Admin published content enforces verified email RBAC and filtered public reads", async () => {
  const ts = new Date(Date.now() - 4000);

  // Verified admin can publish public and draft content
  const verifiedAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await assertSucceeds(
    verifiedAdminDb
      .collection("published_content")
      .doc("pub_1")
      .set(validContentPayload(ADMIN_UID, "PUBLIC", ts))
  );
  await assertSucceeds(
    verifiedAdminDb
      .collection("published_content")
      .doc("draft_1")
      .set(validContentPayload(ADMIN_UID, "ADMIN_ONLY", ts))
  );

  // Email spoofing test: unverified email matching admin fails
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  await assertFails(
    spoofedAdminDb
      .collection("published_content")
      .doc("spoof_1")
      .set(validContentPayload("spoof_uid", "PUBLIC", ts))
  );

  // Regular devotee: filtered PUBLIC query succeeds, unfiltered query fails, writes fail
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("published_content").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(aliceDb.collection("published_content").get());
  await assertFails(aliceDb.collection("published_content").doc("draft_1").get());
  await assertFails(
    aliceDb
      .collection("published_content")
      .doc("hack_1")
      .set(validContentPayload(ALICE_UID, "PUBLIC", ts))
  );
});
