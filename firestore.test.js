const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const CUSTOMER_UID = "customer_123";
const OTHER_UID = "other_456";
const CAPTAIN_UID = "captain_789";
const PRODUCT_MGR_UID = "staff_prod_01";
const ADMIN_UID = "admin_001";
const ADMIN_EMAIL = "tdreams017@gmail.com";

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

function adminCtx() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function unverifiedAdminCtx() {
  return testEnv.authenticatedContext("spoof_001", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

function nowPast(ms = 2000) {
  return new Date(Date.now() - ms);
}

test("Unauthenticated users cannot read or write any RAFIF collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("products").get());
  await assertFails(unauth.collection("categories").get());
  await assertFails(unauth.collection("orders").get());
  await assertFails(unauth.collection("systemSettings").doc("platform").get());
  await assertFails(unauth.collection("users").doc(CUSTOMER_UID).get());
});

test("User profile PII isolation and self-privilege prevention", async () => {
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(
    custDb.collection("users").doc(CUSTOMER_UID).set({
      userId: CUSTOMER_UID,
      displayName: "Noor Al-Mansoor",
      email: "noor@example.com",
      loyaltyPoints: 0,
      preferredLang: "ar",
      accountStatus: "ACTIVE",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(
    otherDb.collection("users").doc(OTHER_UID).set({
      userId: OTHER_UID,
      displayName: "Spoofer",
      email: "spoof@example.com",
      loyaltyPoints: 5000,
      preferredLang: "ar",
      accountStatus: "ACTIVE",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(otherDb.collection("users").doc(CUSTOMER_UID).get());

  await assertFails(
    custDb.collection("users").doc(CUSTOMER_UID).update({
      loyaltyPoints: 9999,
      updatedAt: nowPast(500),
    })
  );

  await assertSucceeds(
    custDb.collection("users").doc(CUSTOMER_UID).update({
      displayName: "Noor M.",
      preferredLang: "en",
      updatedAt: nowPast(500),
    })
  );

  await assertSucceeds(
    adminCtx().firestore().collection("users").doc(CUSTOMER_UID).update({
      loyaltyPoints: 250,
      updatedAt: nowPast(200),
    })
  );

  await assertFails(
    unverifiedAdminCtx().firestore().collection("users").doc(CUSTOMER_UID).get()
  );
});

test("Catalog CRUD, customer stock decrement, and RBAC staff roles", async () => {
  const adminDb = adminCtx().firestore();
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const prodMgrDb = testEnv.authenticatedContext(PRODUCT_MGR_UID).firestore();
  const ts = nowPast();

  // Super Admin grants PRODUCT_MANAGER role
  await assertSucceeds(
    adminDb.collection("admins").doc(PRODUCT_MGR_UID).set({
      email: "catalog@rafif.app",
      name: "Zainab Catalog",
      role: "PRODUCT_MANAGER",
      active: true,
      createdAt: ts,
    })
  );

  // Customer cannot create category or product
  await assertFails(
    custDb.collection("categories").doc("cat_dresses").set({
      nameAr: "فساتين",
      nameEn: "Dresses",
      iconKey: "checkroom",
      imageKey: "fashion",
      sortOrder: 1,
      visible: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Product Manager creates category with parentId and product
  await assertSucceeds(
    prodMgrDb.collection("categories").doc("cat_dresses").set({
      nameAr: "فساتين",
      nameEn: "Dresses",
      parentId: "cat_women_clothing",
      iconKey: "checkroom",
      imageKey: "fashion",
      sortOrder: 1,
      visible: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    prodMgrDb.collection("products").doc("prod_1").set({
      nameAr: "فستان سهرة حريري",
      nameEn: "Silk Evening Dress",
      descriptionAr: "تصميم فاخر بلون رماني",
      descriptionEn: "Luxury raspberry silk gown",
      categoryId: "cat_dresses",
      priceIqd: 145000,
      originalPriceIqd: 185000,
      discountPercent: 22,
      stock: 12,
      rating: 4.9,
      reviewCount: 24,
      imageKey: "fashion",
      sizes: ["S", "M", "L"],
      colors: ["#A71950", "#FCE5ED"],
      tag: "BEST_SELLER",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Product Manager CANNOT add another admin (Super Admin only)
  await assertFails(
    prodMgrDb.collection("admins").doc(OTHER_UID).set({
      email: "other@rafif.app",
      name: "Other",
      role: "ADMIN",
      active: true,
      createdAt: ts,
    })
  );

  // Customer can atomically decrement stock on checkout, but CANNOT increase stock or edit price
  await assertSucceeds(
    custDb.collection("products").doc("prod_1").update({
      stock: 10,
      updatedAt: nowPast(400),
    })
  );
  await assertFails(
    custDb.collection("products").doc("prod_1").update({
      stock: 50,
      updatedAt: nowPast(300),
    })
  );
  await assertFails(
    custDb.collection("products").doc("prod_1").update({
      priceIqd: 1000,
      updatedAt: nowPast(300),
    })
  );

  // Inventory log recorded on order placement; immutable (no delete/update)
  await assertSucceeds(
    custDb.collection("inventoryLogs").doc("log_1").set({
      productId: "prod_1",
      productName: "Silk Evening Dress",
      change: -2,
      previousStock: 12,
      newStock: 10,
      reason: "ORDER_PLACED",
      actorId: CUSTOMER_UID,
      actorName: "Noor",
      createdAt: ts,
    })
  );
  await assertFails(adminDb.collection("inventoryLogs").doc("log_1").delete());
});

test("Cart, favorites, and addresses are strictly owner-scoped", async () => {
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(
    custDb.collection("users").doc(CUSTOMER_UID).collection("cart").doc("cart_1").set({
      productId: "prod_1",
      nameAr: "عطر روز رفيف",
      nameEn: "Rafif Rose Perfume",
      imageKey: "beauty",
      unitPriceIqd: 95000,
      quantity: 1,
      selectedSize: "100ml",
      selectedColor: "Rose",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(custDb.collection("users").doc(CUSTOMER_UID).collection("cart").get());
  await assertFails(otherDb.collection("users").doc(CUSTOMER_UID).collection("cart").get());

  // Extra @DocumentId 'id' rejected
  await assertFails(
    custDb.collection("users").doc(CUSTOMER_UID).collection("cart").doc("cart_2").set({
      id: "cart_2",
      productId: "prod_1",
      nameAr: "عطر روز",
      nameEn: "Rose",
      imageKey: "beauty",
      unitPriceIqd: 95000,
      quantity: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Orders, Captain claim/reject/delivery/failure, and SystemSettings", async () => {
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const capDb = testEnv.authenticatedContext(CAPTAIN_UID).firestore();
  const adminDb = adminCtx().firestore();
  const ts = nowPast();

  // Register active captain
  await assertSucceeds(
    adminDb.collection("captains").doc(CAPTAIN_UID).set({
      captainId: CAPTAIN_UID,
      name: "Ali Hassan",
      phone: "07701112223",
      vehicle: "Kia Optima",
      zone: "Mansour",
      online: true,
      active: true,
      completedDeliveries: 0,
      earningsIqd: 0,
      rating: 4.9,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Captain can toggle own online status, cannot inflate earnings
  await assertSucceeds(
    capDb.collection("captains").doc(CAPTAIN_UID).update({
      online: false,
      updatedAt: nowPast(500),
    })
  );
  await assertFails(
    capDb.collection("captains").doc(CAPTAIN_UID).update({
      earningsIqd: 9999999,
      updatedAt: nowPast(400),
    })
  );

  const orderPayload = {
    orderNumber: "RF-2026-1001",
    customerId: CUSTOMER_UID,
    customerName: "Noor",
    customerPhone: "07701234567",
    deliveryAddress: "Baghdad, Mansour, St 14",
    deliveryZone: "Mansour",
    status: "RECEIVED",
    paymentMethod: "COD",
    subtotalIqd: 145000,
    deliveryFeeIqd: 5000,
    discountIqd: 0,
    totalIqd: 150000,
    itemCount: 1,
    itemsSummary: ["Silk Evening Dress x1"],
    statusHistory: ["RECEIVED"],
    createdAt: ts,
    updatedAt: ts,
  };

  await assertSucceeds(custDb.collection("orders").doc("ord_1").set(orderPayload));
  await assertFails(custDb.collection("orders").get());
  await assertSucceeds(custDb.collection("orders").where("customerId", "==", CUSTOMER_UID).get());
  await assertFails(otherDb.collection("orders").doc("ord_1").get());

  // Customer cannot self-mark DELIVERED
  await assertFails(
    custDb.collection("orders").doc("ord_1").update({
      status: "DELIVERED",
      updatedAt: nowPast(500),
    })
  );

  // Admin assigns captain -> CAPTAIN_ASSIGNED
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_1").update({
      status: "CAPTAIN_ASSIGNED",
      captainId: CAPTAIN_UID,
      captainName: "Ali Hassan",
      statusHistory: ["RECEIVED", "CAPTAIN_ASSIGNED"],
      updatedAt: nowPast(400),
    })
  );

  // Captain rejects assignment back to READY_FOR_PICKUP, then re-claims it
  await assertSucceeds(
    capDb.collection("orders").doc("ord_1").update({
      status: "READY_FOR_PICKUP",
      captainId: "",
      captainName: "",
      statusHistory: ["RECEIVED", "CAPTAIN_ASSIGNED", "READY_FOR_PICKUP"],
      updatedAt: nowPast(350),
    })
  );
  await assertSucceeds(
    capDb.collection("orders").doc("ord_1").update({
      status: "CAPTAIN_ASSIGNED",
      captainId: CAPTAIN_UID,
      captainName: "Ali Hassan",
      statusHistory: ["RECEIVED", "CAPTAIN_ASSIGNED", "READY_FOR_PICKUP", "CAPTAIN_ASSIGNED"],
      updatedAt: nowPast(320),
    })
  );

  // Assigned captain advances to ON_WAY_TO_CUSTOMER and DELIVERED with proof note
  await assertSucceeds(
    capDb.collection("orders").doc("ord_1").update({
      status: "ON_WAY_TO_CUSTOMER",
      updatedAt: nowPast(300),
    })
  );
  await assertSucceeds(
    capDb.collection("orders").doc("ord_1").update({
      status: "DELIVERED",
      deliveryProofNote: "Cash collected 150,000 IQD",
      updatedAt: nowPast(200),
    })
  );

  // Once DELIVERED, captain cannot alter order anymore
  await assertFails(
    capDb.collection("orders").doc("ord_1").update({
      status: "CANCELLED",
      updatedAt: nowPast(100),
    })
  );

  // SystemSettings admin write / customer read-only
  const settingsPayload = {
    storeNameAr: "رَفِيف",
    storeNameEn: "RAFIF",
    supportPhone: "07701234567",
    minOrderIqd: 15000,
    defaultDeliveryFeeIqd: 5000,
    freeDeliveryThresholdIqd: 100000,
    expressFeeIqd: 8000,
    deliveryZones: ["بغداد - المنصور:5000", "بغداد - الكرادة:5000"],
    cancellationPolicyAr: "يمكن الإلغاء قبل خروج الطلب للتوصيل",
    cancellationPolicyEn: "Cancel freely before captain dispatch",
    privacyPolicyAr: "بياناتك محمية بالكامل",
    privacyPolicyEn: "Your data is strictly protected",
    termsAr: "شروط استخدام منصة رفيف",
    termsEn: "RAFIF Platform Terms of Use",
    updatedAt: nowPast(100),
  };
  await assertSucceeds(adminDb.collection("systemSettings").doc("platform").set(settingsPayload));
  await assertSucceeds(custDb.collection("systemSettings").doc("platform").get());
  await assertFails(custDb.collection("systemSettings").doc("platform").update({ minOrderIqd: 0, updatedAt: nowPast(50) }));
});

test("Uploaded Data URI photos (products, banners, categories, cart) and Captain notifications", async () => {
  const adminDb = adminCtx().firestore();
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const capDb = testEnv.authenticatedContext(CAPTAIN_UID).firestore();
  const ts = nowPast();
  const sampleDataUri = "data:image/jpeg;base64," + "A".repeat(4096);

  await assertSucceeds(
    adminDb.collection("captains").doc(CAPTAIN_UID).set({
      captainId: CAPTAIN_UID,
      name: "Zaid Captain",
      phone: "07701112223",
      vehicle: "Kia Optima",
      zone: "Baghdad",
      online: true,
      active: true,
      completedDeliveries: 0,
      earningsIqd: 0,
      rating: 5.0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("categories").doc("cat_photo").set({
      nameAr: "قسم بالصورة",
      nameEn: "Photo Category",
      iconKey: "local_mall",
      imageKey: sampleDataUri,
      sortOrder: 1,
      visible: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("banners").doc("ban_photo").set({
      titleAr: "بنر موسمي",
      titleEn: "Seasonal Banner",
      subtitleAr: "خصومات حصرية",
      subtitleEn: "Exclusive offers",
      imageKey: sampleDataUri,
      targetCategoryId: "cat_photo",
      sortOrder: 1,
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("products").doc("prod_photo").set({
      nameAr: "فستان مرفوع",
      nameEn: "Uploaded Dress",
      descriptionAr: "وصف",
      descriptionEn: "Desc",
      categoryId: "cat_photo",
      priceIqd: 85000,
      originalPriceIqd: 100000,
      discountPercent: 15,
      stock: 5,
      rating: 4.9,
      reviewCount: 1,
      imageKey: sampleDataUri,
      galleryKeys: [sampleDataUri],
      sizes: ["M"],
      colors: ["#A71950"],
      tag: "NEW_ARRIVAL",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    custDb.collection("users").doc(CUSTOMER_UID).collection("cart").doc("cart_photo").set({
      productId: "prod_photo",
      nameAr: "فستان مرفوع",
      nameEn: "Uploaded Dress",
      imageKey: sampleDataUri,
      unitPriceIqd: 85000,
      quantity: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    custDb.collection("users").doc(CUSTOMER_UID).collection("favorites").doc("prod_photo").set({
      productId: "prod_photo",
      nameAr: "فستان مرفوع",
      nameEn: "Uploaded Dress",
      priceIqd: 85000,
      imageKey: sampleDataUri,
      createdAt: ts,
    })
  );

  await assertSucceeds(
    capDb.collection("users").doc(CUSTOMER_UID).collection("notifications").doc("ntf_cap_1").set({
      titleAr: "طلبكِ في الطريق",
      titleEn: "Order On The Way",
      bodyAr: "الكابتن في طريقه إليكِ",
      bodyEn: "Captain is heading to you",
      read: false,
      createdAt: ts,
    })
  );

  await assertFails(
    otherDb.collection("users").doc(CUSTOMER_UID).collection("notifications").doc("ntf_spoof").set({
      titleAr: "سبام",
      titleEn: "Spam",
      bodyAr: "سبام",
      bodyEn: "Spam",
      read: false,
      createdAt: ts,
    })
  );
});

test("Granular hiring permissions, category delete/restore, lastEntryApp, and admin_notifications", async () => {
  const adminDb = adminCtx().firestore();
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const staffUid = "hired_staff_99";
  const staffDb = testEnv.authenticatedContext(staffUid).firestore();
  const ts = nowPast();

  // Candidate registers with lastEntryApp = 'ADMIN'
  await assertSucceeds(
    staffDb.collection("users").doc(staffUid).set({
      userId: staffUid,
      displayName: "Maryam Applicant",
      email: "maryam@rafif.app",
      loyaltyPoints: 0,
      preferredLang: "ar",
      accountStatus: "ACTIVE",
      lastEntryApp: "ADMIN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Super Admin hires candidate with CUSTOM role and specific granular permissions (Orders + Support only)
  await assertSucceeds(
    adminDb.collection("admins").doc(staffUid).set({
      email: "maryam@rafif.app",
      name: "Maryam Applicant",
      role: "CUSTOM",
      permissions: ["MANAGE_ORDERS", "MANAGE_SUPPORT"],
      jobTitle: "Evening Orders Lead",
      active: true,
      createdAt: ts,
    })
  );

  // Hired staff CAN read users directory & update a complaint, CANNOT create/delete categories or hire admins
  await assertSucceeds(staffDb.collection("users").get());
  await assertFails(
    staffDb.collection("categories").doc("cat_custom_test").set({
      nameAr: "تجربة",
      nameEn: "Test",
      iconKey: "local_mall",
      imageKey: "fashion",
      sortOrder: 99,
      visible: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    staffDb.collection("admins").doc(OTHER_UID).set({
      email: "other@rafif.app",
      name: "Other",
      role: "CUSTOM",
      permissions: ["MANAGE_ORDERS"],
      active: true,
      createdAt: ts,
    })
  );

  // Super Admin CAN create and delete categories (for restore flow)
  await assertSucceeds(
    adminDb.collection("categories").doc("cat_custom_test").set({
      nameAr: "قسم مخصص",
      nameEn: "Custom Dept",
      iconKey: "local_mall",
      imageKey: "fashion",
      sortOrder: 25,
      visible: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(adminDb.collection("categories").doc("cat_custom_test").delete());

  // Customer creates an admin notification when placing an order; customer cannot read it, admin/staff can read & mark read
  await assertSucceeds(
    custDb.collection("admin_notifications").doc("adm_ntf_1").set({
      type: "NEW_ORDER",
      titleAr: "طلب جديد RF-999111",
      titleEn: "New Order RF-999111",
      bodyAr: "طلب جديد من نور",
      bodyEn: "New order from Noor",
      actorId: CUSTOMER_UID,
      targetId: "RF-999111",
      read: false,
      createdAt: ts,
    })
  );
  await assertFails(custDb.collection("admin_notifications").get());
  await assertSucceeds(staffDb.collection("admin_notifications").get());
  await assertSucceeds(
    adminDb.collection("admin_notifications").doc("adm_ntf_1").delete()
  );

  // Admin creates a categorized user notification, and recipient can auto-delete it upon reading
  await assertSucceeds(
    adminDb.collection("users").doc(staffUid).collection("notifications").doc("ntf_hired").set({
      titleAr: "تم توظيفكِ في رَفِيف",
      titleEn: "Welcome to RAFIF Team",
      bodyAr: "تم منحكِ صلاحيات إدارة الطلبات والدعم",
      bodyEn: "You have been granted Order & Support access",
      category: "STAFF",
      read: false,
      createdAt: ts,
    })
  );
  await assertSucceeds(
    staffDb.collection("users").doc(staffUid).collection("notifications").doc("ntf_hired").delete()
  );
});

