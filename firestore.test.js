const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_nepal_123";
const BOB_UID = "bob_pokhara_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

const past = () => new Date(Date.now() - 5000);
const recent = () => new Date(Date.now() - 1000);

test("Unauthenticated user cannot read or write any NepalKart collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).collection("cart").doc("prod_1").set({
      productId: "prod_1",
      title: "Sample Phone",
      brand: "Samsung",
      category: "mobiles",
      unitPriceNpr: 34999,
      mrpNpr: 39999,
      quantity: 1,
      createdAt: past(),
      updatedAt: past(),
    })
  );
});

test("User profile: owner create, partial update, reject ghost fields & cross-user", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = past();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Sita Sharma",
      email: "sita@example.com",
      selectedCity: "Kathmandu",
      plusCoins: 100,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed fields
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      selectedCity: "Pokhara",
      plusCoins: 150,
      updatedAt: recent(),
    })
  );

  // Reject ghost field / role escalation
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: recent(),
    })
  );

  // Reject immutable createdAt edit
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: recent(),
      updatedAt: recent(),
    })
  );

  // Reject future timestamp
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      selectedCity: "Lalitpur",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject cross-user read & write
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bob.collection("users").doc(ALICE_UID).update({
      selectedCity: "Hijacked",
      updatedAt: recent(),
    })
  );
});

test("Cart: Kotlin-aligned create, quantity update, list, delete & reject invalid payloads", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = past();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("cart").doc("mob_01").set({
      productId: "mob_01",
      title: "Everest X5 5G (8GB/256GB)",
      brand: "Everest",
      category: "mobiles",
      unitPriceNpr: 34999,
      mrpNpr: 42999,
      quantity: 1,
      selectedVariant: "Midnight Blue",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List works even on empty or non-empty subcollection
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("cart").get());

  // Partial quantity update
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("cart").doc("mob_01").update({
      quantity: 2,
      updatedAt: recent(),
    })
  );

  // Reject quantity > 20
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("cart").doc("mob_01").update({
      quantity: 25,
      updatedAt: recent(),
    })
  );

  // Reject redundant @DocumentId `id` field
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("cart").doc("mob_02").set({
      id: "mob_02",
      productId: "mob_02",
      title: "Extra ID",
      brand: "Test",
      category: "mobiles",
      unitPriceNpr: 1000,
      mrpNpr: 1200,
      quantity: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("cart").doc("mob_01").delete()
  );
});

test("Wishlist & Addresses: strict ownership, non-is-prefixed defaultAddress, and validation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = past();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("wishlist").doc("fas_01").set({
      productId: "fas_01",
      title: "Dhaka Heritage Jacket",
      brand: "HimaWear",
      category: "fashion",
      unitPriceNpr: 2899,
      mrpNpr: 4499,
      createdAt: created,
    })
  );

  // Wishlist update forbidden
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("wishlist").doc("fas_01").update({
      unitPriceNpr: 1,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_01").set({
      recipientName: "Sita Sharma",
      phone: "+977-9841234567",
      province: "Bagmati Province",
      city: "Kathmandu",
      area: "New Baneshwor, Ward 10",
      landmark: "Near Everest Bank",
      addressType: "HOME",
      defaultAddress: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_01").update({
      defaultAddress: false,
      updatedAt: recent(),
    })
  );
});

test("Orders: create as PLACED, cancel once allowed, terminal state locked & delete forbidden", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = past();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("orders").doc("ord_01").set({
      orderNumber: "NK-2026-1001",
      status: "PLACED",
      paymentMethod: "ESEWA",
      subtotalNpr: 34999,
      discountNpr: 8000,
      deliveryFeeNpr: 0,
      totalNpr: 26999,
      itemCount: 1,
      itemsSummary: "Everest X5 5G (1x)",
      addressSnapshot: "Sita Sharma, New Baneshwor, Kathmandu",
      firstProductId: "mob_01",
      firstProductTitle: "Everest X5 5G",
      firstProductCategory: "mobiles",
      estimatedDelivery: "2-3 Days (Kathmandu Valley)",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject creating order directly as DELIVERED
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("orders").doc("ord_02").set({
      orderNumber: "NK-2026-1002",
      status: "DELIVERED",
      paymentMethod: "COD",
      subtotalNpr: 1000,
      discountNpr: 0,
      deliveryFeeNpr: 100,
      totalNpr: 1100,
      itemCount: 1,
      itemsSummary: "Item",
      addressSnapshot: "Kathmandu, Bagmati",
      firstProductId: "mob_01",
      firstProductTitle: "Item",
      firstProductCategory: "mobiles",
      estimatedDelivery: "2-3 Days",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cancel while PLACED succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("orders").doc("ord_01").update({
      status: "CANCELLED",
      updatedAt: recent(),
    })
  );

  // Re-activating cancelled order fails (terminal state lock)
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("orders").doc("ord_01").update({
      status: "PLACED",
      updatedAt: recent(),
    })
  );

  // Reject price tampering
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("orders").doc("ord_01").update({
      totalNpr: 1,
      updatedAt: recent(),
    })
  );

  // Delete forbidden
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("orders").doc("ord_01").delete()
  );
});

test("Reviews: create, update rating, reject out-of-range rating", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = past();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("reviews").doc("rev_01").set({
      productId: "mob_01",
      rating: 5,
      title: "Super fast delivery",
      comment: "Reached Kathmandu next day, genuine sealed box!",
      authorName: "Sita Sharma",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("reviews").doc("rev_02").set({
      productId: "mob_01",
      rating: 6,
      title: "Invalid",
      comment: "Rating out of range",
      authorName: "Sita Sharma",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("reviews").doc("rev_01").update({
      rating: 4,
      title: "Great phone",
      comment: "Updated review after a week of usage.",
      updatedAt: recent(),
    })
  );
});
