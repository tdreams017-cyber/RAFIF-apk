package com.rafif.core.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rafif.core.R
import com.rafif.core.auth.attemptAutoSignIn
import com.rafif.core.auth.signOut
import com.rafif.core.data.AppRole
import com.rafif.core.data.OrderStatus
import com.rafif.core.data.Product
import com.rafif.core.data.RafifEntryMode
import com.rafif.core.data.RafifRepository
import com.rafif.core.data.UiState
import com.rafif.core.ui.components.ForegroundAlertBannerData
import com.rafif.core.ui.components.RafifForegroundAlertBanner
import com.rafif.core.ui.components.cancelAllRafifSystemNotifications
import com.rafif.core.ui.components.cancelRafifSystemNotification
import com.rafif.core.ui.components.ensureRafifNotificationChannel
import com.rafif.core.ui.components.hasNotificationPermission
import com.rafif.core.ui.components.rafifSystemNotificationIntId
import com.rafif.core.ui.components.showRafifSystemNotification
import kotlinx.coroutines.delay
import com.rafif.core.ui.screens.AddressBookScreen
import com.rafif.core.ui.screens.AdminAppScreen
import com.rafif.core.ui.screens.AllProductsSearchScreen
import com.rafif.core.ui.screens.BrandKitScreen
import com.rafif.core.ui.screens.CaptainAppScreen
import com.rafif.core.ui.screens.CartScreen
import com.rafif.core.ui.screens.CategoriesScreen
import com.rafif.core.ui.screens.CheckoutScreen
import com.rafif.core.ui.screens.CustomerCompareScreen
import com.rafif.core.ui.screens.CustomerHomeScreen
import com.rafif.core.ui.screens.CustomerProfileScreen
import com.rafif.core.ui.screens.FavoritesScreen
import com.rafif.core.ui.screens.NotificationsScreen
import com.rafif.core.ui.screens.OffersScreen
import com.rafif.core.ui.screens.OrdersTrackingScreen
import com.rafif.core.ui.screens.PrivacySettingsScreen
import com.rafif.core.ui.screens.ProductDetailScreen
import com.rafif.core.ui.screens.RafifAuthScreen
import com.rafif.core.ui.screens.RafifOnboardingScreen
import com.rafif.core.ui.screens.RafifSplashScreen
import com.rafif.core.ui.screens.SupportChatScreen
import com.rafif.core.ui.theme.DeepPlum
import com.rafif.core.ui.theme.DeepRaspberry
import com.rafif.core.ui.theme.HotPink
import com.rafif.core.ui.theme.IvoryPink
import com.rafif.core.ui.theme.MutedMauve
import com.rafif.core.ui.theme.PureWhite
import com.rafif.core.ui.theme.RafifTheme
import com.rafif.core.ui.theme.SoftBlush
import com.rafif.core.viewmodel.RafifViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class EntryStage { SPLASH, ONBOARDING, AUTH }
private enum class CustomerTab(val icon: ImageVector, val labelAr: String, val labelEn: String) {
    HOME(Icons.Rounded.Home, "الرئيسية", "Home"),
    CATEGORIES(Icons.Rounded.Category, "الأقسام", "Categories"),
    FAVORITES(Icons.Rounded.Favorite, "المفضلة", "Wishlist"),
    CART(Icons.Rounded.ShoppingBag, "السلة", "Bag"),
    PROFILE(Icons.Rounded.Person, "حسابي", "Account")
}

private sealed interface CustomerSubScreen {
    data object None : CustomerSubScreen
    data class Search(val categoryId: String? = null) : CustomerSubScreen
    data class ProductDetail(val product: Product) : CustomerSubScreen
    data object Compare : CustomerSubScreen
    data object Checkout : CustomerSubScreen
    data object Orders : CustomerSubScreen
    data object Addresses : CustomerSubScreen
    data object Offers : CustomerSubScreen
    data object Notifications : CustomerSubScreen
    data object Support : CustomerSubScreen
    data object BrandKit : CustomerSubScreen
    data object Settings : CustomerSubScreen
}

