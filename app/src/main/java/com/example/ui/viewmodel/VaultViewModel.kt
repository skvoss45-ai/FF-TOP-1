package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.CyberSoundEngine
import com.example.data.AdRewardPurpose
import com.example.data.AssetArtworkType
import com.example.data.AssetCategory
import com.example.data.DynamicCatalogItemDoc
import com.example.data.DynamicCategoryDoc
import com.example.data.EvoSubCategory
import com.example.data.ItemPopularityBadge
import com.example.data.ItemStatsUi
import com.example.data.LiveClaimEntry
import com.example.data.LogSeverity
import com.example.data.RarityTier
import com.example.data.TerminalLogLine
import com.example.data.UserProfileDoc
import com.example.data.VaultAsset
import com.example.data.VaultCatalog
import com.example.data.VaultCategoryUi
import com.example.data.VaultCloudRepository
import com.example.data.VaultPreferencesRepository
import com.example.data.parseHexColorOrDefault
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class GenerationPhase {
    IDLE,
    PROCESSING,
    SUCCESS
}

data class VaultUiState(
    val playerId: String = "VF-INIT",
    val vaultPoints: Int = VaultPreferencesRepository.INITIAL_VAULT_POINTS,
    val unlockedAssetIds: Set<String> = emptySet(),
    val adFreePassIds: Set<String> = emptySet(),
    val lovedAssetIds: Set<String> = emptySet(),
    val itemStatsMap: Map<String, ItemStatsUi> = emptyMap(),
    val trendingBadgesMap: Map<String, ItemPopularityBadge> = emptyMap(),
    val soundEnabled: Boolean = true,
    val categories: List<VaultCategoryUi> = defaultCategoriesUi(),
    val catalogAssets: List<VaultAsset> = VaultCatalog.allAssets,
    val hasCloudCatalog: Boolean = false,
    val selectedCategoryId: String = AssetCategory.EVO_GUNS.name,
    val selectedEvoSubCategory: EvoSubCategory = EvoSubCategory.ALL,
    val selectedAssetIds: List<String> = emptyList(),
    val playerUid: String = "",
    val uidError: String? = null,
    val bannerWarning: String? = null,
    val liveClaims: List<LiveClaimEntry> = emptyList(),
    val activeAdPurpose: AdRewardPurpose? = null,
    val adCountdownSeconds: Int = 5,
    val insufficientVpAssetPrompt: VaultAsset? = null,
    val showMyVaultModal: Boolean = false,
    val generationPhase: GenerationPhase = GenerationPhase.IDLE,
    val terminalLogs: List<TerminalLogLine> = emptyList(),
    val generationProgress: Int = 0,
    val isGlitchingAt99: Boolean = false,
    val lastGeneratedItems: List<VaultAsset> = emptyList(),
    val lastPointsSpent: Int = 0,
    // Admin & Secret Access state
    val isAdmin: Boolean = false,
    val showAdminPinPrompt: Boolean = false,
    val adminPinError: String? = null,
    val showAdminDashboard: Boolean = false,
    val isAdminBusy: Boolean = false,
    val adminStatusMessage: String? = null
) {
    val activeCategoryUi: VaultCategoryUi?
        get() = categories.find { it.id == selectedCategoryId } ?: categories.firstOrNull()

    val isEvoCategorySelected: Boolean
        get() {
            val active = activeCategoryUi ?: return false
            return active.id == AssetCategory.EVO_GUNS.name ||
                active.builtInCategory == AssetCategory.EVO_GUNS
        }

    val selectedAssets: List<VaultAsset>
        get() = selectedAssetIds.mapNotNull { id -> catalogAssets.find { it.id == id } }

    fun effectiveCostFor(asset: VaultAsset): Int {
        return if (unlockedAssetIds.contains(asset.id) || adFreePassIds.contains(asset.id)) {
            0
        } else {
            asset.pointCost
        }
    }

    fun statsFor(assetId: String): ItemStatsUi = itemStatsMap[assetId] ?: ItemStatsUi()

    fun badgeFor(assetId: String): ItemPopularityBadge? = trendingBadgesMap[assetId]

    val totalSelectedCost: Int
        get() = selectedAssets.sumOf { effectiveCostFor(it) }

    val isUidValid: Boolean
        get() = isValidFreeFireUid(playerUid)

    companion object {
        const val MAX_SESSION_SELECTION = 2
        const val AD_REWARD_VP = 250
        const val ADMIN_PIN = "2026"

        fun isValidFreeFireUid(uid: String): Boolean {
            return uid.length in 8..10 && uid.all { it.isDigit() }
        }

        fun defaultCategoriesUi(): List<VaultCategoryUi> {
            return AssetCategory.entries.mapIndexed { index, cat ->
                VaultCategoryUi(
                    id = cat.name,
                    name = cat.label,
                    shortTag = cat.shortTag,
                    iconKey = cat.name,
                    sortOrder = index,
                    builtInCategory = cat
                )
            }
        }

        fun computeTrendingBadges(
            catalogAssets: List<VaultAsset>,
            itemStatsMap: Map<String, ItemStatsUi>
        ): Map<String, ItemPopularityBadge> {
            if (catalogAssets.isEmpty() || itemStatsMap.isEmpty()) return emptyMap()

            val ranked = catalogAssets.mapNotNull { asset ->
                val stats = itemStatsMap[asset.id] ?: return@mapNotNull null
                val score = (stats.claimCount.toLong() * 3L) + (stats.loveCount.toLong() * 2L)
                if (score <= 0L) null else Triple(asset.id, score, stats)
            }.sortedWith(
                compareByDescending<Triple<String, Long, ItemStatsUi>> { it.second }
                    .thenByDescending { it.third.claimCount }
                    .thenByDescending { it.third.loveCount }
                    .thenBy { it.first }
            )

            if (ranked.isEmpty()) return emptyMap()

            val result = mutableMapOf<String, ItemPopularityBadge>()
            ranked.take(4).forEachIndexed { index, (assetId, _, _) ->
                result[assetId] = if (index == 0) ItemPopularityBadge.HOT else ItemPopularityBadge.TRENDING
            }
            return result
        }
    }
}

