const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, now) {
  return {
    userId: uid,
    displayName: "Sara",
    puppyName: "Mochi",
    focusMinutes: 25,
    shortBreakMinutes: 5,
    longBreakMinutes: 15,
    sessionsUntilLongBreak: 4,
    dailyGoalMinutes: 100,
    soundEnabled: true,
    selectedSound: "CHIME",
    notificationsEnabled: true,
    themeMode: "LIGHT",
    backgroundTheme: "BLUSH",
    points: 0,
    totalFocusMinutes: 0,
    totalCompletedSessions: 0,
    currentStreakDays: 0,
    bestStreakDays: 0,
    lastFocusDate: "",
    equippedAccessory: "MINT_BOW",
    equippedOutfit: "NONE",
    equippedEnvironment: "MEADOW",
    unlockedAccessories: ["NONE", "MINT_BOW"],
    unlockedOutfits: ["NONE"],
    unlockedEnvironments: ["MEADOW"],
    unlockedAchievements: [],
    createdAt: now,
    updatedAt: now,
  };
}

function validTask(uid, now) {
  return {
    userId: uid,
    title: "Study Biology Chapter 4",
    notes: "Review diagrams and flashcards",
    priority: "HIGH",
    category: "STUDY",
    estimatedPomodoros: 3,
    completedPomodoros: 0,
    completed: false,
    createdAt: now,
    updatedAt: now,
  };
}

function validSession(uid, now) {
  return {
    userId: uid,
    sessionType: "FOCUS",
    durationMinutes: 25,
    pointsEarned: 25,
    taskId: "task_1",
    taskTitle: "Study Biology Chapter 4",
    dateKey: "2026-12-08",
    completedAt: now,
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

test("Unauthenticated user cannot read or write profiles, tasks, or sessions", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sessions").get());
});

test("User profile: valid create, settings update, and reward update succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );

  // Action: update settings
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      puppyName: "Biscuit",
      focusMinutes: 30,
      backgroundTheme: "LAVENDER",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action: update rewards & unlock item
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      points: 50,
      equippedAccessory: "ROSE_HEADPHONES",
      unlockedAccessories: ["NONE", "MINT_BOW", "ROSE_HEADPHONES"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation or ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      ghostField: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Cross-user isolation: Bob cannot read or modify Alice profile, tasks, or sessions", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created));
    await db.collection("users").doc(ALICE_UID).collection("tasks").doc("t1").set(validTask(ALICE_UID, created));
    await db.collection("users").doc(ALICE_UID).collection("sessions").doc("s1").set(validSession(ALICE_UID, created));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ puppyName: "Stolen", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tasks").doc("t1").delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sessions").get());
});

test("Tasks: valid create, partial update, list query, and @DocumentId / future timestamp rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").set(validTask(ALICE_UID, created))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      completed: true,
      completedPomodoros: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );

  // Reject extra @DocumentId 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_2").set({
      ...validTask(ALICE_UID, created),
      id: "task_2",
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_3").set({
      ...validTask(ALICE_UID, new Date(Date.now() + 60000)),
    })
  );
});

test("Focus sessions: valid create, list query, and invalid dateKey rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_1").set(validSession(ALICE_UID, now))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_bad").set({
      ...validSession(ALICE_UID, now),
      dateKey: "bad-date",
    })
  );
});
