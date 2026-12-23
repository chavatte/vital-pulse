const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_123";
const BOB_UID = "bob_user_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

function validThresholdsPayload(uid, timestamp = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    systolicHighLimit: 140,
    systolicLowLimit: 90,
    diastolicHighLimit: 90,
    diastolicLowLimit: 60,
    heartRateHighLimit: 100,
    heartRateLowLimit: 60,
    alertsEnabled: true,
    createdAt: timestamp,
    updatedAt: timestamp,
  };
}

function validMeasurementPayload(uid, timestamp = new Date(Date.now() - 5000), includeNotes = false) {
  const payload = {
    userId: uid,
    systolic: 122,
    diastolic: 78,
    heartRate: 72,
    arm: "LEFT",
    posture: "SITTING",
    symptoms: ["HEADACHE"],
    severity: "ELEVATED",
    hrStatus: "NORMAL",
    hasAlert: false,
    alertAcknowledged: false,
    createdAt: timestamp,
    updatedAt: timestamp,
  };
  if (includeNotes) {
    payload.notes = "Aferição em repouso após o café da manhã";
  }
  return payload;
}

test("Unauthenticated user cannot read or write thresholds or measurements", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validThresholdsPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("measurements").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("measurements")
      .doc("m_1")
      .set(validMeasurementPayload(ALICE_UID))
  );
});

test("Owner can create and partially update UserThresholds with valid bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(ref.set(validThresholdsPayload(ALICE_UID)));
  await assertSucceeds(ref.get());

  await assertSucceeds(
    ref.update({
      systolicHighLimit: 135,
      alertsEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    ref.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    ref.update({
      systolicLowLimit: 150,
      systolicHighLimit: 140,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Owner can create, list, acknowledge, edit, and delete measurements", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const colRef = aliceDb.collection("users").doc(ALICE_UID).collection("measurements");

  await assertSucceeds(colRef.doc("m_1").set(validMeasurementPayload(ALICE_UID, new Date(Date.now() - 10000), false)));

  await assertSucceeds(colRef.doc("m_2").set(validMeasurementPayload(ALICE_UID, new Date(Date.now() - 8000), true)));

  await assertSucceeds(colRef.orderBy("createdAt", "desc").get());

  await assertSucceeds(
    colRef.doc("m_1").update({
      alertAcknowledged: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    colRef.doc("m_1").update({
      systolic: 145,
      diastolic: 92,
      heartRate: 98,
      arm: "RIGHT",
      posture: "STANDING",
      notes: "Após caminhada",
      symptoms: ["DIZZINESS", "FATIGUE"],
      severity: "STAGE_2",
      hrStatus: "NORMAL",
      hasAlert: true,
      alertAcknowledged: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(colRef.doc("m_2").delete());
});

test("Invalid measurement payloads are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const colRef = aliceDb.collection("users").doc(ALICE_UID).collection("measurements");

  await assertFails(
    colRef.doc("m_bad_id").set({
      id: "m_bad_id",
      ...validMeasurementPayload(ALICE_UID),
    })
  );

  await assertFails(
    colRef.doc("m_bad_bp").set({
      ...validMeasurementPayload(ALICE_UID),
      systolic: 90,
      diastolic: 95,
    })
  );

  await assertFails(
    colRef.doc("m_future").set(
      validMeasurementPayload(ALICE_UID, new Date(Date.now() + 60000))
    )
  );

  await assertFails(
    colRef.doc("m_bad_enum").set({
      ...validMeasurementPayload(ALICE_UID),
      severity: "normal",
    })
  );

  await assertFails(
    colRef.doc("m_spoof").set(validMeasurementPayload(BOB_UID))
  );
});

test("Cross-user access to thresholds and measurements is denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(validThresholdsPayload(BOB_UID));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("measurements")
      .doc("bob_m1")
      .set(validMeasurementPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ systolicHighLimit: 120, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("measurements").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("measurements").doc("bob_m1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("measurements").doc("bob_m1").delete());
});