@Composable
fun RafifApp(entryMode: RafifEntryMode = RafifEntryMode.UNIFIED_ECOSYSTEM) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var entryStage by remember { mutableStateOf(EntryStage.SPLASH) }
    var preAuthArabic by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    if (currentUser == null) {
        RafifTheme(isArabic = preAuthArabic) {
            Crossfade(targetState = entryStage, label = "entry_stage") { stage ->
                when (stage) {
                    EntryStage.SPLASH -> RafifSplashScreen(onFinished = { entryStage = EntryStage.ONBOARDING })
                    EntryStage.ONBOARDING -> RafifOnboardingScreen(
                        isArabic = preAuthArabic,
                        onToggleLang = { preAuthArabic = !preAuthArabic },
                        onFinish = { entryStage = EntryStage.AUTH }
                    )
                    EntryStage.AUTH -> RafifAuthScreen(
                        isArabic = preAuthArabic,
                        entryMode = entryMode,
                        onToggleLang = { preAuthArabic = !preAuthArabic },
                        onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                    )
                }
            }
        }
    } else {
        val user = currentUser!!
        val uid = user.uid
        key(uid, entryMode) {
            val viewModel: RafifViewModel = viewModel(
                key = "${uid}_${entryMode.name}",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val pkgDbRes = app.resources.getIdentifier("firestore_database_id", "string", app.packageName)
                        val dbIdRes = if (pkgDbRes != 0) pkgDbRes else R.string.firestore_database_id
                        val db = FirebaseFirestore.getInstance(app.getString(dbIdRes))
                        RafifViewModel(
                            repository = RafifRepository(db),
                            currentUserId = uid,
                            userEmail = user.email ?: "",
                            userDisplayName = user.displayName ?: "",
                            userPhotoUrl = user.photoUrl?.toString() ?: "",
                            entryMode = entryMode
                        )
                    }
                }
            )
            RafifWorkspace(
                viewModel = viewModel,
                entryMode = entryMode,
                onSignOut = {
                    signOut(credentialManager, scope) {
                        currentUser = null
                        entryStage = EntryStage.AUTH
                    }
                }
            )
        }
    }
}

