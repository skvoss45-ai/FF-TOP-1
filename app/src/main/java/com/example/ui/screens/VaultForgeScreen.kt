package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.EvoSubCategory
import com.example.ui.components.AdMobTestBannerBar
import com.example.ui.components.AdMobTestRewardedDialog
import com.example.ui.components.AdminDashboardDialog
import com.example.ui.components.AdminPinDialog
import com.example.ui.components.GenerationTerminalModal
import com.example.ui.components.InsufficientVpPromptDialog
import com.example.ui.components.LiveClaimsTicker
import com.example.ui.components.MyVaultDialog
import com.example.ui.components.PlayerUidSection
import com.example.ui.components.TopWalletBar
import com.example.ui.components.VaultCatalogSection
import com.example.ui.components.cyberGlassCard
import com.example.ui.components.cyberGridBackground
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GenerationPhase
import com.example.ui.viewmodel.VaultViewModel

@Composable
fun VaultForgeScreen(
    viewModel: VaultViewModel,
    onSignOut: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        viewModel.scrollToSectionEvent.collect { targetIndex ->
            listState.animateScrollToItem(targetIndex)
        }
    }

    val activeCategoryId = state.activeCategoryUi?.id ?: state.selectedCategoryId
    val categoryAssets = state.catalogAssets.filter { asset ->
        if (asset.categoryId != activeCategoryId) {
            false
        } else if (state.isEvoCategorySelected &&
            state.selectedEvoSubCategory != EvoSubCategory.ALL
        ) {
            asset.evoSubCategory == state.selectedEvoSubCategory
        } else {
            true
        }
    }

    Scaffold(
        containerColor = CyberObsidian,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                ConfirmGenerateBar(
                    selectedCount = state.selectedAssetIds.size,
                    totalCost = state.totalSelectedCost,
                    onGenerateClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.startGeneration()
                    }
                )
                AdMobTestBannerBar(
                    onBannerClick = { viewModel.startWatchAdForPoints() }
                )
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .cyberGridBackground()
                .padding(innerPadding)
        ) {
            val gridColumns = if (maxWidth >= 600.dp) 3 else 2

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .windowInsetsPadding(WindowInsets.statusBars),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    item(key = "wallet_and_hero") {
                        TopWalletBar(
                            playerId = state.playerId,
                            vaultPoints = state.vaultPoints,
                            unlockedCount = state.unlockedAssetIds.size,
                            soundEnabled = state.soundEnabled,
                            onToggleSound = { viewModel.toggleSound() },
                            onWatchAdForPoints = { viewModel.startWatchAdForPoints() },
                            onOpenMyVault = { viewModel.openMyVault() },
                            onTitleLogoTapped = { viewModel.onTitleLogoTapped() },
                            onSignOut = onSignOut
                        )
                    }

                    item(key = "live_claims_ticker") {
                        LiveClaimsTicker(claims = state.liveClaims)
                    }

                    item(key = "player_uid_section") {
                        PlayerUidSection(
                            uid = state.playerUid,
                            uidError = state.uidError,
                            isUidValid = state.isUidValid,
                            onUidChanged = { viewModel.onUidChanged(it) }
                        )
                    }

                    item(key = "vault_catalog_section") {
                        VaultCatalogSection(
                            categories = state.categories,
                            selectedCategoryId = activeCategoryId,
                            isEvoCategorySelected = state.isEvoCategorySelected,
                            selectedEvoSubCategory = state.selectedEvoSubCategory,
                            assets = categoryAssets,
                            selectedAssetIds = state.selectedAssetIds,
                            unlockedAssetIds = state.unlockedAssetIds,
                            adFreePassIds = state.adFreePassIds,
                            lovedAssetIds = state.lovedAssetIds,
                            itemStatsMap = state.itemStatsMap,
                            trendingBadgesMap = state.trendingBadgesMap,
                            vaultPoints = state.vaultPoints,
                            columns = gridColumns,
                            onSelectCategory = { viewModel.selectCategory(it) },
                            onSelectEvoSubCategory = { viewModel.selectEvoSubCategory(it) },
                            onToggleAsset = { asset ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.toggleAssetSelection(asset)
                            },
                            onToggleLove = { asset ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.toggleLoveReaction(asset)
                            },
                            onUnlockFreeViaAd = { asset ->
                                viewModel.startWatchAdForFreeItem(asset)
                            }
                        )
                    }

                    item(key = "simulation_disclaimer_footer") {
                        DisclaimerFooterCard()
                    }
                }

                // Floating Neon Warning Banner / Toast
                AnimatedVisibility(
                    visible = state.bannerWarning != null,
                    enter = slideInVertically { -it } + fadeIn(),
                    exit = slideOutVertically { -it } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF280B18))
                            .border(1.5.dp, CyberCrimson, RoundedCornerShape(14.dp))
                            .clickable { viewModel.dismissBannerWarning() }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("floating_warning_toast"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = CyberCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = state.bannerWarning ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    // Secret 5-Tap Admin PIN Prompt
    if (state.showAdminPinPrompt) {
        AdminPinDialog(
            pinError = state.adminPinError,
            onSubmitPin = { viewModel.submitAdminPin(it) },
            onDismiss = { viewModel.closeAdminPinPrompt() }
        )
    }

    // Admin Control Panel (Real-Time Categories & Items CRUD + Photo Picker Uploads)
    if (state.showAdminDashboard) {
        AdminDashboardDialog(
            isAdmin = state.isAdmin,
            hasCloudCatalog = state.hasCloudCatalog,
            isBusy = state.isAdminBusy,
            statusMessage = state.adminStatusMessage,
            categories = state.categories,
            items = state.catalogAssets,
            onSeedDefaultCatalog = { viewModel.seedDefaultCatalog() },
            onSaveCategory = { existingId, name, shortTag, logoBase64, sortOrder ->
                viewModel.saveCategory(existingId, name, shortTag, logoBase64, sortOrder)
            },
            onDeleteCategory = { viewModel.deleteCategory(it) },
            onSaveItem = { existingId, catId, name, subtitle, vpCost, rarity, evoSub, imgBase64, pHex, sHex ->
                viewModel.saveCatalogItem(
                    existingId = existingId,
                    categoryId = catId,
                    name = name,
                    subtitle = subtitle,
                    pointCost = vpCost,
                    rarity = rarity,
                    evoSubCategory = evoSub,
                    imageBase64 = imgBase64,
                    primaryColorHex = pHex,
                    secondaryColorHex = sHex
                )
            },
            onDeleteItem = { viewModel.deleteCatalogItem(it) },
            onDismiss = { viewModel.closeAdminDashboard() }
        )
    }

    // Quick-Action Insufficient VP Modal
    val promptAsset = state.insufficientVpAssetPrompt
    if (promptAsset != null) {
        val neededTotal = state.totalSelectedCost + state.effectiveCostFor(promptAsset)
        InsufficientVpPromptDialog(
            asset = promptAsset,
            currentVp = state.vaultPoints,
            neededVp = neededTotal,
            onWatchAdForPoints = { viewModel.startWatchAdForPoints() },
            onUnlockFreeViaAd = { viewModel.startWatchAdForFreeItem(promptAsset) },
            onDismiss = { viewModel.dismissInsufficientVpPrompt() }
        )
    }

    // My Claimed Vault History Modal
    if (state.showMyVaultModal) {
        val unlockedAssets = state.catalogAssets.filter { state.unlockedAssetIds.contains(it.id) }
        MyVaultDialog(
            playerId = state.playerId,
            unlockedAssets = unlockedAssets,
            onResetDemo = { viewModel.resetDemoProgress() },
            onDismiss = { viewModel.closeMyVault() }
        )
    }

    // Simulated AdMob Test Ad Modal
    val adPurpose = state.activeAdPurpose
    if (adPurpose != null) {
        AdMobTestRewardedDialog(
            purpose = adPurpose,
            countdownSeconds = state.adCountdownSeconds,
            onClose = { viewModel.closeAdModal() }
        )
    }

    // Terminal Generation & Success Modal
    if (state.generationPhase != GenerationPhase.IDLE) {
        GenerationTerminalModal(
            phase = state.generationPhase,
            playerUid = state.playerUid,
            terminalLogs = state.terminalLogs,
            progressPercent = state.generationProgress,
            isGlitchingAt99 = state.isGlitchingAt99,
            generatedItems = state.lastGeneratedItems,
            pointsSpent = state.lastPointsSpent,
            onDone = { viewModel.dismissSuccessModal() }
        )
    }
}

@Composable
private fun ConfirmGenerateBar(
    selectedCount: Int,
    totalCost: Int,
    onGenerateClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xE60B0E18), Color(0xFF090A0F))
                )
            )
            .border(width = 1.dp, color = NeonCyan.copy(alpha = 0.25f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(0.9f)) {
                Text(
                    text = "$selectedCount/2 SELECTED",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan
                )
                Text(
                    text = if (selectedCount == 0) "Pick items" else "Cost: $totalCost VP",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (totalCost == 0 && selectedCount > 0) LegendaryGold else TextPrimary
                )
            }

            Row(
                modifier = Modifier
                    .weight(1.7f)
                    .heightIn(min = 50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(NeonCyan, ElectricPurple)
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onGenerateClick)
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("confirm_generate_button"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = CyberObsidian,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.confirm_generate_cta),
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberObsidian,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DisclaimerFooterCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cyberGlassCard(borderColor = TextMuted.copy(alpha = 0.45f), cornerRadius = 16.dp)
            .padding(16.dp)
            .testTag("disclaimer_footer"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.disclaimer_title),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }
        Text(
            text = stringResource(R.string.disclaimer_body),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
    }
}
