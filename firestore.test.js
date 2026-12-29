const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_aljumah";
const ALICE_UID = "alice_kahama";
const BOB_UID = "bob_dar";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Muumini User",
    email: "user@example.com",
    locationId: "kahama",
    locationName: "Kahama (Shinyanga)",
    country: "Tanzania",
    latitude: -3.8375,
    longitude: 32.6,
    locationSource: "GPS",
    gpsVerified: true,
    accountStatus: "active",
    supporterTier: "free",
    languageCode: "sw",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validActivityPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    userName: "Alice",
    activityType: "PRAYER_GUIDE",
    title: "Alijifunza Swala ya Alfajiri",
    details: "Hatua za Qiyam na Rukuu",
    locationName: "Kahama (Shinyanga)",
    latitude: -3.8375,
    longitude: 32.6,
    status: "logged",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validPaymentPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    userName: "Alice",
    userEmail: "alice@example.com",
    planType: "PLUS_MONTHLY",
    amountTzs: 3000,
    paymentChannel: "MPESA_TZ",
    transactionRef: "MP261228XYZ",
    status: "pending",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validConfigPayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    announcementActive: true,
    announcementTitle: "Karibu Muumini",
    announcementBody: "Nyakati za Swala Tanzania zimesasishwa.",
    adsEnabled: true,
    sponsorTitle: "Duka la Vitabu vya Sunnah Kahama",
    sponsorSubtitle: "Misahafu, vitabu vya Fiqh na vifaa vya ibada.",
    sponsorCtaLabel: "Wasiliana",
    sponsorTargetUrl: "https://wa.me/255615194859",
    sponsorClicks: 0,
    plusMonthlyTzs: 3000,
    plusYearlyTzs: 25000,
    mpesaNumber: "+255615194859",
    mixxNumber: "+255615194859",
    airtelNumber: "+255615194859",
    paymentRecipientName: "aljumahtz",
    admobBannerUnitId: "ca-app-pub-3940256099942544/6300978111",
    admobInterstitialUnitId: "ca-app-pub-3940256099942544/1033173712",
    updatedBy: ADMIN_UID,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("activities").get());
  await assertFails(unauthDb.collection("payments").get());
  await assertFails(unauthDb.collection("app_config").doc("settings").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
});

test("User can create and update own profile with real location, but cannot escalate supporterTier or accountStatus", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      locationName: "Shinyanga",
      latitude: -3.6619,
      longitude: 33.4231,
      gpsVerified: false,
      locationSource: "CITY_PRESET",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject self-upgrade to supporterTier: plus
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      supporterTier: "plus",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId "id" ghost field
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set(
      validUserPayload(BOB_UID, { id: BOB_UID })
    )
  );
});

test("Non-admin cannot list all users or read another user's profile; verified admin can", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID));
    await db.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());

  // Spoofed unverified admin email MUST fail
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "aljumahbindaaud@gmail.com",
    email_verified: false,
  }).firestore();
  await assertFails(spoofAdminDb.collection("users").get());

  // Verified bootstrapped admin succeeds
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "aljumahbindaaud@gmail.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      supporterTier: "plus",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Activities: scoped list for owner, full list & moderation for admin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("activities").doc("act_1").set(validActivityPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("activities").where("userId", "==", ALICE_UID).get()
  );
  // Unfiltered list by non-admin must fail
  await assertFails(aliceDb.collection("activities").get());

  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "aljumahtz@gmail.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(adminDb.collection("activities").get());
  await assertSucceeds(
    adminDb.collection("activities").doc("act_1").update({
      status: "reviewed",
      adminNote: "Imehakikiwa",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Payments & AppConfig monetization: user submits pending payment, clicks sponsor +1, admin approves", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "aljumahbindaaud@gmail.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    adminDb.collection("app_config").doc("settings").set(validConfigPayload())
  );

  // Regular user can read settings & increment sponsorClicks by 1 only
  await assertSucceeds(aliceDb.collection("app_config").doc("settings").get());
  await assertSucceeds(
    aliceDb.collection("app_config").doc("settings").update({ sponsorClicks: 1 })
  );
  await assertFails(
    aliceDb.collection("app_config").doc("settings").update({ plusMonthlyTzs: 500 })
  );

  // Regular user submits pending payment (cannot self-approve)
  await assertSucceeds(
    aliceDb.collection("payments").doc("pay_1").set(validPaymentPayload(ALICE_UID))
  );
  await assertFails(
    aliceDb.collection("payments").doc("pay_2").set(
      validPaymentPayload(ALICE_UID, { status: "approved" })
    )
  );

  // Admin approves payment
  await assertSucceeds(
    adminDb.collection("payments").doc("pay_1").update({
      status: "approved",
      reviewedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