@Composable
private fun RafifWorkspace(
    viewModel: RafifViewModel,
    entryMode: RafifEntryMode,
    onSignOut: () -> Unit
) {
    val showRoleSwitcher = entryMode == RafifEntryMode.UNIFIED_ECOSYSTEM
    val isArabic by viewModel.isArabic.collectAsStateWithLifecycle()
    val reducedMotion by viewModel.reducedMotion.collectAsStateWithLifecycle()
    val appRole by viewModel.appRole.collectAsStateWithLifecycle()
    val isAdminUser by viewModel.isAdminUser.collectAsStateWithLifecycle()
    val adminRole by viewModel.effectiveAdminRole.collectAsStateWithLifecycle()
    val effectiveAdminPermissions by viewModel.effectiveAdminPermissions.collectAsStateWithLifecycle()
    val systemAlertsEnabled by viewModel.systemAlertsEnabled.collectAsStateWithLifecycle()
    val captainProfile by viewModel.captainProfile.collectAsStateWithLifecycle()
    val captainOnline by viewModel.captainOnline.collectAsStateWithLifecycle()
    val selectedCouponCode by viewModel.selectedCouponCode.collectAsStateWithLifecycle()
    val recentlyViewedIds by viewModel.recentlyViewedIds.collectAsStateWithLifecycle()
    val comparedIds by viewModel.comparedProductIds.collectAsStateWithLifecycle()
    val isPlacingOrder by viewModel.isPlacingOrder.collectAsStateWithLifecycle()

    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val systemSettings by viewModel.systemSettings.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val banners by viewModel.banners.collectAsStateWithLifecycle()
    val coupons by viewModel.coupons.collectAsStateWithLifecycle()
    val cartState by viewModel.cartItems.collectAsStateWithLifecycle()
    val favState by viewModel.favorites.collectAsStateWithLifecycle()
    val addressesState by viewModel.addresses.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notifications.collectAsStateWithLifecycle()
    val supportState by viewModel.supportMessages.collectAsStateWithLifecycle()
    val customerOrdersState by viewModel.customerOrders.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val adminOrders by viewModel.adminOrders.collectAsStateWithLifecycle()
    val captainOrders by viewModel.captainOrders.collectAsStateWithLifecycle()
    val captains by viewModel.captains.collectAsStateWithLifecycle()
    val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()
    val complaints by viewModel.complaints.collectAsStateWithLifecycle()
    val admins by viewModel.admins.collectAsStateWithLifecycle()
    val inventoryLogs by viewModel.inventoryLogs.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val adminNotifications by viewModel.adminNotifications.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val cartItems = (cartState as? UiState.Success)?.data ?: emptyList()
    val favorites = (favState as? UiState.Success)?.data ?: emptyList()
    val addresses = (addressesState as? UiState.Success)?.data ?: emptyList()
    val notifications = (notificationsState as? UiState.Success)?.data ?: emptyList()
    val supportMessages = (supportState as? UiState.Success)?.data ?: emptyList()
    val customerOrders = (customerOrdersState as? UiState.Success)?.data ?: emptyList()
    val favIds = remember(favorites) { favorites.map { it.productId }.toSet() }
    val comparedIdSet = remember(comparedIds) { comparedIds.toSet() }
    val comparedProducts = remember(comparedIds, products) {
        comparedIds.mapNotNull { id -> products.firstOrNull { it.id == id } }
    }
    val cartBadgeCount = cartItems.sumOf { it.quantity }.toInt()
    val unreadNotifs = notifications.size
    val recentlyViewed = remember(recentlyViewedIds, products) {
        recentlyViewedIds.mapNotNull { id -> products.firstOrNull { it.id == id } }
    }

    var customerTab by remember { mutableStateOf(CustomerTab.HOME) }
    var subScreen by remember { mutableStateOf<CustomerSubScreen>(CustomerSubScreen.None) }
    var showCaptainSupport by remember { mutableStateOf(false) }
    var showCaptainNotifications by remember { mutableStateOf(false) }
    var activeForegroundBanner by remember { mutableStateOf<ForegroundAlertBannerData?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        ensureRafifNotificationChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission(context)) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(activeForegroundBanner) {
        if (activeForegroundBanner != null) {
            delay(5500L)
            activeForegroundBanner = null
        }
    }

    // Track real-time notifications for Customer / Captain / Admin and raise branded tray + foreground alerts
    var seededNotifBaseline by remember { mutableStateOf(false) }
    val notifiedNotifIds = remember { mutableSetOf<String>() }
    LaunchedEffect(notifications, appRole, isArabic, systemAlertsEnabled) {
        if (!seededNotifBaseline) {
            notifications.forEach { notifiedNotifIds.add(it.id) }
            if (notificationsState is UiState.Success) {
                seededNotifBaseline = true
            }
        } else if (systemAlertsEnabled) {
            notifications
                .filter { !it.read && notifiedNotifIds.add(it.id) }
                .forEach { item ->
                    val notifTitle = if (isArabic) item.titleAr else item.titleEn
                    val notifBody = if (isArabic) item.bodyAr else item.bodyEn
                    val isCustomerView = appRole != AppRole.ADMIN
                    showRafifSystemNotification(
                        context = context,
                        notificationId = rafifSystemNotificationIntId(item.id),
                        title = notifTitle,
                        body = notifBody,
                        category = item.category,
                        isArabic = isArabic,
                        isCustomerAudience = isCustomerView
                    )
                    activeForegroundBanner = ForegroundAlertBannerData(
                        id = item.id,
                        title = notifTitle,
                        body = notifBody,
                        category = item.category,
                        isAdminAlert = false
                    )
                }
        }
    }

    // Track new pickup & assigned orders for active/online Captain
    var seededCaptainBaseline by remember { mutableStateOf(false) }
    val notifiedPickupIds = remember { mutableSetOf<String>() }
    LaunchedEffect(captainOrders, appRole, captainOnline, isArabic, systemAlertsEnabled) {
        val alertableOrders = captainOrders.filter {
            (it.parsedStatus == OrderStatus.READY_FOR_PICKUP && it.captainId.isBlank()) ||
                (it.parsedStatus == OrderStatus.CAPTAIN_ASSIGNED && it.captainId == viewModel.currentUserId)
        }
        if (!seededCaptainBaseline) {
            alertableOrders.forEach { notifiedPickupIds.add(it.id) }
            if (captainOrders.isNotEmpty()) seededCaptainBaseline = true
        } else if (appRole == AppRole.CAPTAIN && captainOnline && systemAlertsEnabled) {
            alertableOrders
                .filter { notifiedPickupIds.add(it.id) }
                .forEach { ord ->
                    val isAssigned = ord.parsedStatus == OrderStatus.CAPTAIN_ASSIGNED
                    showRafifSystemNotification(
                        context = context,
                        notificationId = rafifSystemNotificationIntId("pickup_${ord.id}_${ord.status}"),
                        title = if (isAssigned) {
                            if (isArabic) "تم تكليفك بتوصيل طلب • ${ord.orderNumber}" else "Order Assigned to You • ${ord.orderNumber}"
                        } else {
                            if (isArabic) "طلب جديد جاهز للتوصيل • ${ord.orderNumber}" else "New Pickup Ready • ${ord.orderNumber}"
                        },
                        body = ord.deliveryAddress,
                        category = "DELIVERY",
                        isArabic = isArabic,
                        isCustomerAudience = false
                    )
                }
        }
    }

    // Track real-time operational alerts and incoming orders for Admin
    var seededAdminNotifBaseline by remember { mutableStateOf(false) }
    val notifiedAdminAlertIds = remember { mutableSetOf<String>() }
    LaunchedEffect(adminNotifications, appRole, isAdminUser, isArabic, systemAlertsEnabled) {
        if (!seededAdminNotifBaseline) {
            adminNotifications.forEach { notifiedAdminAlertIds.add(it.id) }
            if (adminNotifications.isNotEmpty()) seededAdminNotifBaseline = true
        } else if (appRole == AppRole.ADMIN && isAdminUser && systemAlertsEnabled) {
            adminNotifications
                .filter { !it.read && notifiedAdminAlertIds.add(it.id) }
                .forEach { alert ->
                    val alertTitle = if (isArabic) alert.titleAr else alert.titleEn
                    val alertBody = if (isArabic) alert.bodyAr else alert.bodyEn
                    showRafifSystemNotification(
                        context = context,
                        notificationId = rafifSystemNotificationIntId("adm_alert_${alert.id}"),
                        title = alertTitle,
                        body = alertBody,
                        category = alert.type,
                        isArabic = isArabic,
                        isCustomerAudience = false
                    )
                    activeForegroundBanner = ForegroundAlertBannerData(
                        id = alert.id,
                        title = alertTitle,
                        body = alertBody,
                        category = alert.type,
                        isAdminAlert = true
                    )
                }
        }
    }

    var seededAdminBaseline by remember { mutableStateOf(false) }
    val notifiedAdminOrderIds = remember { mutableSetOf<String>() }
    LaunchedEffect(adminOrders, appRole, isAdminUser, isArabic, systemAlertsEnabled) {
        val incoming = adminOrders.filter { it.parsedStatus == OrderStatus.RECEIVED }
        if (!seededAdminBaseline) {
            incoming.forEach { notifiedAdminOrderIds.add(it.id) }
            if (adminOrders.isNotEmpty()) seededAdminBaseline = true
        } else if (appRole == AppRole.ADMIN && isAdminUser && systemAlertsEnabled) {
            incoming
                .filter { notifiedAdminOrderIds.add(it.id) }
                .forEach { ord ->
                    showRafifSystemNotification(
                        context = context,
                        notificationId = rafifSystemNotificationIntId("admin_ord_${ord.id}"),
                        title = if (isArabic) "طلب جديد في رَفِيف • ${ord.orderNumber}" else "New RAFIF Order • ${ord.orderNumber}",
                        body = "${ord.customerName} • ${ord.deliveryAddress}",
                        category = "ORDER",
                        isArabic = isArabic,
                        isCustomerAudience = false
                    )
                }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(
        enabled = showCaptainSupport ||
            showCaptainNotifications ||
            subScreen != CustomerSubScreen.None ||
            (showRoleSwitcher && appRole != AppRole.CUSTOMER) ||
            (appRole == AppRole.CUSTOMER && customerTab != CustomerTab.HOME)
    ) {
        when {
            showCaptainNotifications -> showCaptainNotifications = false
            showCaptainSupport -> showCaptainSupport = false
            subScreen != CustomerSubScreen.None -> subScreen = CustomerSubScreen.None
            showRoleSwitcher && appRole != AppRole.CUSTOMER -> viewModel.selectAppRole(AppRole.CUSTOMER)
            customerTab != CustomerTab.HOME -> customerTab = CustomerTab.HOME
        }
    }

    RafifTheme(isArabic = isArabic) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = IvoryPink,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (appRole == AppRole.CUSTOMER && subScreen == CustomerSubScreen.None) {
                    RafifBottomNavBar(
                        currentTab = customerTab,
                        cartCount = cartBadgeCount,
                        isArabic = isArabic,
                        reducedMotion = reducedMotion,
                        onSelectTab = { customerTab = it }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (appRole) {
                    AppRole.ADMIN -> AdminAppScreen(
                        isArabic = isArabic,
                        reducedMotion = reducedMotion,
                        showRoleSwitcher = showRoleSwitcher,
                        isAdminUser = isAdminUser,
                        isSuperAdmin = viewModel.isSuperAdminEmail,
                        currentAppRole = appRole,
                        currentAdminRole = adminRole,
                        effectivePermissions = effectiveAdminPermissions,
                        currentAdminName = profile?.displayName?.ifBlank { viewModel.userDisplayName } ?: viewModel.userDisplayName,
                        currentAdminEmail = viewModel.userEmail,
                        products = products,
                        categories = categories,
                        banners = banners,
                        orders = adminOrders,
                        captains = captains,
                        coupons = coupons,
                        users = adminUsers,
                        reviews = reviews,
                        complaints = complaints,
                        admins = admins,
                        inventoryLogs = inventoryLogs,
                        auditLogs = auditLogs,
                        adminNotifications = adminNotifications,
                        personalNotifications = notifications,
                        systemSettings = systemSettings,
                        onSelectAppRole = { viewModel.selectAppRole(it) },
                        onSelectAdminRole = { viewModel.selectAdminRole(it) },
                        onSeedCatalog = { viewModel.seedCatalog() },
                        onSaveProduct = { viewModel.saveProduct(it) },
                        onDeleteProduct = { viewModel.deleteProduct(it) },
                        onDeleteProducts = { viewModel.deleteProducts(it) },
                        onSaveCategory = { viewModel.saveCategory(it) },
                        onDeleteCategory = { viewModel.deleteCategory(it) },
                        onRestoreDefaultCategories = { viewModel.restoreDefaultCategories(it) },
                        onSaveCoupon = { viewModel.saveCoupon(it) },
                        onSaveBanner = { viewModel.saveBanner(it) },
                        onBroadcastNotification = { tAr, tEn, bAr, bEn -> viewModel.broadcastNotification(tAr, tEn, bAr, bEn) },
                        onSendTargetedNotification = { aud, ids, cat, tAr, tEn, bAr, bEn ->
                            viewModel.sendTargetedNotification(aud, ids, cat, tAr, tEn, bAr, bEn)
                        },
                        onMarkAdminNotifRead = { id ->
                            cancelRafifSystemNotification(context, "adm_alert_$id")
                            viewModel.markAdminNotificationRead(id)
                        },
                        onMarkAllAdminNotifsRead = {
                            cancelAllRafifSystemNotifications(context)
                            viewModel.markAllAdminNotificationsRead()
                        },
                        onMarkPersonalNotifRead = { id ->
                            cancelRafifSystemNotification(context, id)
                            viewModel.markNotificationRead(id)
                        },
                        onUpdateOrder = { ord, st, capId, capName -> viewModel.updateOrderStatus(ord, st, capId, capName) },
                        onSaveCaptain = { viewModel.saveCaptain(it) },
                        onUpdateUserStatus = { uid, st -> viewModel.updateUserStatus(uid, st) },
                        onResolveComplaint = { id, st, note -> viewModel.resolveComplaint(id, st, note) },
                        onModerateReview = { id, appv -> viewModel.moderateReview(id, appv) },
                        onDeleteReview = { viewModel.deleteReview(it) },
                        onSaveAdminMember = { uid, member -> viewModel.saveAdminMember(uid, member) },
                        onHireUserAsAdmin = { user, title, role, perms, active ->
                            viewModel.hireUserAsAdmin(user, title, role, perms, active)
                        },
                        onHireUserAsCaptain = { user, phone, vehicle, zone, active ->
                            viewModel.hireUserAsCaptain(user, phone, vehicle, zone, active)
                        },
                        onRevokeAdminMember = { viewModel.revokeAdminMember(it) },
                        onSaveSystemSettings = { viewModel.saveSystemSettings(it) },
                        onSignOut = onSignOut
                    )

                    AppRole.CAPTAIN -> {
                        when {
                            showCaptainNotifications -> NotificationsScreen(
                                isArabic = isArabic,
                                notifications = notifications,
                                onBack = { showCaptainNotifications = false },
                                onMarkRead = { id ->
                                    cancelRafifSystemNotification(context, id)
                                    viewModel.markNotificationRead(id)
                                },
                                onMarkAllRead = {
                                    cancelAllRafifSystemNotifications(context)
                                    viewModel.markAllNotificationsRead(notifications.map { it.id })
                                }
                            )
                            showCaptainSupport -> SupportChatScreen(
                                isArabic = isArabic,
                                messages = supportMessages,
                                onBack = { showCaptainSupport = false },
                                onSend = { viewModel.sendSupportMessage(it) }
                            )
                            else -> CaptainAppScreen(
                                isArabic = isArabic,
                                reducedMotion = reducedMotion,
                                showRoleSwitcher = showRoleSwitcher,
                                currentAppRole = appRole,
                                captainName = captainProfile?.name ?: profile?.displayName?.ifBlank { viewModel.userDisplayName } ?: "كابتن رفيف",
                                captainProfile = captainProfile,
                                isOnline = captainOnline,
                                orders = captainOrders,
                                unreadNotifications = unreadNotifs,
                                onSelectAppRole = { viewModel.selectAppRole(it) },
                                onToggleOnline = { viewModel.toggleCaptainOnline() },
                                onAcceptOrder = { viewModel.captainAcceptOrder(it) },
                                onRejectOrder = { viewModel.captainRejectOrder(it) },
                                onProgressDelivery = { ord, st -> viewModel.captainProgressDelivery(ord, st) },
                                onCompleteDelivery = { ord, note -> viewModel.captainCompleteDelivery(ord, note) },
                                onFailDelivery = { ord, reason -> viewModel.captainFailDelivery(ord, reason) },
                                onOpenSupport = { showCaptainSupport = true },
                                onOpenNotifications = { showCaptainNotifications = true },
                                onSignOut = onSignOut
                            )
                        }
                    }

                    AppRole.CUSTOMER -> {
                        when (val s = subScreen) {
                            is CustomerSubScreen.Search -> AllProductsSearchScreen(
                                isArabic = isArabic,
                                reducedMotion = reducedMotion,
                                initialCategoryId = s.categoryId,
                                categories = categories,
                                products = products,
                                favoriteIds = favIds,
                                comparedIds = comparedIdSet,
                                onBack = { subScreen = CustomerSubScreen.None },
                                onOpenProduct = {
                                    viewModel.markProductViewed(it.id)
                                    subScreen = CustomerSubScreen.ProductDetail(it)
                                },
                                onOpenCompare = { subScreen = CustomerSubScreen.Compare },
                                onAddToCart = { viewModel.addToCart(it) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onToggleCompare = { viewModel.toggleCompareProduct(it.id) }
                            )

                            is CustomerSubScreen.ProductDetail -> ProductDetailScreen(
                                product = s.product,
                                reviews = reviews.filter { it.productId == s.product.id },
                                isFavorite = favIds.contains(s.product.id),
                                isCompared = comparedIdSet.contains(s.product.id),
                                isArabic = isArabic,
                                onBack = { subScreen = CustomerSubScreen.None },
                                onToggleFavorite = { viewModel.toggleFavorite(s.product) },
                                onToggleCompare = { viewModel.toggleCompareProduct(s.product.id) },
                                onOpenCompare = { subScreen = CustomerSubScreen.Compare },
                                onAddToCart = { sz, clr, qty -> viewModel.addToCart(s.product, sz, clr, qty) },
                                onSubmitReview = { rating, comment -> viewModel.addReview(s.product.id, rating, comment) }
                            )

                            CustomerSubScreen.Compare -> CustomerCompareScreen(
                                isArabic = isArabic,
                                comparedProducts = comparedProducts,
                                onBack = { subScreen = CustomerSubScreen.None },
                                onOpenProduct = { subScreen = CustomerSubScreen.ProductDetail(it) },
                                onRemoveProduct = { viewModel.toggleCompareProduct(it) },
                                onClearAll = { viewModel.clearCompareProducts() },
                                onAddToCart = { viewModel.addToCart(it) }
                            )

                            CustomerSubScreen.Checkout -> CheckoutScreen(
                                isArabic = isArabic,
                                cartItems = cartItems,
                                addresses = addresses,
                                defaultName = profile?.displayName ?: viewModel.userDisplayName,
                                defaultPhone = profile?.phone ?: "",
                                coupons = coupons,
                                selectedCouponCode = selectedCouponCode,
                                systemSettings = systemSettings,
                                isPlacingOrder = isPlacingOrder,
                                onBack = { subScreen = CustomerSubScreen.None },
                                onSaveAddress = { viewModel.saveAddress(it) },
                                onPlaceOrder = { name, phone, addr, zone, fee, done ->
                                    viewModel.placeOrder(name, phone, addr, zone, cartItems, fee, done)
                                },
                                onTrackOrder = { subScreen = CustomerSubScreen.Orders },
                                onGoHome = {
                                    subScreen = CustomerSubScreen.None
                                    customerTab = CustomerTab.HOME
                                }
                            )

                            CustomerSubScreen.Orders -> OrdersTrackingScreen(
                                isArabic = isArabic,
                                orders = customerOrders,
                                onBack = { subScreen = CustomerSubScreen.None },
                                onCancelOrder = { viewModel.cancelOrder(it) },
                                onReorder = { ord ->
                                    viewModel.reorderOrder(ord) {
                                        subScreen = CustomerSubScreen.None
                                        customerTab = CustomerTab.CART
                                    }
                                },
                                onReportProblem = { orderNum, subject, details ->
                                    viewModel.submitComplaint(orderNum, subject, details)
                                }
                            )

                            CustomerSubScreen.Addresses -> AddressBookScreen(
                                isArabic = isArabic,
                                addresses = addresses,
                                defaultPhone = profile?.phone ?: "",
                                onBack = { subScreen = CustomerSubScreen.None },
                                onSaveAddress = { viewModel.saveAddress(it) },
                                onDeleteAddress = { viewModel.deleteAddress(it) },
                                onSetPrimary = { viewModel.setPrimaryAddress(it, addresses) }
                            )

                            CustomerSubScreen.Offers -> OffersScreen(
                                isArabic = isArabic,
                                coupons = coupons,
                                onBack = { subScreen = CustomerSubScreen.None },
                                onApplyCoupon = {
                                    viewModel.applyCoupon(it)
                                    subScreen = CustomerSubScreen.None
                                    customerTab = CustomerTab.CART
                                }
                            )

                            CustomerSubScreen.Notifications -> NotificationsScreen(
                                isArabic = isArabic,
                                notifications = notifications,
                                onBack = { subScreen = CustomerSubScreen.None },
                                onMarkRead = { id ->
                                    cancelRafifSystemNotification(context, id)
                                    viewModel.markNotificationRead(id)
                                },
                                onMarkAllRead = {
                                    cancelAllRafifSystemNotifications(context)
                                    viewModel.markAllNotificationsRead(notifications.map { it.id })
                                }
                            )

                            CustomerSubScreen.Support -> SupportChatScreen(
                                isArabic = isArabic,
                                messages = supportMessages,
                                onBack = { subScreen = CustomerSubScreen.None },
                                onSend = { viewModel.sendSupportMessage(it) }
                            )

                            CustomerSubScreen.BrandKit -> BrandKitScreen(
                                isArabic = isArabic,
                                onBack = { subScreen = CustomerSubScreen.None }
                            )

                            CustomerSubScreen.Settings -> PrivacySettingsScreen(
                                isArabic = isArabic,
                                reducedMotion = reducedMotion,
                                systemAlertsEnabled = systemAlertsEnabled,
                                profile = profile,
                                systemSettings = systemSettings,
                                onBack = { subScreen = CustomerSubScreen.None },
                                onToggleLang = { viewModel.toggleLanguage() },
                                onToggleReducedMotion = { viewModel.setReducedMotion(it) },
                                onToggleSystemAlerts = { viewModel.toggleSystemAlerts(it) },
                                onUpdateProfile = { name, phone -> viewModel.updateProfile(name, phone) },
                                onDeleteAccount = { viewModel.deleteAccount(onSignOut) }
                            )

                            CustomerSubScreen.None -> {
                                when (customerTab) {
                                    CustomerTab.HOME -> CustomerHomeScreen(
                                        isArabic = isArabic,
                                        reducedMotion = reducedMotion,
                                        showRoleSwitcher = showRoleSwitcher,
                                        currentRole = appRole,
                                        banners = banners,
                                        categories = categories,
                                        products = products,
                                        coupons = coupons,
                                        favoriteIds = favIds,
                                        comparedIds = comparedIdSet,
                                        recentlyViewed = recentlyViewed,
                                        unreadNotifications = unreadNotifs,
                                        onSelectRole = { viewModel.selectAppRole(it) },
                                        onToggleLang = { viewModel.toggleLanguage() },
                                        onOpenSearch = { subScreen = CustomerSubScreen.Search() },
                                        onOpenNotifications = { subScreen = CustomerSubScreen.Notifications },
                                        onOpenCategories = { customerTab = CustomerTab.CATEGORIES },
                                        onOpenCategory = { catId -> subScreen = CustomerSubScreen.Search(catId) },
                                        onOpenProduct = {
                                            viewModel.markProductViewed(it.id)
                                            subScreen = CustomerSubScreen.ProductDetail(it)
                                        },
                                        onOpenAllProducts = { subScreen = CustomerSubScreen.Search() },
                                        onOpenOffers = { subScreen = CustomerSubScreen.Offers },
                                        onOpenCompare = { subScreen = CustomerSubScreen.Compare },
                                        onAddToCart = { viewModel.addToCart(it) },
                                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                                        onToggleCompare = { viewModel.toggleCompareProduct(it.id) },
                                        onApplyCoupon = { viewModel.applyCoupon(it) }
                                    )

                                    CustomerTab.CATEGORIES -> CategoriesScreen(
                                        isArabic = isArabic,
                                        categories = categories,
                                        products = products,
                                        onSelectCategory = { catId -> subScreen = CustomerSubScreen.Search(catId) }
                                    )

                                    CustomerTab.FAVORITES -> FavoritesScreen(
                                        isArabic = isArabic,
                                        favorites = favorites,
                                        allProducts = products,
                                        onOpenProduct = {
                                            viewModel.markProductViewed(it.id)
                                            subScreen = CustomerSubScreen.ProductDetail(it)
                                        },
                                        onRemoveFavorite = { viewModel.toggleFavorite(it) },
                                        onAddToCart = { viewModel.addToCart(it) },
                                        onExplore = { customerTab = CustomerTab.HOME }
                                    )

                                    CustomerTab.CART -> CartScreen(
                                        isArabic = isArabic,
                                        cartItems = cartItems,
                                        coupons = coupons,
                                        selectedCouponCode = selectedCouponCode,
                                        systemSettings = systemSettings,
                                        onUpdateQty = { id, qty -> viewModel.updateCartQuantity(id, qty) },
                                        onApplyCoupon = { viewModel.applyCoupon(it) },
                                        onClearCoupon = { viewModel.clearCoupon() },
                                        onCheckout = { subScreen = CustomerSubScreen.Checkout },
                                        onExplore = { customerTab = CustomerTab.HOME }
                                    )

                                    CustomerTab.PROFILE -> CustomerProfileScreen(
                                        isArabic = isArabic,
                                        reducedMotion = reducedMotion,
                                        showRoleSwitcher = showRoleSwitcher,
                                        currentRole = appRole,
                                        profile = profile,
                                        fallbackName = viewModel.userDisplayName.ifBlank { "عضوة رفيف" },
                                        fallbackEmail = viewModel.userEmail,
                                        orderCount = customerOrders.size,
                                        onSelectRole = { viewModel.selectAppRole(it) },
                                        onOpenOrders = { subScreen = CustomerSubScreen.Orders },
                                        onOpenAddresses = { subScreen = CustomerSubScreen.Addresses },
                                        onOpenOffers = { subScreen = CustomerSubScreen.Offers },
                                        onOpenSupport = { subScreen = CustomerSubScreen.Support },
                                        onOpenNotifications = { subScreen = CustomerSubScreen.Notifications },
                                        onOpenBrandKit = { subScreen = CustomerSubScreen.BrandKit },
                                        onOpenSettings = { subScreen = CustomerSubScreen.Settings },
                                        onSignOut = onSignOut
                                    )
                                }
                            }
                        }
                    }
                }

                RafifForegroundAlertBanner(
                    banner = activeForegroundBanner,
                    isArabic = isArabic,
                    onTapReadAndOpen = { banner ->
                        if (banner.isAdminAlert) {
                            cancelRafifSystemNotification(context, "adm_alert_${banner.id}")
                            viewModel.markAdminNotificationRead(banner.id)
                        } else {
                            cancelRafifSystemNotification(context, banner.id)
                            viewModel.markNotificationRead(banner.id)
                        }
                        activeForegroundBanner = null
                    },
                    onDismiss = { activeForegroundBanner = null },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(10f)
                )
            }
        }
    }
}

@Composable
private fun RafifBottomNavBar(
    currentTab: CustomerTab,
    cartCount: Int,
    isArabic: Boolean,
    reducedMotion: Boolean,
    onSelectTab: (CustomerTab) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        shape = RoundedCornerShape(26.dp),
        color = PureWhite,
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CustomerTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val scale by animateFloatAsState(
                    targetValue = if (selected && !reducedMotion) 1.08f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "nav_scale"
                )
                val pillColor by animateColorAsState(
                    if (selected) SoftBlush else Color.Transparent,
                    label = "nav_pill"
                )
                val contentColor by animateColorAsState(
                    if (selected) DeepRaspberry else MutedMauve,
                    label = "nav_fg"
                )
                Column(
                    modifier = Modifier
                        .height(52.dp)
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(pillColor)
                        .clickable { onSelectTab(tab) }
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .testTag("nav_tab_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (tab == CustomerTab.CART && cartCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = HotPink) {
                                    Text("$cartCount", color = PureWhite)
                                }
                            }
                        ) {
                            Icon(tab.icon, contentDescription = tab.labelEn, tint = contentColor, modifier = Modifier.size(22.dp))
                        }
                    } else {
                        Icon(tab.icon, contentDescription = tab.labelEn, tint = contentColor, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        text = if (isArabic) tab.labelAr else tab.labelEn,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                        color = if (selected) DeepPlum else MutedMauve,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
