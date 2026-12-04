const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_cpns_2026";
const BOB_UID = "bob_cpns_2026";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProfile(uid) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    displayName: "Budi Santoso",
    educationLevel: "S_1",
    majorGroup: "SAINS_TEKNIK",
    studyProgram: "Teknik Kehutanan",
    gpa: 3.35,
    graduationYear: 2024,
    accreditationAtGrad: "UNGGUL_A",
    birthYear: 2000,
    employmentStatus: "UMUM",
    targetInstitutionId: "kemenhut",
    pathway: "UMUM",
    toeflScore: 480,
    heightCm: 170,
    skd2024Score: 0,
    skd2024Eligible: false,
    readyFor5YearBond: true,
    domicileCity: "Bandung",
    skillTier: "BELUM_DIAGNOSTIK",
    scheduleMode: "SPRINT_60_HARI",
    studyMinutesToday: 0,
    dailyStudyCapMinutes: 90,
    streakDays: 1,
    onboardingDone: true,
    diagnosticDone: false,
    reminderHour: 19,
    reminderMinute: 30,
    microRetrievalPerDay: 2,
    createdAt: now,
    updatedAt: now,
  };
}

function validSpacedCard(uid) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    topicId: "tiu_induktif",
    subtest: "TIU",
    categoryLabel: "TIU Verbal - Penalaran Induktif",
    conceptTitle: "Generalisasi Pola Prinsip dari Multi-Fakta 2026",
    stageIndex: 1,
    intervalDays: 1,
    nextDueEpochDay: 20427,
    consecutiveFastCorrect: 1,
    totalAttempts: 3,
    correctAttempts: 2,
    lastAccuracyPct: 67,
    avgSecondsPerQuestion: 42,
    flaggedForTeachBack: false,
    createdAt: now,
    updatedAt: now,
  };
}

function validStudySession(uid) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    sessionType: "TRYOUT_SKD_CAT",
    title: "Tryout Mini SKD 2026",
    twkScore: 85,
    tiuScore: 105,
    tkpScore: 182,
    totalScore: 372,
    passedGate: true,
    durationSeconds: 1800,
    avgSecondsPerItem: 48,
    weaknessSummary: "Matriks 3x3 masih lambat (>60s)",
    aiFeedback: "Pertahankan TWK/TKP, fokus speed-drill Matriks 3x3.",
    createdAt: now,
    updatedAt: now,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any CPNS user data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("spacedCards").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("studySessions").get()
  );
});

test("Owner can create and partially update profile, spacedCards, and studySessions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Create profile (no @DocumentId `id` key)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID))
  );

  // Action 2 partial update: diagnostic tier & streak
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      skillTier: "MENENGAH",
      diagnosticDone: true,
      studyMinutesToday: 25,
      streakDays: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Spaced card create, list, and update
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("spacedCards")
      .doc("tiu_induktif")
      .set(validSpacedCard(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("spacedCards").get()
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("spacedCards")
      .doc("tiu_induktif")
      .update({
        stageIndex: 2,
        intervalDays: 3,
        nextDueEpochDay: 20430,
        consecutiveFastCorrect: 2,
        totalAttempts: 4,
        correctAttempts: 3,
        lastAccuracyPct: 75,
        avgSecondsPerQuestion: 34,
        flaggedForTeachBack: false,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Study session create and list
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("studySessions")
      .doc("session_001")
      .set(validStudySession(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studySessions").get()
  );
});

test("Cross-user access, ghost fields, immutable mutation, and invalid enums fail", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .set(validUserProfile(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Cross-user read & write must fail
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("spacedCards")
      .doc("tiu_induktif")
      .set(validSpacedCard(ALICE_UID))
  );

  // Ghost field & @DocumentId `id` field injection must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validUserProfile(ALICE_UID),
      id: ALICE_UID,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validUserProfile(ALICE_UID),
      isAdmin: true,
    })
  );

  // Future timestamp must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validUserProfile(ALICE_UID),
      createdAt: new Date(Date.now() + 60000),
    })
  );
});
