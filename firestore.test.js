const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid, ts) {
  return {
    userId: uid,
    displayName: "Aarav Defender",
    email: "aarav@example.com",
    learningLevel: "Beginner",
    themeMode: "DARK",
    tutorLanguageCode: "hi-en",
    tutorVoiceGender: "FEMALE",
    tutorVoiceStyle: "CLEAR_TEACHER",
    tutorSpeechRate: 1.0,
    totalXp: 150,
    updatedAtEpochMs: 1700000000000,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validProgressPayload(uid, itemKey, ts) {
  return {
    userId: uid,
    itemType: "LAB",
    itemKey,
    completed: true,
    score: 95,
    secondaryValue: 3,
    tertiaryValue: 3,
    title: "Linux Terminal Lab",
    subtitle: "Practical Lab",
    eventEpochMs: 1700000000000,
    updatedAtEpochMs: 1700000000000,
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

test("Unauthenticated users cannot read or write user docs or progress", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("progress").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("progress").doc("lab_lab_01")
      .set(validProgressPayload(ALICE_UID, "lab_01", ts))
  );
});

test("Authenticated owner can create, get, and partially update own UserAccount", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update allowed fields only
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Aarav Pro",
      totalXp: 300,
      updatedAtEpochMs: 1700000005000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field ("isAdmin")
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user list on /users
  await assertFails(aliceDb.collection("users").get());
});

test("Cross-user reads and writes on profile and progress are denied", async () => {
  const ts = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, ts));
    await db.collection("users").doc(BOB_UID).collection("progress").doc("lab_lab_01")
      .set(validProgressPayload(BOB_UID, "lab_01", ts));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ displayName: "Hijack", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("progress").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("progress").doc("lab_lab_01")
      .set(validProgressPayload(ALICE_UID, "lab_01", new Date(Date.now() - 1000)))
  );
});

test("Owner progress subcollection create, list (including empty), partial update, and delete succeed; invalid payloads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Listing empty subcollection succeeds without undefined property error
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").get()
  );

  const docRef = aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("lab_lab_01");
  await assertSucceeds(docRef.set(validProgressPayload(ALICE_UID, "lab_01", created)));

  await assertSucceeds(
    docRef.update({
      score: 100,
      updatedAtEpochMs: 1700000010000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Future timestamp tampered beyond request.time fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("lab_lab_02")
      .set(validProgressPayload(ALICE_UID, "lab_02", new Date(Date.now() + 60000)))
  );

  // @DocumentId `id` field must not be written into document body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("lab_lab_03")
      .set({ id: "lab_lab_03", ...validProgressPayload(ALICE_UID, "lab_03", created) })
  );

  // Invalid itemType fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("lab_lab_04")
      .set({ ...validProgressPayload(ALICE_UID, "lab_04", created), itemType: "UNKNOWN" })
  );

  await assertSucceeds(docRef.delete());
});
