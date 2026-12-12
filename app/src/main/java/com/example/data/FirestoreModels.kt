package com.example.data

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerId: String = "",
    val vaultPoints: Long = 500L,
    val unlockedAssetIds: List<String> = emptyList(),
    val adFreePassIds: List<String> = emptyList(),
    val lovedAssetIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ItemStatsDoc(
    @DocumentId val id: String = "",
    val claimCount: Long = 0L,
    val loveCount: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ItemStatsUi(
    val claimCount: Int = 0,
    val loveCount: Int = 0
)

enum class ItemPopularityBadge {
    HOT,
    TRENDING
}

@Keep
@IgnoreExtraProperties
data class DynamicCategoryDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val shortTag: String = "",
    val iconKey: String = "CUSTOM",
    val logoBase64: String? = null,
    val sortOrder: Long = 0L,
    val visibility: String = "public",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DynamicCatalogItemDoc(
    @DocumentId val id: String = "",
    val categoryId: String = "",
    val name: String = "",
    val subtitle: String = "",
    val pointCost: Long = 500L,
    val rarity: String = "EPIC",
    val artworkKey: String = "CUSTOM",
    val evoSubCategory: String? = null,
    val imageBase64: String? = null,
    val primaryColorHex: String = "#00F3FF",
    val secondaryColorHex: String = "#BC13FE",
    val visibility: String = "public",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class VaultCategoryUi(
    val id: String,
    val name: String,
    val shortTag: String,
    val iconKey: String,
    val logoBase64: String? = null,
    val sortOrder: Int = 0,
    val builtInCategory: AssetCategory? = null
)

fun parseHexColorOrDefault(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return runCatching {
        Color(android.graphics.Color.parseColor(hex.trim()))
    }.getOrElse { fallback }
}

fun colorToHex(color: Color): String {
    val a = (color.alpha * 255).toInt().coerceIn(0, 255)
    val r = (color.red * 255).toInt().coerceIn(0, 255)
    val g = (color.green * 255).toInt().coerceIn(0, 255)
    val b = (color.blue * 255).toInt().coerceIn(0, 255)
    return if (a < 255) {
        String.format("#%02X%02X%02X%02X", a, r, g, b)
    } else {
        String.format("#%02X%02X%02X", r, g, b)
    }
}
