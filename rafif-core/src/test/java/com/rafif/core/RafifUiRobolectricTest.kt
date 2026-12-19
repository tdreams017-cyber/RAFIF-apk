package com.rafif.core

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.rafif.core.data.AdminRole
import com.rafif.core.data.AppRole
import com.rafif.core.data.NotificationItem
import com.rafif.core.data.Order
import com.rafif.core.data.SeedCatalog
import com.rafif.core.data.SystemSettings
import com.rafif.core.ui.screens.AdminAppScreen
import com.rafif.core.ui.screens.AdminMarketingTab
import com.rafif.core.ui.screens.BrandKitScreen
import com.rafif.core.ui.screens.CaptainAppScreen
import com.rafif.core.ui.screens.CustomerHomeScreen
import com.rafif.core.ui.screens.NotificationsScreen
import com.rafif.core.ui.theme.RafifTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RafifUiRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val categories = SeedCatalog.categories.map { (id, cat, _) -> cat.copy(id = id) }
    private val products = SeedCatalog.products.map { (id, prod) -> prod.copy(id = id) }
    private val banners = SeedCatalog.banners.map { (id, banner) -> banner.copy(id = id) }
    private val coupons = SeedCatalog.coupons.map { (id, coupon) -> coupon.copy(id = id) }
    private val captains = SeedCatalog.captains.map { (id, cap) -> cap.copy(id = id) }

    @Test
    fun customerHomeHidesRoleSwitcherInStandaloneModeAndShowsCatalog() {
        composeTestRule.setContent {
            RafifTheme(isArabic = false) {
                CustomerHomeScreen(
                    isArabic = false,
                    reducedMotion = true,
                    showRoleSwitcher = false,
                    currentRole = AppRole.CUSTOMER,
                    banners = banners,
                    categories = categories,
                    products = products,
                    coupons = coupons,
                    favoriteIds = emptySet(),
                    comparedIds = emptySet(),
                    recentlyViewed = emptyList(),
                    unreadNotifications = 0,
                    onSelectRole = {},
                    onToggleLang = {},
                    onOpenSearch = {},
                    onOpenNotifications = {},
                    onOpenCategories = {},
                    onOpenCategory = {},
                    onOpenProduct = {},
                    onOpenAllProducts = {},
                    onOpenOffers = {},
                    onOpenCompare = {},
                    onAddToCart = {},
                    onToggleFavorite = {},
                    onToggleCompare = {},
                    onApplyCoupon = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("role_switcher").assertDoesNotExist()
        composeTestRule.onNodeWithTag("home_search_bar").assertIsDisplayed()
        composeTestRule.onAllNodes(hasScrollAction()).onFirst()
            .performScrollToNode(hasText("Recommended for You"))
        composeTestRule.onNodeWithText("Recommended for You").assertIsDisplayed()
    }

    @Test
    fun adminScreenEnforcesRbacAndHidesRoleSwitcherInStandaloneMode() {
        composeTestRule.setContent {
            RafifTheme(isArabic = false) {
                AdminAppScreen(
                    isArabic = false,
                    reducedMotion = true,
                    showRoleSwitcher = false,
                    isAdminUser = true,
                    isSuperAdmin = false,
                    currentAppRole = AppRole.ADMIN,
                    currentAdminRole = AdminRole.PRODUCT_MANAGER,
                    products = products,
                    categories = categories,
                    banners = banners,
                    orders = emptyList(),
                    captains = captains,
                    coupons = coupons,
                    users = emptyList(),
                    reviews = emptyList(),
                    complaints = emptyList(),
                    admins = emptyList(),
                    inventoryLogs = emptyList(),
                    auditLogs = emptyList(),
                    systemSettings = SystemSettings.default(),
                    onSelectAppRole = {},
                    onSelectAdminRole = {},
                    onSeedCatalog = {},
                    onSaveProduct = {},
                    onDeleteProduct = {},
                    onSaveCategory = {},
                    onSaveCoupon = {},
                    onSaveBanner = {},
                    onBroadcastNotification = { _, _, _, _ -> },
                    onUpdateOrder = { _, _, _, _ -> },
                    onSaveCaptain = {},
                    onUpdateUserStatus = { _, _ -> },
                    onResolveComplaint = { _, _, _ -> },
                    onModerateReview = { _, _ -> },
                    onDeleteReview = {},
                    onSaveAdminMember = { _, _ -> },
                    onSaveSystemSettings = {},
                    onSignOut = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("role_switcher").assertDoesNotExist()

        composeTestRule.onNodeWithTag("admin_tab_products").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("+ Add New Product").assertIsDisplayed()

        composeTestRule.onNodeWithTag("admin_tab_orders").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(
            composeTestRule.onAllNodesWithText("Order Manager / Admin", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        )
    }

    @Test
    fun captainScreenRendersPickupQueueAndHidesRoleSwitcherInStandaloneMode() {
        val sampleOrder = Order(
            id = "ord_1",
            orderNumber = "RF-1042",
            customerName = "Zainab Ali",
            customerPhone = "07701112233",
            deliveryAddress = "Baghdad - Mansour",
            status = "READY_FOR_PICKUP",
            totalIqd = 65000L,
            deliveryFeeIqd = 5000L
        )
        composeTestRule.setContent {
            RafifTheme(isArabic = false) {
                CaptainAppScreen(
                    isArabic = false,
                    reducedMotion = true,
                    showRoleSwitcher = false,
                    currentAppRole = AppRole.CAPTAIN,
                    captainName = "Mustafa Kareem",
                    captainProfile = captains.firstOrNull(),
                    isOnline = true,
                    orders = listOf(sampleOrder),
                    onSelectAppRole = {},
                    onToggleOnline = {},
                    onAcceptOrder = {},
                    onRejectOrder = {},
                    onProgressDelivery = { _, _ -> },
                    onCompleteDelivery = { _, _ -> },
                    onFailDelivery = { _, _ -> },
                    onOpenSupport = {},
                    onSignOut = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("role_switcher").assertDoesNotExist()
        assertTrue(composeTestRule.onAllNodesWithText("Accept Delivery").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeTestRule.onAllNodesWithText("COD", substring = true).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun notificationsScreenShowsUnreadBadgeAndMarkAllRead() {
        var markAllCalled = false
        val items = listOf(
            NotificationItem(id = "n1", titleEn = "Order Shipped", bodyEn = "Your RAFIF box is on the way", read = false),
            NotificationItem(id = "n2", titleEn = "Welcome", bodyEn = "Welcome to RAFIF", read = true)
        )
        composeTestRule.setContent {
            RafifTheme(isArabic = false) {
                NotificationsScreen(
                    isArabic = false,
                    notifications = items,
                    onBack = {},
                    onMarkRead = {},
                    onMarkAllRead = { markAllCalled = true }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mark_all_read_button").assertIsDisplayed().performClick()
        assertTrue(markAllCalled)
    }

    @Test
    fun adminProductAndBannerDialogsExposeDevicePhotoUploadWithoutJargon() {
        composeTestRule.setContent {
            RafifTheme(isArabic = false) {
                AdminAppScreen(
                    isArabic = false,
                    reducedMotion = true,
                    showRoleSwitcher = false,
                    isAdminUser = true,
                    isSuperAdmin = true,
                    currentAppRole = AppRole.ADMIN,
                    currentAdminRole = AdminRole.SUPER_ADMIN,
                    products = products,
                    categories = categories,
                    banners = banners,
                    orders = emptyList(),
                    captains = captains,
                    coupons = coupons,
                    users = emptyList(),
                    reviews = emptyList(),
                    complaints = emptyList(),
                    admins = emptyList(),
                    inventoryLogs = emptyList(),
                    auditLogs = emptyList(),
                    systemSettings = SystemSettings.default(),
                    onSelectAppRole = {},
                    onSelectAdminRole = {},
                    onSeedCatalog = {},
                    onSaveProduct = {},
                    onDeleteProduct = {},
                    onSaveCategory = {},
                    onSaveCoupon = {},
                    onSaveBanner = {},
                    onBroadcastNotification = { _, _, _, _ -> },
                    onUpdateOrder = { _, _, _, _ -> },
                    onSaveCaptain = {},
                    onUpdateUserStatus = { _, _ -> },
                    onResolveComplaint = { _, _, _ -> },
                    onModerateReview = { _, _ -> },
                    onDeleteReview = {},
                    onSaveAdminMember = { _, _ -> },
                    onSaveSystemSettings = {},
                    onSignOut = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        assertTrue(composeTestRule.onAllNodesWithText("Firestore", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(composeTestRule.onAllNodesWithText("RBAC", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(composeTestRule.onAllNodesWithText("COD", substring = true).fetchSemanticsNodes().isEmpty())

        composeTestRule.onNodeWithTag("admin_tab_products").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("+ Add New Product").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("upload_photo_button").assertIsDisplayed()
    }

    @Test
    fun adminMarketingDialogShowsBannerPhotoUpload() {
        composeTestRule.setContent {
            RafifTheme(isArabic = false) {
                AdminMarketingTab(
                    isArabic = false,
                    canEdit = true,
                    banners = banners,
                    coupons = coupons,
                    categories = categories,
                    onSaveBanner = {},
                    onSaveCoupon = {},
                    onBroadcastNotification = { _, _, _, _ -> }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("+ Banner").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("upload_photo_button").assertIsDisplayed()
    }

    @Test
    fun brandKitScreenOmitsTechnicalTypographyJargon() {
        composeTestRule.setContent {
            RafifTheme(isArabic = false) {
                BrandKitScreen(isArabic = false, onBack = {})
            }
        }
        composeTestRule.waitForIdle()
        assertTrue(composeTestRule.onAllNodesWithText("Design System", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(composeTestRule.onAllNodesWithText("Typography System", substring = true).fetchSemanticsNodes().isEmpty())
        composeTestRule.onAllNodes(hasScrollAction()).onFirst()
            .performScrollToNode(hasText("Boutique Craftsmanship"))
        composeTestRule.onNodeWithText("Boutique Craftsmanship").assertIsDisplayed()
    }
}
