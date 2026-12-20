package com.rafif.core

import com.rafif.core.data.AdminMember
import com.rafif.core.data.AdminPermission
import com.rafif.core.data.AdminRole
import com.rafif.core.data.OrderStatus
import com.rafif.core.data.SeedCatalog
import com.rafif.core.data.SystemSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RafifDomainUnitTest {

    @Test
    fun adminRoleRbacMatrixEnforcesStrictCapabilities() {
        assertTrue(AdminRole.SUPER_ADMIN.canManageRbac)
        assertTrue(AdminRole.SUPER_ADMIN.canManageSystem)
        assertTrue(AdminRole.SUPER_ADMIN.canManageProducts)
        assertTrue(AdminRole.SUPER_ADMIN.canManageOrders)
        assertTrue(AdminRole.SUPER_ADMIN.canManageSupport)
        assertTrue(AdminRole.SUPER_ADMIN.canManageFinance)
        assertTrue(AdminRole.SUPER_ADMIN.canManageMarketing)

        assertFalse(AdminRole.ADMIN.canManageRbac)
        assertTrue(AdminRole.ADMIN.canManageSystem)

        assertTrue(AdminRole.PRODUCT_MANAGER.canManageProducts)
        assertTrue(AdminRole.PRODUCT_MANAGER.canManageMarketing)
        assertFalse(AdminRole.PRODUCT_MANAGER.canManageOrders)
        assertFalse(AdminRole.PRODUCT_MANAGER.canManageRbac)

        assertTrue(AdminRole.ORDER_MANAGER.canManageOrders)
        assertFalse(AdminRole.ORDER_MANAGER.canManageProducts)
        assertFalse(AdminRole.ORDER_MANAGER.canManageFinance)

        assertTrue(AdminRole.SUPPORT_MANAGER.canManageSupport)
        assertFalse(AdminRole.SUPPORT_MANAGER.canManageOrders)

        assertTrue(AdminRole.FINANCE_MANAGER.canManageFinance)
        assertTrue(AdminRole.FINANCE_MANAGER.canManageMarketing)
        assertFalse(AdminRole.FINANCE_MANAGER.canManageSupport)

        assertEquals(AdminRole.ADMIN, AdminRole.fromRaw("UNKNOWN_ROLE"))
        assertEquals(AdminRole.SUPER_ADMIN, AdminRole.fromRaw("SUPER_ADMIN"))
    }

    @Test
    fun adminPermissionResolutionSupportsCustomAndInactiveMembers() {
        val customMember = AdminMember(
            id = "u_staff_1",
            email = "noor@rafif.iq",
            name = "Noor",
            role = AdminRole.CUSTOM.name,
            permissions = listOf(
                AdminPermission.MANAGE_PRODUCTS.name,
                AdminPermission.MANAGE_ORDERS.name
            ),
            active = true
        )
        assertEquals(
            setOf(AdminPermission.MANAGE_PRODUCTS, AdminPermission.MANAGE_ORDERS),
            AdminRole.resolvePermissions(customMember)
        )

        val pausedMember = customMember.copy(active = false)
        assertTrue(AdminRole.resolvePermissions(pausedMember).isEmpty())

        val legacyOrderManager = AdminMember(
            id = "u_staff_2",
            role = AdminRole.ORDER_MANAGER.name,
            permissions = emptyList(),
            active = true
        )
        assertEquals(AdminRole.ORDER_MANAGER.defaultPermissions, AdminRole.resolvePermissions(legacyOrderManager))
    }

    @Test
    fun orderStatusLifecycleParsesAllStates() {
        assertEquals(0, OrderStatus.RECEIVED.stepIndex)
        assertEquals(3, OrderStatus.READY_FOR_PICKUP.stepIndex)
        assertEquals(7, OrderStatus.DELIVERED.stepIndex)
        assertEquals(-2, OrderStatus.FAILED_DELIVERY.stepIndex)
        assertEquals(-1, OrderStatus.CANCELLED.stepIndex)
        assertEquals(OrderStatus.ON_WAY_TO_CUSTOMER, OrderStatus.fromRaw("ON_WAY_TO_CUSTOMER"))
        assertEquals(OrderStatus.RECEIVED, OrderStatus.fromRaw(null))
    }

    @Test
    fun systemSettingsParsesIraqiDeliveryZonesAndFallback() {
        val defaults = SystemSettings.default()
        val zones = defaults.parseZoneFees()
        assertEquals(4, zones.size)
        assertEquals("بغداد - المنصور والكرخ" to 5000L, zones.first())
        assertEquals("أربيل والبصرة والمحافظات" to 8000L, zones.last())

        val emptyZones = defaults.copy(deliveryZones = emptyList(), defaultDeliveryFeeIqd = 6500L)
        assertEquals(listOf("بغداد - التوصيل القياسي" to 6500L), emptyZones.parseZoneFees())
    }

    @Test
    fun seedCatalogHasValidIraqiCommerceData() {
        assertTrue(SeedCatalog.categories.isNotEmpty())
        assertTrue(SeedCatalog.products.isNotEmpty())
        assertTrue(SeedCatalog.banners.isNotEmpty())
        assertTrue(SeedCatalog.coupons.isNotEmpty())
        assertTrue(SeedCatalog.captains.isNotEmpty())
        SeedCatalog.products.forEach { (id, product) ->
            assertTrue("Product $id nameAr blank", product.nameAr.isNotBlank())
            assertTrue("Product $id nameEn blank", product.nameEn.isNotBlank())
            assertTrue("Product $id price <= 0", product.priceIqd > 0L)
            assertTrue("Product $id stock <= 0", product.stock > 0L)
        }
    }
}
