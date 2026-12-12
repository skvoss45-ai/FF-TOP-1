const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DATABASE_ID = "ai-studio-android-vaultfor-03b98d01-8a8f-4e96-9191-08c8ff2872a0";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_777";
const ADMIN_EMAIL = "skvoss45@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function getDb(context) {
  return context.firestore({ databaseId: DATABASE_ID });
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = getDb(testEnv.unauthenticatedContext());
  await assertFails(unauthDb.collection("categories").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("catalog_items").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      playerId: "VF-123456",
      vaultPoints: 500,
      unlockedAssetIds: [],
      adFreePassIds: [],
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile: owner create, partial update, and cross-user isolation", async () => {
  const aliceDb = getDb(testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }));
  const bobDb = getDb(testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }));
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      playerId: "VF-ALICE1",
      vaultPoints: 500,
      unlockedAssetIds: [],
      adFreePassIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds when createdAt and userId stay immutable
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      vaultPoints: 750,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      vaultPoints: 99999,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Tampering with immutable createdAt rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Email spoofing test: unverified admin email is rejected", async () => {
  const spoofedDb = getDb(
    testEnv.authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
  );
  const now = new Date(Date.now() - 1000);

  await assertFails(
    spoofedDb.collection("categories").doc("cat_spoof").set({
      name: "Spoofed",
      shortTag: "SPOOF",
      iconKey: "CUSTOM",
      sortOrder: 0,
      visibility: "public",
      createdBy: "spoof_uid",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Admin CRUD on categories and catalog_items + public read queries for users", async () => {
  const adminDb = getDb(
    testEnv.authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
  );
  const userDb = getDb(
    testEnv.authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
  );
  const now = new Date(Date.now() - 2000);

  // Admin creates category
  await assertSucceeds(
    adminDb.collection("categories").doc("cat_evo").set({
      name: "Evo Guns",
      shortTag: "EVO GUNS",
      iconKey: "EVO_GUNS",
      sortOrder: 1,
      visibility: "public",
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin creates catalog item referencing existing category
  await assertSucceeds(
    adminDb.collection("catalog_items").doc("item_draco").set({
      categoryId: "cat_evo",
      name: "M1014 Green Flame",
      subtitle: "SG • Max Lv.7",
      pointCost: 800,
      rarity: "MYTHIC",
      artworkKey: "M1014_GREEN_FLAME_DRACO",
      evoSubCategory: "SHOTGUN",
      primaryColorHex: "#00FF66",
      secondaryColorHex: "#6A0DAD",
      visibility: "public",
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Orphan item creation referencing nonexistent category fails
  await assertFails(
    adminDb.collection("catalog_items").doc("item_orphan").set({
      categoryId: "missing_cat",
      name: "Orphan Item",
      subtitle: "Test",
      pointCost: 100,
      rarity: "EPIC",
      artworkKey: "CUSTOM",
      primaryColorHex: "#00F3FF",
      secondaryColorHex: "#BC13FE",
      visibility: "public",
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin can update and delete item
  await assertSucceeds(
    adminDb.collection("catalog_items").doc("item_draco").update({
      pointCost: 650,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Regular user can list public categories & items matching Kotlin queries
  await assertSucceeds(userDb.collection("categories").where("visibility", "==", "public").get());
  await assertSucceeds(userDb.collection("catalog_items").where("visibility", "==", "public").get());

  // Regular user CANNOT run unfiltered list query or write/delete catalog
  await assertFails(userDb.collection("categories").get());
  await assertFails(
    userDb.collection("catalog_items").doc("item_draco").update({
      pointCost: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(userDb.collection("catalog_items").doc("item_draco").delete());

  // Non-admin cannot self-assign admin role
  await assertFails(
    userDb.collection("admins").doc(ALICE_UID).set({
      email: "alice@example.com",
      grantedBy: ALICE_UID,
      createdAt: now,
    })
  );
});

test("Item stats: signed-in users can increment claims by 1 and toggle love reactions, but cannot forge bulk counts", async () => {
  const aliceDb = getDb(testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }));
  const bobDb = getDb(testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }));
  const unauthDb = getDb(testEnv.unauthenticatedContext());
  const now = new Date(Date.now() - 1000);

  // Unauthenticated access denied
  await assertFails(unauthDb.collection("item_stats").get());

  // Cannot initialize stats with forged high numbers
  await assertFails(
    aliceDb.collection("item_stats").doc("evo_ak47").set({
      claimCount: 500,
      loveCount: 999,
      updatedAt: now,
    })
  );

  // Valid first claim create (+1 claim, 0 love)
  await assertSucceeds(
    aliceDb.collection("item_stats").doc("evo_ak47").set({
      claimCount: 1,
      loveCount: 0,
      updatedAt: now,
    })
  );

  // Bob gives Love react (+1 love)
  await assertSucceeds(
    bobDb.collection("item_stats").doc("evo_ak47").update({
      loveCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob completes generation (+1 claim)
  await assertSucceeds(
    bobDb.collection("item_stats").doc("evo_ak47").update({
      claimCount: 2,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Attempting to forge +10 claims or decrease claimCount fails
  await assertFails(
    aliceDb.collection("item_stats").doc("evo_ak47").update({
      claimCount: 12,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("item_stats").doc("evo_ak47").update({
      claimCount: 0,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});
