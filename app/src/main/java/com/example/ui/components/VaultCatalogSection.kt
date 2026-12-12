package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AssetCategory
import com.example.data.EvoSubCategory
import com.example.data.ImageEncodingUtils
import com.example.data.ItemPopularityBadge
import com.example.data.ItemStatsUi
import com.example.data.VaultAsset
import com.example.data.VaultCategoryUi
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun VaultCatalogSection(
    categories: List<VaultCategoryUi>,
    selectedCategoryId: String,
    isEvoCategorySelected: Boolean,
    selectedEvoSubCategory: EvoSubCategory,
    assets: List<VaultAsset>,
    selectedAssetIds: List<String>,
    unlockedAssetIds: Set<String>,
    adFreePassIds: Set<String>,
    lovedAssetIds: Set<String>,
    itemStatsMap: Map<String, ItemStatsUi>,
    trendingBadgesMap: Map<String, ItemPopularityBadge>,
    vaultPoints: Int,
    columns: Int,
    onSelectCategory: (String) -> Unit,
    onSelectEvoSubCategory: (EvoSubCategory) -> Unit,
    onToggleAsset: (VaultAsset) -> Unit,
    onToggleLove: (VaultAsset) -> Unit,
    onUnlockFreeViaAd: (VaultAsset) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Header + Selection Quota Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ARMORY VAULT",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = "SELECTED: ${selectedAssetIds.size}/2",
                style = MaterialTheme.typography.labelMedium,
                color = if (selectedAssetIds.size == 2) LegendaryGold else NeonCyan,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(
                        1.dp,
                        (if (selectedAssetIds.size == 2) LegendaryGold else NeonCyan).copy(alpha = 0.45f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("selection_quota_badge")
            )
        }

        // Dynamic Category Tabs (supports custom uploaded logos & >3 scrollable categories)
        val useScrollableRow = categories.size > 3
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (useScrollableRow) Modifier.horizontalScroll(rememberScrollState()) else Modifier),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categories.forEach { category ->
                val active = category.id == selectedCategoryId
                val tabColor by animateColorAsState(
                    targetValue = if (active) NeonCyan else Color(0xFF14192A),
                    animationSpec = tween(220),
                    label = "tab_bg"
                )
                val icon = when (category.builtInCategory) {
                    AssetCategory.DRESS_UP_BUNDLES -> Icons.Filled.Checkroom
                    AssetCategory.EVO_GUNS -> Icons.Filled.Whatshot
                    AssetCategory.EMOTES -> Icons.Filled.EmojiEmotions
                    null -> Icons.Filled.Category
                }
                val customLogoBitmap = remember(category.logoBase64) {
                    ImageEncodingUtils.decodeBase64ToImageBitmap(category.logoBase64)
                }

                Column(
                    modifier = Modifier
                        .then(if (useScrollableRow) Modifier.widthIn(min = 104.dp) else Modifier.weight(1f))
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (active) {
                                Brush.verticalGradient(
                                    listOf(NeonCyan.copy(alpha = 0.24f), ElectricPurple.copy(alpha = 0.20f))
                                )
                            } else {
                                Brush.verticalGradient(listOf(tabColor, Color(0xFF0E1220)))
                            }
                        )
                        .border(
                            width = if (active) 1.5.dp else 1.dp,
                            color = if (active) NeonCyan else Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectCategory(category.id) }
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag("category_tab_${category.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (customLogoBitmap != null) {
                        Image(
                            bitmap = customLogoBitmap,
                            contentDescription = category.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                    } else {
                        Icon(
                            imageVector = icon,
                            contentDescription = category.name,
                            tint = if (active) NeonCyan else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = category.shortTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) TextPrimary else TextSecondary,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Evo Guns Filter Sub-Tabs: All (26), AR, SMG, Shotgun, Sniper & Others, Upcoming
        if (isEvoCategorySelected) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EvoSubCategory.entries.forEach { sub ->
                    val isSubActive = sub == selectedEvoSubCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSubActive) {
                                    Brush.horizontalGradient(
                                        listOf(NeonCyan.copy(alpha = 0.26f), ElectricPurple.copy(alpha = 0.24f))
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF131829), Color(0xFF0E1220))
                                    )
                                }
                            )
                            .border(
                                width = if (isSubActive) 1.3.dp else 1.dp,
                                color = if (isSubActive) NeonCyan else Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectEvoSubCategory(sub) }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("evo_subtab_${sub.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = sub.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSubActive) NeonCyan else TextSecondary,
                            fontWeight = if (isSubActive) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Empty State for newly created Admin categories with 0 items so far
        if (assets.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .cyberGlassCard(borderColor = ElectricPurple.copy(alpha = 0.45f), cornerRadius = 16.dp)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No items in this category yet. Admin can add items anytime!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        } else {
            // Uniform-Height Responsive Grid of Shimmering Asset Cards
            val rows = assets.chunked(columns.coerceAtLeast(1))
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        rowItems.forEachIndexed { index, asset ->
                            val isSelected = selectedAssetIds.contains(asset.id)
                            val isUnlocked = unlockedAssetIds.contains(asset.id)
                            val hasAdPass = adFreePassIds.contains(asset.id)
                            val isLoved = lovedAssetIds.contains(asset.id)
                            val stats = itemStatsMap[asset.id] ?: ItemStatsUi()
                            val popularityBadge = trendingBadgesMap[asset.id]
                            val effectiveCost = if (isUnlocked || hasAdPass) 0 else asset.pointCost
                            val needsPoints = !isUnlocked && !hasAdPass && effectiveCost > vaultPoints

                            VaultAssetCard(
                                asset = asset,
                                isSelected = isSelected,
                                isUnlocked = isUnlocked,
                                hasAdPass = hasAdPass,
                                isLoved = isLoved,
                                popularityBadge = popularityBadge,
                                claimCount = stats.claimCount,
                                loveCount = stats.loveCount,
                                effectiveCost = effectiveCost,
                                needsPoints = needsPoints,
                                shimmerOffset = (index % 3) * 0.28f,
                                onCardClick = { onToggleAsset(asset) },
                                onToggleLove = { onToggleLove(asset) },
                                onUnlockFreeViaAd = { onUnlockFreeViaAd(asset) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultAssetCard(
    asset: VaultAsset,
    isSelected: Boolean,
    isUnlocked: Boolean,
    hasAdPass: Boolean,
    isLoved: Boolean,
    popularityBadge: ItemPopularityBadge?,
    claimCount: Int,
    loveCount: Int,
    effectiveCost: Int,
    needsPoints: Boolean,
    shimmerOffset: Float,
    onCardClick: () -> Unit,
    onToggleLove: () -> Unit,
    onUnlockFreeViaAd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColor = asset.primaryThemeColor
    val borderColor = when {
        isSelected -> CyberGreen
        hasAdPass -> LegendaryGold
        else -> themeColor.copy(alpha = 0.72f)
    }

    Column(
        modifier = modifier
            .cyberGlassCard(
                borderColor = borderColor,
                cornerRadius = 18.dp,
                borderWidth = if (isSelected) 2.dp else 1.2.dp
            )
            .diagonalShimmer(accentColor = themeColor, delayOffsetFraction = shimmerOffset)
            .clickable(onClick = onCardClick)
            .padding(12.dp)
            .testTag("asset_card_${asset.id}"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            // Rarity Badge + Selection Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = asset.rarity.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberObsidian,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(asset.rarity.primaryColor, asset.rarity.secondaryColor)
                            )
                        )
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                )

                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) CyberGreen else Color.White.copy(alpha = 0.08f))
                        .border(
                            1.dp,
                            if (isSelected) CyberGreen else Color.White.copy(alpha = 0.25f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = CyberObsidian,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // High-Contrast Custom SVG/Canvas Item Graphic or Admin-uploaded Gallery Artwork + HOT/TRENDING Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
            ) {
                ItemArtworkBox(
                    artwork = asset.artwork,
                    primaryColor = asset.primaryThemeColor,
                    secondaryColor = asset.secondaryThemeColor,
                    imageBase64 = asset.imageBase64,
                    contentDesc = asset.name,
                    modifier = Modifier.matchParentSize()
                )

                if (popularityBadge != null) {
                    val isHot = popularityBadge == ItemPopularityBadge.HOT
                    val badgeGradient = if (isHot) {
                        Brush.horizontalGradient(listOf(CyberCrimson, Color(0xFFFF8A00)))
                    } else {
                        Brush.horizontalGradient(listOf(NeonCyan, ElectricPurple))
                    }
                    val badgeTint = if (isHot) Color(0xFFFF9E3D) else NeonCyan
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xE60B0F1D))
                            .border(1.2.dp, badgeGradient, RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                            .testTag(
                                if (isHot) "hot_badge_${asset.id}" else "trending_badge_${asset.id}"
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (isHot) Icons.Filled.Whatshot else Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = if (isHot) {
                                stringResource(R.string.badge_hot)
                            } else {
                                stringResource(R.string.badge_trending)
                            },
                            tint = badgeTint,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = if (isHot) {
                                stringResource(R.string.badge_hot)
                            } else {
                                stringResource(R.string.badge_trending)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeTint,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Item Title & Subtitle (e.g., AR • Max Lv.7)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = asset.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = asset.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = themeColor.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            modifier = Modifier.padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Live Community Stats: Claimed Count + Interactive Love React Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, NeonCyan.copy(alpha = 0.22f), RoundedCornerShape(9.dp))
                        .padding(horizontal = 7.dp, vertical = 6.dp)
                        .testTag("claim_count_badge_${asset.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Group,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = stringResource(R.string.item_claimed_count, formatCompactCount(claimCount)),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(onClick = onToggleLove)
                        .minimumInteractiveComponentSize()
                        .testTag("love_react_${asset.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (isLoved) CyberCrimson.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.06f)
                            )
                            .border(
                                1.dp,
                                if (isLoved) CyberCrimson.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.16f),
                                RoundedCornerShape(9.dp)
                            )
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isLoved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isLoved) {
                                stringResource(R.string.love_react_remove_desc, asset.name)
                            } else {
                                stringResource(R.string.love_react_add_desc, asset.name)
                            },
                            tint = if (isLoved) CyberCrimson else TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = formatCompactCount(loveCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLoved) Color(0xFFFF8AA6) else TextSecondary,
                            fontWeight = if (isLoved) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            // Vault Point Cost Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        when {
                            isUnlocked -> CyberGreen.copy(alpha = 0.14f)
                            hasAdPass -> LegendaryGold.copy(alpha = 0.16f)
                            else -> Color.White.copy(alpha = 0.06f)
                        }
                    )
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Diamond,
                        contentDescription = null,
                        tint = if (isUnlocked) CyberGreen else LegendaryGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = when {
                            isUnlocked -> "UNLOCKED"
                            hasAdPass -> "AD PASS • 0 VP"
                            else -> "$effectiveCost VP"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = when {
                            isUnlocked -> CyberGreen
                            hasAdPass -> LegendaryGold
                            needsPoints -> Color(0xFFFF8CA8)
                            else -> LegendaryGold
                        }
                    )
                }
            }

            // Bottom Action / Status Footer (keeps all cards in a row identical in height)
            if (!isUnlocked && !hasAdPass) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ElectricPurple.copy(alpha = 0.28f),
                                    NeonCyan.copy(alpha = 0.20f)
                                )
                            )
                        )
                        .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onUnlockFreeViaAd)
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 8.dp, vertical = 7.dp)
                        .testTag("unlock_free_ad_${asset.id}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayCircleOutline,
                        contentDescription = stringResource(R.string.unlock_free_via_ad),
                        tint = NeonCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.unlock_free_via_ad),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberGreen.copy(alpha = 0.10f))
                        .border(1.dp, CyberGreen.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = CyberGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isUnlocked) "IN VAULT • RE-SEND" else "FREE PASS READY",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun formatCompactCount(count: Int): String {
    val safe = count.coerceAtLeast(0)
    return when {
        safe >= 1_000_000 -> String.format(java.util.Locale.US, "%.1fM", safe / 1_000_000f).replace(".0M", "M")
        safe >= 1_000 -> String.format(java.util.Locale.US, "%.1fK", safe / 1_000f).replace(".0K", "K")
        else -> safe.toString()
    }
}
