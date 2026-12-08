const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_tutor_1";
const BOB_UID = "bob_tutor_2";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write feePayments", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("feePayments").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("feePayments")
      .doc("pay_1")
      .set({
        userId: ALICE_UID,
        studentId: "stu_1",
        studentName: "রাফি",
        className: "৮ম শ্রেণি",
        monthKey: "2026-12",
        amountPaid: 1500,
        paymentDate: "2026-12-05",
        paymentMethod: "CASH",
        notes: "",
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Cross-user access to feePayments is denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const now = new Date(Date.now() - 5000);
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("feePayments")
      .doc("pay_bob")
      .set({
        userId: BOB_UID,
        studentId: "stu_b",
        studentName: "সাদিয়া",
        className: "৯ম শ্রেণি",
        monthKey: "2026-12",
        amountPaid: 1800,
        paymentDate: "2026-12-05",
        paymentMethod: "BKASH",
        notes: "",
        createdAt: now,
        updatedAt: now,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("feePayments").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("feePayments")
      .doc("pay_bob")
      .delete()
  );
});

test("Owner can create, list, update, and delete FeePayment with strict bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("feePayments")
      .doc("pay_1")
      .set({
        userId: ALICE_UID,
        studentId: "stu_1",
        studentName: "রাফি আহমেদ",
        className: "৮ম শ্রেণি",
        monthKey: "2026-12",
        amountPaid: 1000,
        paymentDate: "2026-12-05",
        paymentMethod: "BKASH",
        notes: "প্রথম কিস্তি",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Query aligned with Kotlin FeeRepository
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("feePayments")
      .where("monthKey", "==", "2026-12")
      .get()
  );

  // Reject 0 or negative amount
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("feePayments")
      .doc("pay_bad")
      .set({
        userId: ALICE_UID,
        studentId: "stu_1",
        studentName: "রাফি আহমেদ",
        className: "৮ম শ্রেণি",
        monthKey: "2026-12",
        amountPaid: 0,
        paymentDate: "2026-12-05",
        paymentMethod: "CASH",
        notes: "",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject invalid month format
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("feePayments")
      .doc("pay_bad_month")
      .set({
        userId: ALICE_UID,
        studentId: "stu_1",
        studentName: "রাফি আহমেদ",
        className: "৮ম শ্রেণি",
        monthKey: "December-2026",
        amountPaid: 1500,
        paymentDate: "2026-12-05",
        paymentMethod: "CASH",
        notes: "",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject ghost field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("feePayments")
      .doc("pay_1")
      .update({
        verified: true,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("feePayments")
      .doc("pay_1")
      .delete()
  );
});

test("Unauthenticated and cross-user access to attendance is denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("attendance").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attendance")
      .doc("2026-12-05_stu_1")
      .set({
        userId: ALICE_UID,
        studentId: "stu_1",
        studentName: "রাফি",
        className: "৮ম শ্রেণি",
        dateKey: "2026-12-05",
        status: "PRESENT",
        notes: "",
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const now = new Date(Date.now() - 5000);
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("attendance")
      .doc("2026-12-05_stu_b")
      .set({
        userId: BOB_UID,
        studentId: "stu_b",
        studentName: "সাদিয়া",
        className: "৯ম শ্রেণি",
        dateKey: "2026-12-05",
        status: "ABSENT",
        notes: "",
        createdAt: now,
        updatedAt: now,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("attendance").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("attendance")
      .doc("2026-12-05_stu_b")
      .delete()
  );
});

test("Owner can create, query, update, and delete attendance with strict bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const docRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("attendance")
    .doc("2026-12-05_stu_1");

  await assertSucceeds(
    docRef.set({
      userId: ALICE_UID,
      studentId: "stu_1",
      studentName: "রাফি আহমেদ",
      className: "৮ম শ্রেণি",
      dateKey: "2026-12-05",
      status: "PRESENT",
      notes: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Query aligned with Kotlin AttendanceRepository
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attendance")
      .where("dateKey", "==", "2026-12-05")
      .get()
  );

  // Valid update
  await assertSucceeds(
    docRef.update({
      studentName: "রাফি আহমেদ",
      className: "৮ম শ্রেণি",
      status: "ABSENT",
      notes: "অসুস্থ",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid status
  await assertFails(
    docRef.update({
      status: "LATE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid dateKey format on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attendance")
      .doc("bad_stu_1")
      .set({
        userId: ALICE_UID,
        studentId: "stu_1",
        studentName: "রাফি আহমেদ",
        className: "৮ম শ্রেণি",
        dateKey: "05-12-2026",
        status: "PRESENT",
        notes: "",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Valid delete (clear attendance)
  await assertSucceeds(docRef.delete());
});

test("Owner can create and update student with gender, optional roll, fatherName, and motherName", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const stuRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("students")
    .doc("stu_new_1");

  await assertSucceeds(
    stuRef.set({
      userId: ALICE_UID,
      roll: "",
      classId: "cls_8",
      className: "৮ম শ্রেণি",
      name: "আরিফ হোসেন",
      gender: "MALE",
      subject: "গণিত, ইংরেজি",
      parentName: "মোঃ করিম",
      fatherName: "মোঃ করিম",
      motherName: "রহিমা বেগম",
      phone: "01712345678",
      monthlyFee: 1500,
      startDate: "2026-12-07",
      notes: "",
      photoBase64: "dGVzdF9pbWFnZQ==",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    stuRef.update({
      roll: "05",
      gender: "FEMALE",
      fatherName: "মোঃ করিম উদ্দিন",
      motherName: "রহিমা খাতুন",
      photoBase64: "",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject oversized photoBase64 (> 40000 chars)
  await assertFails(
    stuRef.update({
      photoBase64: "A".repeat(40001),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid gender value
  await assertFails(
    stuRef.update({
      gender: "OTHER",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read denied
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("students").get());
});

test("Owner can create and update TeacherProfile with qualification", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      teacherName: "Mohammad Al-Amin",
      qualification: "গণিত অনার্স",
      instituteName: "আল-আমিন কোচিং",
      phone: "01711223344",
      subjectSpecialty: "গণিত, বিজ্ঞান",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    profileRef.update({
      teacherName: "Mohammad Al-Amin",
      qualification: "এম.এসসি (গণিত)",
      instituteName: "আল-আমিন কোচিং",
      phone: "01711223344",
      subjectSpecialty: "গণিত, উচ্চতর গণিত",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject oversized qualification (> 100 chars)
  await assertFails(
    profileRef.update({
      qualification: "ক".repeat(101),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user write denied
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      qualification: "Hack",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});



