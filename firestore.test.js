const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const CUSTOMER_UID = "customer_101";
const PRO_UID = "pro_202";
const OTHER_UID = "other_303";
const ADMIN_UID = "admin_999";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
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

test("Unauthenticated users are denied across all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    db.collection("professionals").where("state", "==", "Andhra Pradesh").get()
  );
  await assertFails(db.collection("users").doc(CUSTOMER_UID).get());
  await assertFails(
    db.collection("bookings").where("customerId", "==", CUSTOMER_UID).get()
  );
  await assertFails(db.collection("config").doc("platform").get());
});

test("User profile enforces PII isolation and blocks self-assigned ADMIN", async () => {
  const customerDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const now = pastTime();

  // Valid customer profile create (NO @DocumentId `id` field)
  await assertSucceeds(
    customerDb.collection("users").doc(CUSTOMER_UID).set({
      userId: CUSTOMER_UID,
      displayName: "Ravi Kumar",
      email: "ravi@example.com",
      role: "CUSTOMER",
      location: "Kadapa",
      state: "Andhra Pradesh",
      language: "en",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject self-assigned ADMIN role
  await assertFails(
    otherDb.collection("users").doc(OTHER_UID).set({
      userId: OTHER_UID,
      displayName: "Attacker",
      email: "evil@example.com",
      role: "ADMIN",
      location: "Kadapa",
      state: "Andhra Pradesh",
      language: "en",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject cross-user profile read (PII protection)
  await assertFails(otherDb.collection("users").doc(CUSTOMER_UID).get());

  // Owner partial update allowed
  await assertSucceeds(
    customerDb.collection("users").doc(CUSTOMER_UID).update({
      language: "ml",
      location: "Proddatur",
      updatedAt: pastTime(1000),
    })
  );

  // Owner cannot escalate to ADMIN via update
  await assertFails(
    customerDb.collection("users").doc(CUSTOMER_UID).update({
      role: "ADMIN",
      updatedAt: pastTime(500),
    })
  );

  // Reject future timestamp
  await assertFails(
    customerDb.collection("users").doc(CUSTOMER_UID).update({
      location: "Tirupati",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Professionals directory allows Andhra Pradesh query and blocks fake verified badge", async () => {
  const proDb = testEnv.authenticatedContext(PRO_UID).firestore();
  const customerDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const now = pastTime();

  // Pro cannot self-verify on create
  await assertFails(
    proDb.collection("professionals").doc(PRO_UID).set({
      ownerId: PRO_UID,
      businessName: "Sri Sai Electricals",
      category: "ELECTRICIAN",
      location: "Kadapa",
      district: "Kadapa",
      state: "Andhra Pradesh",
      hourlyRateInr: 450,
      experienceYears: 5,
      bio: "Home wiring and inverter repair.",
      skills: ["Wiring", "Inverter"],
      available: true,
      verified: true,
      ratingAvg: 0,
      reviewCount: 0,
      completedJobs: 0,
      serviceRadiusKm: 15,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid unverified listing creation
  await assertSucceeds(
    proDb.collection("professionals").doc(PRO_UID).set({
      ownerId: PRO_UID,
      businessName: "Sri Sai Electricals",
      category: "ELECTRICIAN",
      location: "Kadapa",
      district: "Kadapa",
      state: "Andhra Pradesh",
      hourlyRateInr: 450,
      experienceYears: 5,
      bio: "Home wiring and inverter repair.",
      skills: ["Wiring", "Inverter"],
      available: true,
      verified: false,
      ratingAvg: 0,
      reviewCount: 0,
      completedJobs: 0,
      serviceRadiusKm: 15,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Aligned client query succeeds; unfiltered query fails
  await assertSucceeds(
    customerDb
      .collection("professionals")
      .where("state", "==", "Andhra Pradesh")
      .get()
  );
  await assertFails(customerDb.collection("professionals").get());
});

test("Bookings enforce party isolation, workflow transitions, and review integrity", async () => {
  const proDb = testEnv.authenticatedContext(PRO_UID).firestore();
  const customerDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const now = pastTime();

  await proDb.collection("professionals").doc(PRO_UID).set({
    ownerId: PRO_UID,
    businessName: "Rayalaseema Plumbers",
    category: "PLUMBER",
    location: "Kadapa",
    district: "Kadapa",
    state: "Andhra Pradesh",
    hourlyRateInr: 400,
    experienceYears: 4,
    bio: "Leak fixes and pipe installations.",
    skills: ["Pipes", "Taps"],
    available: true,
    verified: false,
    ratingAvg: 0,
    reviewCount: 0,
    completedJobs: 0,
    serviceRadiusKm: 20,
    createdAt: now,
    updatedAt: now,
  });

  // Customer creates booking
  await assertSucceeds(
    customerDb.collection("bookings").doc("book_1").set({
      customerId: CUSTOMER_UID,
      customerName: "Ravi Kumar",
      proId: PRO_UID,
      proOwnerId: PRO_UID,
      proName: "Rayalaseema Plumbers",
      category: "PLUMBER",
      location: "Kadapa",
      addressNote: "Near RTC Bus Stand, Kadapa",
      serviceDate: "2026-12-25",
      timeSlot: "10:00 AM",
      hoursBooked: 2,
      baseAmountInr: 800,
      commissionPct: 10,
      commissionInr: 80,
      proPayoutInr: 720,
      status: "PENDING",
      reviewed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Outsider cannot read or list booking
  await assertFails(otherDb.collection("bookings").doc("book_1").get());
  await assertFails(customerDb.collection("bookings").get());

  // Aligned party queries succeed
  await assertSucceeds(
    customerDb.collection("bookings").where("customerId", "==", CUSTOMER_UID).get()
  );
  await assertSucceeds(
    proDb.collection("bookings").where("proOwnerId", "==", PRO_UID).get()
  );

  // Pro cannot skip PENDING -> COMPLETED directly
  await assertFails(
    proDb.collection("bookings").doc("book_1").update({
      status: "COMPLETED",
      updatedAt: pastTime(500),
    })
  );

  // Pro transitions PENDING -> CONFIRMED -> COMPLETED
  await assertSucceeds(
    proDb.collection("bookings").doc("book_1").update({
      status: "CONFIRMED",
      updatedAt: pastTime(400),
    })
  );
  await assertSucceeds(
    proDb.collection("bookings").doc("book_1").update({
      status: "COMPLETED",
      updatedAt: pastTime(300),
    })
  );

  // Terminal state locked: customer cannot cancel a COMPLETED booking
  await assertFails(
    customerDb.collection("bookings").doc("book_1").update({
      status: "CANCELLED",
      updatedAt: pastTime(200),
    })
  );

  // Customer submits verified review linked to completed booking
  await assertSucceeds(
    customerDb.collection("reviews").doc("rev_1").set({
      bookingId: "book_1",
      proId: PRO_UID,
      customerId: CUSTOMER_UID,
      customerName: "Ravi Kumar",
      rating: 5,
      comment: "Arrived on time and fixed the leak cleanly.",
      createdAt: pastTime(100),
      updatedAt: pastTime(100),
    })
  );
  await assertSucceeds(
    customerDb.collection("bookings").doc("book_1").update({
      reviewed: true,
      updatedAt: pastTime(100),
    })
  );
});

test("Admin email_verified check protects commission config and verification", async () => {
  const spoofedAdminDb = testEnv
    .authenticatedContext(OTHER_UID, {
      email: "uuiam76@gmail.com",
      email_verified: false,
    })
    .firestore();

  const realAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "uuiam76@gmail.com",
      email_verified: true,
    })
    .firestore();

  const customerDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const payload = {
    defaultCommissionPct: 12.5,
    minimumBookingInr: 299,
    platformFeeInr: 15,
    regionName: "Kadapa & Andhra Pradesh",
    currencyCode: "INR",
    supportEmail: "uuiam76@gmail.com",
    updatedBy: ADMIN_UID,
    updatedAt: pastTime(),
  };

  // Unverified spoofed admin denied
  await assertFails(
    spoofedAdminDb.collection("config").doc("platform").set({
      ...payload,
      updatedBy: OTHER_UID,
    })
  );

  // Customer denied write
  await assertFails(
    customerDb.collection("config").doc("platform").set({
      ...payload,
      updatedBy: CUSTOMER_UID,
    })
  );

  // Verified admin succeeds; signed-in customer can read
  await assertSucceeds(realAdminDb.collection("config").doc("platform").set(payload));
  await assertSucceeds(customerDb.collection("config").doc("platform").get());
});