private data class LocalVaultState(
    val selectedCategoryId: String = AssetCategory.EVO_GUNS.name,
    val selectedEvoSubCategory: EvoSubCategory = EvoSubCategory.ALL,
    val selectedAssetIds: List<String> = emptyList(),
    val playerUid: String = "",
    val uidError: String? = null,
    val bannerWarning: String? = null,
    val liveClaims: List<LiveClaimEntry> = emptyList(),
    val activeAdPurpose: AdRewardPurpose? = null,
    val adCountdownSeconds: Int = 5,
    val insufficientVpAssetPrompt: VaultAsset? = null,
    val showMyVaultModal: Boolean = false,
    val generationPhase: GenerationPhase = GenerationPhase.IDLE,
    val terminalLogs: List<TerminalLogLine> = emptyList(),
    val generationProgress: Int = 0,
    val isGlitchingAt99: Boolean = false,
    val lastGeneratedItems: List<VaultAsset> = emptyList(),
    val lastPointsSpent: Int = 0,
    val showAdminPinPrompt: Boolean = false,
    val adminPinError: String? = null,
    val showAdminDashboard: Boolean = false,
    val isAdminBusy: Boolean = false,
    val adminStatusMessage: String? = null
)

private data class CloudCatalogSnapshot(
    val categories: List<VaultCategoryUi>,
    val items: List<VaultAsset>,
    val hasCloudData: Boolean
)

