package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AssetCategory
import com.example.data.EvoSubCategory
import com.example.data.VaultCatalog
import com.example.ui.viewmodel.VaultUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches FF TOP`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("FF TOP", appName)
    }

    @Test
    fun `uid validation enforces 8 to 10 numeric digits`() {
        assertFalse(VaultUiState.isValidFreeFireUid(""))
        assertFalse(VaultUiState.isValidFreeFireUid("12345"))
        assertFalse(VaultUiState.isValidFreeFireUid("1234567"))
        assertFalse(VaultUiState.isValidFreeFireUid("12345678901"))
        assertFalse(VaultUiState.isValidFreeFireUid("1234abcd"))
        assertTrue(VaultUiState.isValidFreeFireUid("12345678"))
        assertTrue(VaultUiState.isValidFreeFireUid("123456789"))
        assertTrue(VaultUiState.isValidFreeFireUid("1234567890"))
    }

    @Test
    fun `evo guns database has all 26 skins across exact subcategories`() {
        val evoGuns = VaultCatalog.allAssets.filter { it.category == AssetCategory.EVO_GUNS }
        assertEquals(26, evoGuns.size)
        assertEquals(9, evoGuns.count { it.evoSubCategory == EvoSubCategory.AR })
        assertEquals(7, evoGuns.count { it.evoSubCategory == EvoSubCategory.SMG })
        assertEquals(4, evoGuns.count { it.evoSubCategory == EvoSubCategory.SHOTGUN })
        assertEquals(4, evoGuns.count { it.evoSubCategory == EvoSubCategory.SNIPER_OTHERS })
        assertEquals(2, evoGuns.count { it.evoSubCategory == EvoSubCategory.UPCOMING })
    }

    @Test
    fun `catalog contains all three main categories and stylish handles`() {
        val categories = VaultCatalog.allAssets.map { it.category }.toSet()
        assertTrue(categories.contains(AssetCategory.DRESS_UP_BUNDLES))
        assertTrue(categories.contains(AssetCategory.EVO_GUNS))
        assertTrue(categories.contains(AssetCategory.EMOTES))
        assertTrue(VaultCatalog.realisticGamerHandles.any { it.contains("BadBoy") })
    }

    @Test
    fun `effective cost becomes zero when unlocked or ad pass granted`() {
        val asset = VaultCatalog.allAssets.first()
        val lockedState = VaultUiState()
        assertEquals(asset.pointCost, lockedState.effectiveCostFor(asset))

        val adPassState = VaultUiState(adFreePassIds = setOf(asset.id))
        assertEquals(0, adPassState.effectiveCostFor(asset))

        val unlockedState = VaultUiState(unlockedAssetIds = setOf(asset.id))
        assertEquals(0, unlockedState.effectiveCostFor(asset))
    }

    @Test
    fun `default dynamic categories and hex helpers stay consistent`() {
        val defaultCats = VaultUiState.defaultCategoriesUi()
        assertEquals(3, defaultCats.size)
        assertEquals("EVO_GUNS", defaultCats[1].id)
        assertEquals("2026", VaultUiState.ADMIN_PIN)
    }

    @Test
    fun `item stats default to zero and reflect real-time stats map and loved ids`() {
        val asset = VaultCatalog.allAssets.first()
        val emptyState = VaultUiState()
        assertEquals(0, emptyState.statsFor(asset.id).claimCount)
        assertEquals(0, emptyState.statsFor(asset.id).loveCount)
        assertFalse(emptyState.lovedAssetIds.contains(asset.id))

        val populatedState = VaultUiState(
            lovedAssetIds = setOf(asset.id),
            itemStatsMap = mapOf(
                asset.id to com.example.data.ItemStatsUi(claimCount = 4, loveCount = 7)
            )
        )
        assertEquals(4, populatedState.statsFor(asset.id).claimCount)
        assertEquals(7, populatedState.statsFor(asset.id).loveCount)
        assertTrue(populatedState.lovedAssetIds.contains(asset.id))
    }

    @Test
    fun `trending badges assign HOT to top item and TRENDING to runners-up only with real stats`() {
        val assets = VaultCatalog.allAssets.take(6)
        assertTrue(VaultUiState.computeTrendingBadges(assets, emptyMap()).isEmpty())

        val stats = mapOf(
            assets[0].id to com.example.data.ItemStatsUi(claimCount = 1, loveCount = 1), // score 5
            assets[1].id to com.example.data.ItemStatsUi(claimCount = 5, loveCount = 2), // score 19 -> HOT
            assets[2].id to com.example.data.ItemStatsUi(claimCount = 3, loveCount = 1), // score 11 -> TRENDING
            assets[3].id to com.example.data.ItemStatsUi(claimCount = 0, loveCount = 4), // score 8  -> TRENDING
            assets[4].id to com.example.data.ItemStatsUi(claimCount = 1, loveCount = 2), // score 7  -> TRENDING
            assets[5].id to com.example.data.ItemStatsUi(claimCount = 0, loveCount = 0)  // score 0  -> none
        )
        val badges = VaultUiState.computeTrendingBadges(assets, stats)
        assertEquals(com.example.data.ItemPopularityBadge.HOT, badges[assets[1].id])
        assertEquals(com.example.data.ItemPopularityBadge.TRENDING, badges[assets[2].id])
        assertEquals(com.example.data.ItemPopularityBadge.TRENDING, badges[assets[3].id])
        assertEquals(com.example.data.ItemPopularityBadge.TRENDING, badges[assets[4].id])
        assertFalse(badges.containsKey(assets[0].id))
        assertFalse(badges.containsKey(assets[5].id))
    }

    @Test
    fun `crop specs enforce distinct menu logo 1x1 and item art 16x10 standard sizes`() = kotlinx.coroutines.runBlocking {
        assertEquals(1f, com.example.data.CropSpec.CATEGORY_MENU_LOGO.aspectRatio, 0.001f)
        assertEquals(192, com.example.data.CropSpec.CATEGORY_MENU_LOGO.outputWidth)
        assertEquals(192, com.example.data.CropSpec.CATEGORY_MENU_LOGO.outputHeight)

        assertEquals(1.6f, com.example.data.CropSpec.CATALOG_ITEM_ART.aspectRatio, 0.001f)
        assertEquals(320, com.example.data.CropSpec.CATALOG_ITEM_ART.outputWidth)
        assertEquals(200, com.example.data.CropSpec.CATALOG_ITEM_ART.outputHeight)

        // Verify geometry clamping keeps cropped area inside source image bounds
        val geom = com.example.data.ImageEncodingUtils.computeCropGeometry(
            bitmapWidth = 800,
            bitmapHeight = 600,
            viewportWidth = 400f,
            viewportHeight = 300f,
            aspectRatio = com.example.data.CropSpec.CATALOG_ITEM_ART.aspectRatio,
            scale = 2f,
            rawOffset = androidx.compose.ui.geometry.Offset(9999f, -9999f)
        )
        assertEquals(1.6f, geom.cropWidth / geom.cropHeight, 0.01f)
        assertTrue(geom.srcLeft >= 0f)
        assertTrue(geom.srcTop >= 0f)
        assertTrue(geom.srcLeft + geom.srcWidth <= 800.5f)
        assertTrue(geom.srcTop + geom.srcHeight <= 600.5f)

        // Verify cropBitmapToBase64 outputs exact standard dimensions
        val srcBitmap = android.graphics.Bitmap.createBitmap(640, 480, android.graphics.Bitmap.Config.ARGB_8888)
        val menuB64 = com.example.data.ImageEncodingUtils.cropBitmapToBase64(
            sourceBitmap = srcBitmap,
            spec = com.example.data.CropSpec.CATEGORY_MENU_LOGO,
            viewportWidth = 400f,
            viewportHeight = 300f,
            scale = 1.5f,
            offset = androidx.compose.ui.geometry.Offset.Zero
        )
        val decodedMenu = com.example.data.ImageEncodingUtils.decodeBase64ToImageBitmap(menuB64)
        assertEquals(192, decodedMenu?.width)
        assertEquals(192, decodedMenu?.height)

        val itemB64 = com.example.data.ImageEncodingUtils.cropBitmapToBase64(
            sourceBitmap = srcBitmap,
            spec = com.example.data.CropSpec.CATALOG_ITEM_ART,
            viewportWidth = 400f,
            viewportHeight = 300f,
            scale = 1.5f,
            offset = androidx.compose.ui.geometry.Offset.Zero
        )
        val decodedItem = com.example.data.ImageEncodingUtils.decodeBase64ToImageBitmap(itemB64)
        assertEquals(320, decodedItem?.width)
        assertEquals(200, decodedItem?.height)
        srcBitmap.recycle()
    }
}
