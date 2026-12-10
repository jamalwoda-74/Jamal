const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_driver_01";
const BOB_UID = "bob_driver_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validSheetPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    bulan: "Desember 2026",
    bulanKey: "2026-12",
    lokasiKerja: "Jakarta Pusat",
    namaDriver: "Budi Santoso",
    defaultNoKendaraan: "B 1234 KML",
    dibuatOleh: "Budi Santoso",
    diperiksaOleh: "",
    disetujuiOleh: "",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validEntryPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    sheetId: "2026-12",
    rowOrder: 1796886000000,
    hariTanggal: "Kam, 10 Des 2026",
    noKendaraan: "B 1234 KML",
    jamBerangkat: "08:00",
    kmBerangkat: 45120,
    jamTiba: "09:15",
    kmTiba: 45148,
    destinasiDari: "Kantor Pusat",
    destinasiKe: "Cikarang",
    biayaTol: 27000,
    biayaParkir: 5000,
    namaUser: "Pak Hendra",
    createdAt: now,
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

test("Unauthenticated user cannot read or write carlogSheets or carlogEntries", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("carlogSheets").get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("carlogSheets")
      .doc("2026-12")
      .set(validSheetPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("carlogEntries").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("carlogEntries")
      .doc("entry_1")
      .set(validEntryPayload(ALICE_UID))
  );
});

test("Owner can create, partial-update, query, and delete carlogSheet", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const sheetRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("carlogSheets")
    .doc("2026-12");

  await assertSucceeds(sheetRef.set(validSheetPayload(ALICE_UID)));

  // Partial update mirroring Kotlin CarlogRepository.saveSheet()
  await assertSucceeds(
    sheetRef.update({
      lokasiKerja: "Bekasi Barat",
      diperiksaOleh: "Siti Admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Query list on user subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("carlogSheets").get()
  );

  // Reject immutable createdAt or bulanKey change
  await assertFails(
    sheetRef.update({
      bulanKey: "2027-01",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow/ghost field on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("carlogSheets")
      .doc("2026-11")
      .set(validSheetPayload(ALICE_UID, { id: "2026-11" }))
  );

  await assertSucceeds(sheetRef.delete());
});

test("Owner can create, partial-update, query by sheetId, and delete carlogEntry", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const entriesCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("carlogEntries");

  await assertSucceeds(entriesCol.doc("entry_1").set(validEntryPayload(ALICE_UID)));

  // Partial update mirroring CarlogRepository.updateEntry()
  await assertSucceeds(
    entriesCol.doc("entry_1").update({
      jamTiba: "09:40",
      kmTiba: 45155,
      biayaTol: 32000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered query matching CarlogRepository.observeEntries(userId, sheetId)
  await assertSucceeds(entriesCol.where("sheetId", "==", "2026-12").get());

  // Reject @DocumentId "id" key in payload
  await assertFails(
    entriesCol.doc("entry_2").set(validEntryPayload(ALICE_UID, { id: "entry_2" }))
  );

  // Reject negative biayaTol
  await assertFails(
    entriesCol.doc("entry_3").set(validEntryPayload(ALICE_UID, { biayaTol: -5000 }))
  );

  // Reject tampered future timestamp
  await assertFails(
    entriesCol
      .doc("entry_4")
      .set(validEntryPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  await assertSucceeds(entriesCol.doc("entry_1").delete());
});

test("Cross-user isolation blocks Bob from reading or modifying Alice data", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("carlogSheets")
      .doc("2026-12")
      .set(validSheetPayload(ALICE_UID));
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("carlogEntries")
      .doc("entry_1")
      .set(validEntryPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("carlogSheets")
      .doc("2026-12")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("carlogEntries")
      .where("sheetId", "==", "2026-12")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("carlogEntries")
      .doc("entry_1")
      .update({ namaUser: "Hijacked", updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("carlogEntries")
      .doc("entry_2")
      .set(validEntryPayload(BOB_UID))
  );
});