class VaultViewModel(
    private val cloudRepository: VaultCloudRepository,
    private val prefsRepository: VaultPreferencesRepository,
    private val currentUserId: String
) : ViewModel() {

    val soundEngine = CyberSoundEngine()

    private val _localState = MutableStateFlow(
        LocalVaultState(liveClaims = createInitialClaims())
    )

    private val _scrollToSectionEvent = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val scrollToSectionEvent: SharedFlow<Int> = _scrollToSectionEvent.asSharedFlow()

    private var warningClearJob: Job? = null
    private var adTimerJob: Job? = null
    private var generationJob: Job? = null
    private var nextClaimId = 100L
    private var consecutiveTapCount = 0
    private var lastTapTimestampMs = 0L
    private val inFlightLoveIds = mutableSetOf<String>()

    private val userProfileFlow = cloudRepository.observeUserProfile(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(null)
        }

    private val cloudCategoriesFlow = cloudRepository.observePublicCategories()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptyList())
        }

    private val cloudItemsFlow = cloudRepository.observePublicCatalogItems()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptyList())
        }

    private val cloudCatalogFlow = combine(cloudCategoriesFlow, cloudItemsFlow) { catDocs, itemDocs ->
        if (catDocs.isEmpty()) {
            CloudCatalogSnapshot(
                categories = VaultUiState.defaultCategoriesUi(),
                items = VaultCatalog.allAssets,
                hasCloudData = false
            )
        } else {
            val mappedCats = catDocs.map { it.toCategoryUi() }
            val mappedItems = itemDocs.map { it.toVaultAsset() }
            CloudCatalogSnapshot(
                categories = mappedCats,
                items = mappedItems,
                hasCloudData = true
            )
        }
    }

    private val isAdminFlow = cloudRepository.observeIsAdmin(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(false)
        }

    private val itemStatsFlow = cloudRepository.observeItemStats()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptyMap())
        }

    private val soundEnabledFlow = prefsRepository.userProfileFlow
        .map { it.soundEnabled }
        .catch { emit(true) }

    val uiState: StateFlow<VaultUiState> = combine(
        combine(userProfileFlow, cloudCatalogFlow, isAdminFlow) { profile, catalog, isAdmin ->
            Triple(profile, catalog, isAdmin)
        },
        itemStatsFlow,
        soundEnabledFlow,
        _localState
    ) { (profile, catalog, isAdmin), itemStatsMap, soundEnabled, local ->
        soundEngine.isEnabled = soundEnabled
        val resolvedCategoryId = if (catalog.categories.any { it.id == local.selectedCategoryId }) {
            local.selectedCategoryId
        } else {
            catalog.categories.firstOrNull()?.id ?: AssetCategory.EVO_GUNS.name
        }

        val validSelectedIds = local.selectedAssetIds.filter { id ->
            catalog.items.any { it.id == id }
        }

        VaultUiState(
            playerId = profile?.playerId?.ifBlank { "VF-SYNC" } ?: "VF-SYNC",
            vaultPoints = (profile?.vaultPoints ?: VaultPreferencesRepository.INITIAL_VAULT_POINTS.toLong()).toInt(),
            unlockedAssetIds = profile?.unlockedAssetIds?.toSet() ?: emptySet(),
            adFreePassIds = profile?.adFreePassIds?.toSet() ?: emptySet(),
            lovedAssetIds = profile?.lovedAssetIds?.toSet() ?: emptySet(),
            itemStatsMap = itemStatsMap,
            trendingBadgesMap = VaultUiState.computeTrendingBadges(catalog.items, itemStatsMap),
            soundEnabled = soundEnabled,
            categories = catalog.categories,
            catalogAssets = catalog.items,
            hasCloudCatalog = catalog.hasCloudData,
            selectedCategoryId = resolvedCategoryId,
            selectedEvoSubCategory = local.selectedEvoSubCategory,
            selectedAssetIds = validSelectedIds,
            playerUid = local.playerUid,
            uidError = local.uidError,
            bannerWarning = local.bannerWarning,
            liveClaims = local.liveClaims,
            activeAdPurpose = local.activeAdPurpose,
            adCountdownSeconds = local.adCountdownSeconds,
            insufficientVpAssetPrompt = local.insufficientVpAssetPrompt,
            showMyVaultModal = local.showMyVaultModal,
            generationPhase = local.generationPhase,
            terminalLogs = local.terminalLogs,
            generationProgress = local.generationProgress,
            isGlitchingAt99 = local.isGlitchingAt99,
            lastGeneratedItems = local.lastGeneratedItems,
            lastPointsSpent = local.lastPointsSpent,
            isAdmin = isAdmin,
            showAdminPinPrompt = local.showAdminPinPrompt,
            adminPinError = local.adminPinError,
            showAdminDashboard = local.showAdminDashboard,
            isAdminBusy = local.isAdminBusy,
            adminStatusMessage = local.adminStatusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = VaultUiState(liveClaims = createInitialClaims())
    )

    init {
        viewModelScope.launch {
            cloudRepository.ensureUserProfile(currentUserId)
        }
        startLiveClaimsTicker()
    }

    fun toggleSound() {
        val next = !uiState.value.soundEnabled
        soundEngine.isEnabled = next
        if (next) soundEngine.playClick()
        viewModelScope.launch {
            prefsRepository.setSoundEnabled(next)
        }
    }

    fun selectCategory(categoryId: String) {
        soundEngine.playClick()
        _localState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun selectEvoSubCategory(subCategory: EvoSubCategory) {
        soundEngine.playClick()
        _localState.update { it.copy(selectedEvoSubCategory = subCategory) }
    }

    fun onUidChanged(rawInput: String) {
        val digitsOnly = rawInput.filter { it.isDigit() }.take(10)
        _localState.update { state ->
            val clearError = if (VaultUiState.isValidFreeFireUid(digitsOnly)) null else state.uidError
            state.copy(playerUid = digitsOnly, uidError = clearError)
        }
    }

    fun toggleAssetSelection(asset: VaultAsset) {
        val current = uiState.value
        val alreadySelected = current.selectedAssetIds.contains(asset.id)

        if (alreadySelected) {
            soundEngine.playDeselect()
            _localState.update {
                it.copy(
                    selectedAssetIds = it.selectedAssetIds - asset.id,
                    bannerWarning = null
                )
            }
            return
        }

        if (current.selectedAssetIds.size >= VaultUiState.MAX_SESSION_SELECTION) {
            soundEngine.playError()
            showWarning("Maximum 2 items allowed per session!")
            return
        }

        val projectedCost = current.totalSelectedCost + current.effectiveCostFor(asset)
        if (projectedCost > current.vaultPoints) {
            soundEngine.playError()
            _localState.update {
                it.copy(
                    insufficientVpAssetPrompt = asset,
                    bannerWarning = null
                )
            }
            return
        }

        soundEngine.playSelect()
        _localState.update {
            it.copy(
                selectedAssetIds = it.selectedAssetIds + asset.id,
                bannerWarning = null
            )
        }
    }

    fun toggleLoveReaction(asset: VaultAsset) {
        if (!inFlightLoveIds.add(asset.id)) return
        val currentlyLoved = uiState.value.lovedAssetIds.contains(asset.id)
        if (currentlyLoved) soundEngine.playDeselect() else soundEngine.playSelect()

        viewModelScope.launch {
            try {
                val result = cloudRepository.toggleLoveReaction(currentUserId, asset.id)
                if (result.isFailure) {
                    soundEngine.playError()
                    showWarning("Could not sync Love reaction. Check connection and try again.")
                }
            } finally {
                inFlightLoveIds.remove(asset.id)
            }
        }
    }

    fun dismissInsufficientVpPrompt() {
        soundEngine.playClick()
        _localState.update { it.copy(insufficientVpAssetPrompt = null) }
    }

    fun openMyVault() {
        soundEngine.playClick()
        _localState.update { it.copy(showMyVaultModal = true) }
    }

    fun closeMyVault() {
        soundEngine.playClick()
        _localState.update { it.copy(showMyVaultModal = false) }
    }

    fun resetDemoProgress() {
        soundEngine.playDeselect()
        viewModelScope.launch {
            val result = cloudRepository.resetDemoProgress(currentUserId)
            if (result.isSuccess) {
                _localState.update {
                    it.copy(
                        selectedAssetIds = emptyList(),
                        showMyVaultModal = false,
                        bannerWarning = "Vault reset to 500 VP starter balance."
                    )
                }
            } else {
                showWarning("Failed to reset wallet. Please check your connection.")
            }
        }
    }

    // ============================================================
    // SECRET 5-TAP ADMIN ACCESS & DASHBOARD CRUD
    // ============================================================

    fun onTitleLogoTapped() {
        val now = System.currentTimeMillis()
        if (now - lastTapTimestampMs > 1800L) {
            consecutiveTapCount = 1
        } else {
            consecutiveTapCount += 1
        }
        lastTapTimestampMs = now

        if (consecutiveTapCount >= 5) {
            consecutiveTapCount = 0
            soundEngine.playReward()
            _localState.update {
                it.copy(
                    showAdminPinPrompt = true,
                    adminPinError = null
                )
            }
        } else {
            soundEngine.playClick()
        }
    }

    fun submitAdminPin(pin: String) {
        if (pin.trim() == VaultUiState.ADMIN_PIN) {
            soundEngine.playTriumph()
            _localState.update {
                it.copy(
                    showAdminPinPrompt = false,
                    adminPinError = null,
                    showAdminDashboard = true,
                    adminStatusMessage = null
                )
            }
        } else {
            soundEngine.playError()
            _localState.update {
                it.copy(adminPinError = "Incorrect Admin PIN. Try again.")
            }
        }
    }

    fun closeAdminPinPrompt() {
        soundEngine.playClick()
        _localState.update { it.copy(showAdminPinPrompt = false, adminPinError = null) }
    }

    fun closeAdminDashboard() {
        soundEngine.playClick()
        _localState.update { it.copy(showAdminDashboard = false, adminStatusMessage = null) }
    }

    fun seedDefaultCatalog() {
        viewModelScope.launch {
            _localState.update { it.copy(isAdminBusy = true, adminStatusMessage = "Syncing 38 items to cloud...") }
            val result = cloudRepository.seedDefaultCatalogToFirestore()
            _localState.update {
                it.copy(
                    isAdminBusy = false,
                    adminStatusMessage = if (result.isSuccess) {
                        "Default 3 categories & 38 items synced to Firestore!"
                    } else {
                        result.exceptionOrNull()?.localizedMessage ?: "Admin permission required to sync."
                    }
                )
            }
        }
    }

    fun saveCategory(
        existingId: String?,
        name: String,
        shortTag: String,
        logoBase64: String?,
        sortOrder: Int
    ) {
        viewModelScope.launch {
            _localState.update { it.copy(isAdminBusy = true, adminStatusMessage = "Saving category...") }
            val iconKey = existingId ?: "CUSTOM"
            val result = cloudRepository.saveCategory(
                existingId = existingId,
                name = name,
                shortTag = shortTag,
                iconKey = iconKey,
                logoBase64 = logoBase64,
                sortOrder = sortOrder
            )
            _localState.update {
                it.copy(
                    isAdminBusy = false,
                    adminStatusMessage = if (result.isSuccess) {
                        soundEngine.playReward()
                        "Category saved & synced in real time!"
                    } else {
                        soundEngine.playError()
                        result.exceptionOrNull()?.localizedMessage ?: "Failed to save category."
                    }
                )
            }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            _localState.update { it.copy(isAdminBusy = true, adminStatusMessage = "Deleting category...") }
            val result = cloudRepository.deleteCategory(categoryId)
            _localState.update {
                it.copy(
                    isAdminBusy = false,
                    adminStatusMessage = if (result.isSuccess) {
                        soundEngine.playDeselect()
                        "Category deleted from cloud."
                    } else {
                        soundEngine.playError()
                        result.exceptionOrNull()?.localizedMessage ?: "Failed to delete category."
                    }
                )
            }
        }
    }

    fun saveCatalogItem(
        existingId: String?,
        categoryId: String,
        name: String,
        subtitle: String,
        pointCost: Int,
        rarity: RarityTier,
        evoSubCategory: EvoSubCategory?,
        imageBase64: String?,
        primaryColorHex: String,
        secondaryColorHex: String
    ) {
        viewModelScope.launch {
            _localState.update { it.copy(isAdminBusy = true, adminStatusMessage = "Saving item...") }
            val existingArtwork = uiState.value.catalogAssets.find { it.id == existingId }?.artwork?.name
                ?: AssetArtworkType.AK47_BLUE_FLAME_DRACO.name
            val result = cloudRepository.saveCatalogItem(
                existingId = existingId,
                categoryId = categoryId,
                name = name,
                subtitle = subtitle,
                pointCost = pointCost,
                rarity = rarity,
                artworkKey = existingArtwork,
                evoSubCategory = evoSubCategory,
                imageBase64 = imageBase64,
                primaryColorHex = primaryColorHex,
                secondaryColorHex = secondaryColorHex
            )
            _localState.update {
                it.copy(
                    isAdminBusy = false,
                    adminStatusMessage = if (result.isSuccess) {
                        soundEngine.playReward()
                        "Item saved & synced live!"
                    } else {
                        soundEngine.playError()
                        result.exceptionOrNull()?.localizedMessage ?: "Failed to save item."
                    }
                )
            }
        }
    }

    fun deleteCatalogItem(itemId: String) {
        viewModelScope.launch {
            _localState.update { it.copy(isAdminBusy = true, adminStatusMessage = "Deleting item...") }
            val result = cloudRepository.deleteCatalogItem(itemId)
            _localState.update {
                it.copy(
                    isAdminBusy = false,
                    adminStatusMessage = if (result.isSuccess) {
                        soundEngine.playDeselect()
                        "Item removed from catalog."
                    } else {
                        soundEngine.playError()
                        result.exceptionOrNull()?.localizedMessage ?: "Failed to delete item."
                    }
                )
            }
        }
    }

    // ============================================================
    // REWARDED TEST ADS & VAULT GENERATION
    // ============================================================

    fun startWatchAdForPoints() {
        soundEngine.playClick()
        _localState.update { it.copy(insufficientVpAssetPrompt = null) }
        startAdSimulation(AdRewardPurpose.BonusVaultPoints)
    }

    fun startWatchAdForFreeItem(asset: VaultAsset) {
        val current = uiState.value
        if (!current.selectedAssetIds.contains(asset.id) &&
            current.selectedAssetIds.size >= VaultUiState.MAX_SESSION_SELECTION
        ) {
            soundEngine.playError()
            _localState.update { it.copy(insufficientVpAssetPrompt = null) }
            showWarning("Maximum 2 items allowed per session!")
            return
        }
        soundEngine.playClick()
        _localState.update { it.copy(insufficientVpAssetPrompt = null) }
        startAdSimulation(AdRewardPurpose.FreeUnlockItem(asset))
    }

    private fun startAdSimulation(purpose: AdRewardPurpose) {
        adTimerJob?.cancel()
        _localState.update {
            it.copy(
                activeAdPurpose = purpose,
                adCountdownSeconds = 5
            )
        }
        adTimerJob = viewModelScope.launch {
            for (sec in 4 downTo 0) {
                delay(1000L)
                _localState.update { it.copy(adCountdownSeconds = sec) }
            }
        }
    }

    fun closeAdModal() {
        val state = uiState.value
        val purpose = state.activeAdPurpose ?: return
        if (state.adCountdownSeconds > 0) {
            adTimerJob?.cancel()
            soundEngine.playDeselect()
            _localState.update { it.copy(activeAdPurpose = null) }
            showWarning("Ad closed early. Watch full 5s test ad to claim your reward.")
            return
        }

        adTimerJob?.cancel()
        soundEngine.playReward()
        viewModelScope.launch {
            val result = when (purpose) {
                is AdRewardPurpose.BonusVaultPoints -> {
                    cloudRepository.addVaultPoints(currentUserId, VaultUiState.AD_REWARD_VP)
                }
                is AdRewardPurpose.FreeUnlockItem -> {
                    val passResult = cloudRepository.grantAdFreePass(currentUserId, purpose.asset.id)
                    if (passResult.isSuccess) {
                        _localState.update { current ->
                            val updatedSelected = if (!current.selectedAssetIds.contains(purpose.asset.id) &&
                                current.selectedAssetIds.size < VaultUiState.MAX_SESSION_SELECTION
                            ) {
                                current.selectedAssetIds + purpose.asset.id
                            } else {
                                current.selectedAssetIds
                            }
                            current.copy(selectedAssetIds = updatedSelected)
                        }
                    }
                    passResult
                }
            }
            if (result.isFailure) {
                showWarning("Cloud reward sync failed. Please try again.")
            }
            _localState.update { it.copy(activeAdPurpose = null) }
        }
    }

    fun startGeneration() {
        val current = uiState.value
        if (!VaultUiState.isValidFreeFireUid(current.playerUid)) {
            soundEngine.playError()
            val errorMsg = "Invalid UID! Please enter a valid 8 to 10-digit Free Fire UID."
            _localState.update { it.copy(uidError = errorMsg) }
            showWarning(errorMsg)
            _scrollToSectionEvent.tryEmit(2)
            return
        }

        if (current.selectedAssetIds.isEmpty()) {
            soundEngine.playError()
            showWarning("Select 1 or 2 items from the vault before generating!")
            _scrollToSectionEvent.tryEmit(3)
            return
        }

        val itemsToGenerate = current.selectedAssets
        val pointsCost = current.totalSelectedCost
        if (pointsCost > current.vaultPoints) {
            soundEngine.playError()
            showWarning("Insufficient Vault Points! Watch an ad to earn +250 VP.")
            return
        }

        soundEngine.playClick()
        runGenerationSequence(
            uid = current.playerUid,
            items = itemsToGenerate,
            pointsCost = pointsCost,
            currentVp = current.vaultPoints,
            currentUnlocked = current.unlockedAssetIds,
            currentPasses = current.adFreePassIds
        )
    }

    private fun runGenerationSequence(
        uid: String,
        items: List<VaultAsset>,
        pointsCost: Int,
        currentVp: Int,
        currentUnlocked: Set<String>,
        currentPasses: Set<String>
    ) {
        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            _localState.update {
                it.copy(
                    generationPhase = GenerationPhase.PROCESSING,
                    terminalLogs = emptyList(),
                    generationProgress = 0,
                    isGlitchingAt99 = false,
                    lastGeneratedItems = items,
                    lastPointsSpent = pointsCost
                )
            }

            val itemSummary = items.joinToString(" + ") { it.name }
            val steps = listOf(
                Triple(14, 420L, TerminalLogLine("CONNECTING", "Establishing secure tunnel to Garena SG Server...", LogSeverity.INFO)),
                Triple(28, 460L, TerminalLogLine("HANDSHAKE", "TLS 1.3 cipher verified • Node: SG-VAULT-04", LogSeverity.PROCESS)),
                Triple(45, 520L, TerminalLogLine("VERIFYING", "UID: $uid found in Player Registry (Active)", LogSeverity.SUCCESS)),
                Triple(64, 480L, TerminalLogLine("ALLOCATING", "Staging assets: $itemSummary", LogSeverity.INFO)),
                Triple(82, 540L, TerminalLogLine("INJECTING", "Encrypting item packets (AES-256-GCM)...", LogSeverity.PROCESS)),
                Triple(95, 480L, TerminalLogLine("BYPASS", "Anti-ban firewall cleared • Checksum OK", LogSeverity.SUCCESS))
            )

            for ((targetPct, stepDelay, log) in steps) {
                delay(stepDelay)
                soundEngine.playTick()
                _localState.update { state ->
                    state.copy(
                        terminalLogs = state.terminalLogs + log,
                        generationProgress = targetPct
                    )
                }
            }

            delay(360L)
            soundEngine.playTick()
            _localState.update { state ->
                state.copy(
                    generationProgress = 99,
                    isGlitchingAt99 = true,
                    terminalLogs = state.terminalLogs + TerminalLogLine(
                        "SYNC_CHECK",
                        "Packet burst at 99% — stabilizing mail queue...",
                        LogSeverity.WARNING
                    )
                )
            }
            delay(850L)

            val commitResult = cloudRepository.commitGenerationClaims(
                userId = currentUserId,
                claimedIds = items.map { it.id },
                pointsSpent = pointsCost,
                currentVaultPoints = currentVp,
                currentUnlocked = currentUnlocked,
                currentAdPasses = currentPasses
            )

            if (commitResult.isFailure) {
                soundEngine.playError()
                _localState.update {
                    it.copy(
                        generationPhase = GenerationPhase.IDLE,
                        terminalLogs = emptyList(),
                        generationProgress = 0,
                        isGlitchingAt99 = false
                    )
                }
                showWarning("Cloud sync failed while claiming items. Check connection and retry.")
                return@launch
            }

            soundEngine.playTriumph()
            _localState.update { state ->
                state.copy(
                    generationProgress = 100,
                    isGlitchingAt99 = false,
                    terminalLogs = state.terminalLogs + TerminalLogLine(
                        "COMPLETE",
                        "Dispatch confirmed for UID $uid (-$pointsCost VP)",
                        LogSeverity.SUCCESS
                    ),
                    selectedAssetIds = emptyList()
                )
            }
            delay(420L)
            _localState.update { it.copy(generationPhase = GenerationPhase.SUCCESS) }
        }
    }

    fun dismissSuccessModal() {
        soundEngine.playClick()
        _localState.update {
            it.copy(
                generationPhase = GenerationPhase.IDLE,
                terminalLogs = emptyList(),
                generationProgress = 0,
                isGlitchingAt99 = false
            )
        }
    }

    fun dismissBannerWarning() {
        _localState.update { it.copy(bannerWarning = null) }
    }

    private fun showWarning(message: String) {
        warningClearJob?.cancel()
        _localState.update { it.copy(bannerWarning = message) }
        warningClearJob = viewModelScope.launch {
            delay(4000L)
            _localState.update { it.copy(bannerWarning = null) }
        }
    }

    private fun startLiveClaimsTicker() {
        viewModelScope.launch {
            while (true) {
                val intervalMs = Random.nextLong(4000L, 7001L)
                delay(intervalMs)
                val pool = uiState.value.catalogAssets.ifEmpty { VaultCatalog.allAssets }
                val nextHandle = VaultCatalog.realisticGamerHandles.random()
                val nextAsset = pool.random()
                val nextRegion = VaultCatalog.serverRegions.random()
                nextClaimId += 1L
                val newEntry = LiveClaimEntry(
                    id = nextClaimId,
                    playerHandle = nextHandle,
                    itemName = nextAsset.name,
                    rarity = nextAsset.rarity,
                    serverRegion = nextRegion,
                    secondsAgo = Random.nextInt(1, 5)
                )
                _localState.update { state ->
                    val updated = (listOf(newEntry) + state.liveClaims).take(3)
                    state.copy(liveClaims = updated)
                }
            }
        }
    }

    private fun createInitialClaims(): List<LiveClaimEntry> {
        return listOf(
            LiveClaimEntry(
                id = 1L,
                playerHandle = "꧁༒☬BadBoy☬༒꧂",
                itemName = "AK47 – Blue Flame Draco",
                rarity = RarityTier.MYTHIC,
                serverRegion = "SG-01",
                secondsAgo = 2
            ),
            LiveClaimEntry(
                id = 2L,
                playerHandle = "ᴮᴰ᭄✿ARAFAT࿐",
                itemName = "Sakura Blossom",
                rarity = RarityTier.MYTHIC,
                serverRegion = "IND-04",
                secondsAgo = 9
            ),
            LiveClaimEntry(
                id = 3L,
                playerHandle = "⚡Viper_X⚡",
                itemName = "MP40 – Predatory Cobra",
                rarity = RarityTier.MYTHIC,
                serverRegion = "MEA-03",
                secondsAgo = 16
            )
        )
    }

    private fun DynamicCategoryDoc.toCategoryUi(): VaultCategoryUi {
        val builtIn = runCatching { AssetCategory.valueOf(iconKey) }.getOrNull()
            ?: runCatching { AssetCategory.valueOf(id) }.getOrNull()
        return VaultCategoryUi(
            id = id,
            name = name,
            shortTag = shortTag.ifBlank { name.uppercase() },
            iconKey = iconKey,
            logoBase64 = logoBase64,
            sortOrder = sortOrder.toInt(),
            builtInCategory = builtIn
        )
    }

    private fun DynamicCatalogItemDoc.toVaultAsset(): VaultAsset {
        val rarityEnum = runCatching { RarityTier.valueOf(rarity) }.getOrElse { RarityTier.EPIC }
        val artworkEnum = runCatching { AssetArtworkType.valueOf(artworkKey) }
            .getOrElse { AssetArtworkType.AK47_BLUE_FLAME_DRACO }
        val evoSub = evoSubCategory?.let { runCatching { EvoSubCategory.valueOf(it) }.getOrNull() }
        val catEnum = runCatching { AssetCategory.valueOf(categoryId) }.getOrElse { AssetCategory.EVO_GUNS }
        return VaultAsset(
            id = id,
            name = name,
            subtitle = subtitle.ifBlank { rarityEnum.label },
            category = catEnum,
            rarity = rarityEnum,
            pointCost = pointCost.toInt().coerceAtLeast(0),
            artwork = artworkEnum,
            evoSubCategory = evoSub,
            primaryThemeColor = parseHexColorOrDefault(primaryColorHex, rarityEnum.primaryColor),
            secondaryThemeColor = parseHexColorOrDefault(secondaryColorHex, rarityEnum.secondaryColor),
            categoryId = categoryId,
            imageBase64 = imageBase64
        )
    }
}
