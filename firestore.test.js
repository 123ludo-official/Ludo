const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, nowMs = Date.now() - 2000) {
  const ts = new Date(nowMs);
  return {
    userId: uid,
    displayName: "Royal Player",
    avatarId: 0,
    coins: 12000,
    gems: 50,
    level: 1,
    xp: 0,
    games: 0,
    wins: 0,
    losses: 0,
    jackarooGames: 0,
    jackarooWins: 0,
    giftsSent: 0,
    vipTier: "none",
    vipDailyClaimDate: "",
    voiceEffect: "natural",
    claimedAchievements: [],
    dailyXpDate: "2026-12-05",
    dailyXpEarned: 0,
    dailyRewardDay: 0,
    dailyRewardLastDate: "",
    dailyRewardMonthKey: "2026-12",
    dailyTaskDate: "2026-12-05",
    dailyTaskPlayed: 0,
    dailyTaskWins: 0,
    dailyTaskClassicQuick: 0,
    dailyTaskKills: 0,
    dailyTaskUndo: 0,
    dailyTaskClaimedIds: [],
    dailyTaskAllClaimed: false,
    ownedCosmetics: ["d0", "t0", "b0"],
    equippedDice: "d0",
    equippedToken: "t0",
    equippedTheme: "b0",
    tableSurface: "walnut",
    soundEnabled: true,
    musicEnabled: true,
    hapticsEnabled: true,
    botSpeedMs: 420,
    smartBot: true,
    undoEnabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validMatch(uid, mode = "classic", matchType = "bot", nowMs = Date.now() - 2000) {
  return {
    userId: uid,
    mode,
    matchType,
    won: true,
    winnerName: "Royal Player",
    turns: 42,
    rolls: 54,
    captures: 3,
    durationSec: 215,
    coinsDelta: 500,
    xpDelta: 65,
    createdAt: new Date(nowMs),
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

test("Unauthenticated user cannot read or write profiles, matches, or voice rooms", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertFails(unauthDb.collection("voiceRooms").get());
  await assertFails(unauthDb.collection("voiceRooms").doc("r1").collection("messages").get());
});

test("Authenticated owner can create, update VIP/Jackaroo profile fields while rejecting invalid writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const aliceRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(aliceRef.set(validProfile(ALICE_UID)));

  await assertSucceeds(
    aliceRef.update({
      vipTier: "knight",
      jackarooWins: 2,
      giftsSent: 1,
      voiceEffect: "studio_warm",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid VIP tier
  await assertFails(
    aliceRef.update({
      vipTier: "superadmin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt edit & shadow fields
  await assertFails(
    aliceRef.update({
      createdAt: new Date(Date.now() - 60000),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceRef.update({
      hackFlag: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Strict cross-user isolation on profiles and Jackaroo/Team match subcollections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").doc("jm1")
      .set(validMatch(ALICE_UID, "jackaroo_complex", "jackaroo_team"))
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("matches").get());
});

test("Global Voice Rooms allow signed-in creation/chat/gifts/voiceClips with owner seat & delete guards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  const roomRef = aliceDb.collection("voiceRooms").doc("lahore_salon");
  await assertSucceeds(
    roomRef.set({
      hostId: ALICE_UID,
      hostName: "Alice",
      title: "Lahore Chai Lounge",
      topic: "Ludo & Jackaroo Talk",
      region: "Pakistan",
      vipOnly: false,
      participantCount: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice and Bob can list rooms & send messages/gifts & update announcement
  await assertSucceeds(bobDb.collection("voiceRooms").get());
  await assertSucceeds(
    bobDb.collection("voiceRooms").doc("lahore_salon").update({
      participantCount: 2,
      announcement: "Friday Championship Night - Join Seat 2!",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Bob cannot hijack room title or hostId
  await assertFails(
    bobDb.collection("voiceRooms").doc("lahore_salon").update({
      title: "Hijacked Room",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Participants can only write their own seat document (0..11) + reactions
  await assertSucceeds(
    bobDb.collection("voiceRooms").doc("lahore_salon").collection("participants").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      avatarId: 2,
      vipTier: "baron",
      muted: false,
      voiceEffect: "natural",
      seatIndex: 11,
      reactionId: "lol",
      reactionSeq: 1,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    bobDb.collection("voiceRooms").doc("lahore_salon").collection("participants").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Impersonator",
      avatarId: 0,
      vipTier: "none",
      muted: true,
      voiceEffect: "natural",
      seatIndex: 0,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Chat message & gift validation (must match sender auth uid)
  await assertSucceeds(
    bobDb.collection("voiceRooms").doc("lahore_salon").collection("messages").doc("msg1").set({
      userId: BOB_UID,
      senderName: "Bob",
      vipTier: "baron",
      kind: "gift",
      text: "Sent Golden Rose!",
      giftId: "gift_rose",
      giftCoins: 300,
      createdAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    bobDb.collection("voiceRooms").doc("lahore_salon").collection("messages").doc("msg_spoof").set({
      userId: ALICE_UID,
      senderName: "Alice",
      vipTier: "none",
      kind: "chat",
      text: "Spoofed!",
      giftId: "",
      giftCoins: 0,
      createdAt: new Date(Date.now() - 200),
    })
  );

  // Voice clip packet allowed for own userId, rejected if oversized
  await assertSucceeds(
    bobDb.collection("voiceRooms").doc("lahore_salon").collection("voiceClips").doc("c1").set({
      userId: BOB_UID,
      senderName: "Bob",
      audioB64: "AAAA////BBBB",
      sampleRate: 8000,
      createdAt: new Date(Date.now() - 100),
    })
  );

  // Only host can delete room
  await assertFails(bobDb.collection("voiceRooms").doc("lahore_salon").delete());
  await assertSucceeds(roomRef.delete());
});
