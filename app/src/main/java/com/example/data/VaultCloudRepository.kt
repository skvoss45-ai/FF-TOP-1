package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class VaultCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> = flow {
        val docRef = db.collection(USERS_COLLECTION).document(userId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfileDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(userId: String): Result<Unit> {
        val docPath = "$USERS_COLLECTION/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection(USERS_COLLECTION).document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val playerTag = "VF-" + UUID.randomUUID().toString()
                    .replace("-", "")
                    .take(6)
                    .uppercase()
                val payload = mapOf(
                    "userId" to uid,
                    "playerId" to playerTag,
                    "vaultPoints" to VaultPreferencesRepository.INITIAL_VAULT_POINTS,
                    "unlockedAssetIds" to emptyList<String>(),
                    "adFreePassIds" to emptyList<String>(),
                    "lovedAssetIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addVaultPoints(userId: String, delta: Int): Result<Unit> {
        val docPath = "$USERS_COLLECTION/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            db.collection(USERS_COLLECTION).document(uid)
                .update(
                    mapOf(
                        "vaultPoints" to FieldValue.increment(delta.toLong()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun grantAdFreePass(userId: String, assetId: String): Result<Unit> {
        val docPath = "$USERS_COLLECTION/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            db.collection(USERS_COLLECTION).document(uid)
                .update(
                    mapOf(
                        "adFreePassIds" to FieldValue.arrayUnion(assetId),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun commitGenerationClaims(
        userId: String,
        claimedIds: List<String>,
        pointsSpent: Int,
        currentVaultPoints: Int,
        currentUnlocked: Set<String>,
        currentAdPasses: Set<String>
    ): Result<Unit> {
        val docPath = "$USERS_COLLECTION/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val distinctIds = claimedIds.distinct()
            val userRef = db.collection(USERS_COLLECTION).document(uid)
            val statRefs = distinctIds.associateWith { itemId ->
                db.collection(ITEM_STATS_COLLECTION).document(itemId)
            }

            db.runTransaction { transaction ->
                // All reads must precede any writes inside a Firestore transaction
                val userSnap = transaction.get(userRef)
                val statSnaps = statRefs.mapValues { (_, ref) -> transaction.get(ref) }

                val serverVp = if (userSnap.exists()) {
                    (userSnap.getLong("vaultPoints") ?: currentVaultPoints.toLong()).toInt()
                } else {
                    currentVaultPoints
                }
                val serverUnlocked = if (userSnap.exists()) {
                    (userSnap.get("unlockedAssetIds") as? List<*>)
                        ?.filterIsInstance<String>()?.toSet() ?: currentUnlocked
                } else {
                    currentUnlocked
                }
                val serverPasses = if (userSnap.exists()) {
                    (userSnap.get("adFreePassIds") as? List<*>)
                        ?.filterIsInstance<String>()?.toSet() ?: currentAdPasses
                } else {
                    currentAdPasses
                }

                val newVp = (serverVp - pointsSpent).coerceAtLeast(0)
                val newUnlocked = (serverUnlocked + distinctIds).toList().take(300)
                val newPasses = (serverPasses - distinctIds.toSet()).toList().take(300)

                transaction.update(
                    userRef,
                    mapOf(
                        "vaultPoints" to newVp,
                        "unlockedAssetIds" to newUnlocked,
                        "adFreePassIds" to newPasses,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                // Increment claimCount by +1 ONLY when generation has completed successfully
                statSnaps.forEach { (itemId, statSnap) ->
                    val statRef = statRefs.getValue(itemId)
                    if (statSnap.exists()) {
                        val existingClaims = (statSnap.getLong("claimCount") ?: 0L).coerceAtLeast(0L)
                        transaction.update(
                            statRef,
                            mapOf(
                                "claimCount" to (existingClaims + 1L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else {
                        transaction.set(
                            statRef,
                            mapOf(
                                "claimCount" to 1L,
                                "loveCount" to 0L,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleLoveReaction(userId: String, assetId: String): Result<Boolean> {
        val docPath = "$ITEM_STATS_COLLECTION/$assetId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(assetId.isNotBlank()) { "Asset ID cannot be blank." }
            val userRef = db.collection(USERS_COLLECTION).document(uid)
            val statRef = db.collection(ITEM_STATS_COLLECTION).document(assetId)

            val isNowLoved = db.runTransaction { transaction ->
                val userSnap = transaction.get(userRef)
                val statSnap = transaction.get(statRef)
                check(userSnap.exists()) { "User profile is not ready yet." }

                val currentLoved = (userSnap.get("lovedAssetIds") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?: emptyList()
                val alreadyLoved = currentLoved.contains(assetId)
                val nextLoved = if (alreadyLoved) {
                    currentLoved - assetId
                } else {
                    (currentLoved + assetId).distinct().take(500)
                }

                val currentLoveCount = if (statSnap.exists()) {
                    (statSnap.getLong("loveCount") ?: 0L).coerceAtLeast(0L)
                } else {
                    0L
                }
                val nextLoveCount = if (alreadyLoved) {
                    (currentLoveCount - 1L).coerceAtLeast(0L)
                } else {
                    currentLoveCount + 1L
                }

                transaction.update(
                    userRef,
                    mapOf(
                        "lovedAssetIds" to nextLoved,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (statSnap.exists()) {
                    transaction.update(
                        statRef,
                        mapOf(
                            "loveCount" to nextLoveCount,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    transaction.set(
                        statRef,
                        mapOf(
                            "claimCount" to 0L,
                            "loveCount" to nextLoveCount,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                !alreadyLoved
            }.await()

            Result.success(isNowLoved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resetDemoProgress(userId: String): Result<Unit> {
        val docPath = "$USERS_COLLECTION/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            db.collection(USERS_COLLECTION).document(uid)
                .update(
                    mapOf(
                        "vaultPoints" to VaultPreferencesRepository.INITIAL_VAULT_POINTS,
                        "unlockedAssetIds" to emptyList<String>(),
                        "adFreePassIds" to emptyList<String>(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observePublicCategories(): Flow<List<DynamicCategoryDoc>> = flow {
        requireUserId()
        val query = db.collection(CATEGORIES_COLLECTION)
            .whereEqualTo("visibility", "public")
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DynamicCategoryDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.sortOrder }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, CATEGORIES_COLLECTION)
                    }
                    throw error
                }
        )
    }

    fun observePublicCatalogItems(): Flow<List<DynamicCatalogItemDoc>> = flow {
        requireUserId()
        val query = db.collection(ITEMS_COLLECTION)
            .whereEqualTo("visibility", "public")
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DynamicCatalogItemDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, ITEMS_COLLECTION)
                    }
                    throw error
                }
        )
    }

    fun observeItemStats(): Flow<Map<String, ItemStatsUi>> = flow {
        requireUserId()
        val colRef = db.collection(ITEM_STATS_COLLECTION)
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        val parsed = doc.toObject(
                            ItemStatsDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: return@mapNotNull null
                        doc.id to ItemStatsUi(
                            claimCount = parsed.claimCount.toInt().coerceAtLeast(0),
                            loveCount = parsed.loveCount.toInt().coerceAtLeast(0)
                        )
                    }.toMap()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, ITEM_STATS_COLLECTION)
                    }
                    throw error
                }
        )
    }

    fun observeIsAdmin(userId: String): Flow<Boolean> = flow {
        val user = auth.currentUser
        if (user != null && user.email == BOOTSTRAPPED_ADMIN_EMAIL && user.isEmailVerified) {
            emit(true)
            return@flow
        }
        val docRef = db.collection(ADMINS_COLLECTION).document(userId)
        emitAll(
            docRef.snapshots()
                .map { it.exists() }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(false)
                }
        )
    }

    // ============================================================
    // ADMIN CRUD OPERATIONS (Categories & Items)
    // ============================================================

    suspend fun saveCategory(
        existingId: String?,
        name: String,
        shortTag: String,
        iconKey: String,
        logoBase64: String?,
        sortOrder: Int
    ): Result<String> {
        val catId = existingId ?: "cat_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val docPath = "$CATEGORIES_COLLECTION/$catId"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(40)
            val cleanTag = shortTag.trim().ifBlank { cleanName.uppercase() }.take(20)
            require(cleanName.isNotBlank()) { "Category name cannot be empty." }

            val docRef = db.collection(CATEGORIES_COLLECTION).document(catId)
            if (existingId == null) {
                val payload = mapOf(
                    "name" to cleanName,
                    "shortTag" to cleanTag,
                    "iconKey" to iconKey,
                    "logoBase64" to logoBase64?.takeIf { it.isNotBlank() },
                    "sortOrder" to sortOrder.coerceIn(0, 1000),
                    "visibility" to "public",
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "name" to cleanName,
                    "shortTag" to cleanTag,
                    "iconKey" to iconKey,
                    "sortOrder" to sortOrder.coerceIn(0, 1000),
                    "visibility" to "public",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!logoBase64.isNullOrBlank()) {
                    updates["logoBase64"] = logoBase64
                } else {
                    updates["logoBase64"] = FieldValue.delete()
                }
                docRef.update(updates).await()
            }
            Result.success(catId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existingId == null) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val docPath = "$CATEGORIES_COLLECTION/$categoryId"
        return try {
            requireUserId()
            require(categoryId.isNotBlank()) { "Category ID cannot be blank." }
            // Delete child items in batch before deleting parent category
            val childItems = db.collection(ITEMS_COLLECTION)
                .whereEqualTo("categoryId", categoryId)
                .whereEqualTo("visibility", "public")
                .get()
                .await()
            val batch = db.batch()
            childItems.documents.forEach { childDoc ->
                batch.delete(childDoc.reference)
                batch.delete(db.collection(ITEM_STATS_COLLECTION).document(childDoc.id))
            }
            batch.delete(db.collection(CATEGORIES_COLLECTION).document(categoryId))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveCatalogItem(
        existingId: String?,
        categoryId: String,
        name: String,
        subtitle: String,
        pointCost: Int,
        rarity: RarityTier,
        artworkKey: String,
        evoSubCategory: EvoSubCategory?,
        imageBase64: String?,
        primaryColorHex: String,
        secondaryColorHex: String
    ): Result<String> {
        val itemId = existingId ?: "item_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val docPath = "$ITEMS_COLLECTION/$itemId"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(60)
            require(cleanName.isNotBlank()) { "Item name cannot be empty." }
            require(categoryId.isNotBlank()) { "Category must be selected." }

            val docRef = db.collection(ITEMS_COLLECTION).document(itemId)
            if (existingId == null) {
                val payload = mapOf(
                    "categoryId" to categoryId,
                    "name" to cleanName,
                    "subtitle" to subtitle.trim().take(60),
                    "pointCost" to pointCost.coerceIn(0, 100000),
                    "rarity" to rarity.name,
                    "artworkKey" to artworkKey,
                    "evoSubCategory" to evoSubCategory?.takeIf { it != EvoSubCategory.ALL }?.name,
                    "imageBase64" to imageBase64?.takeIf { it.isNotBlank() },
                    "primaryColorHex" to primaryColorHex.take(12),
                    "secondaryColorHex" to secondaryColorHex.take(12),
                    "visibility" to "public",
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "categoryId" to categoryId,
                    "name" to cleanName,
                    "subtitle" to subtitle.trim().take(60),
                    "pointCost" to pointCost.coerceIn(0, 100000),
                    "rarity" to rarity.name,
                    "artworkKey" to artworkKey,
                    "primaryColorHex" to primaryColorHex.take(12),
                    "secondaryColorHex" to secondaryColorHex.take(12),
                    "visibility" to "public",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (evoSubCategory != null && evoSubCategory != EvoSubCategory.ALL) {
                    updates["evoSubCategory"] = evoSubCategory.name
                } else {
                    updates["evoSubCategory"] = FieldValue.delete()
                }
                if (!imageBase64.isNullOrBlank()) {
                    updates["imageBase64"] = imageBase64
                } else {
                    updates["imageBase64"] = FieldValue.delete()
                }
                docRef.update(updates).await()
            }
            Result.success(itemId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existingId == null) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCatalogItem(itemId: String): Result<Unit> {
        val docPath = "$ITEMS_COLLECTION/$itemId"
        return try {
            requireUserId()
            require(itemId.isNotBlank()) { "Item ID cannot be blank." }
            val batch = db.batch()
            batch.delete(db.collection(ITEMS_COLLECTION).document(itemId))
            batch.delete(db.collection(ITEM_STATS_COLLECTION).document(itemId))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultCatalogToFirestore(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val existingCategoryIds = db.collection(CATEGORIES_COLLECTION)
                .whereEqualTo("visibility", "public")
                .get()
                .await()
                .documents
                .map { it.id }
                .toSet()

            val catBatch = db.batch()
            val defaultCats = listOf(
                Triple(AssetCategory.DRESS_UP_BUNDLES.name, AssetCategory.DRESS_UP_BUNDLES.label, 0),
                Triple(AssetCategory.EVO_GUNS.name, AssetCategory.EVO_GUNS.label, 1),
                Triple(AssetCategory.EMOTES.name, AssetCategory.EMOTES.label, 2)
            )
            defaultCats.forEach { (catId, label, order) ->
                val catEnum = AssetCategory.valueOf(catId)
                val catRef = db.collection(CATEGORIES_COLLECTION).document(catId)
                if (existingCategoryIds.contains(catId)) {
                    catBatch.update(
                        catRef,
                        mapOf(
                            "name" to label,
                            "shortTag" to catEnum.shortTag,
                            "iconKey" to catId,
                            "sortOrder" to order,
                            "visibility" to "public",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    catBatch.set(
                        catRef,
                        mapOf(
                            "name" to label,
                            "shortTag" to catEnum.shortTag,
                            "iconKey" to catId,
                            "sortOrder" to order,
                            "visibility" to "public",
                            "createdBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            catBatch.commit().await()

            val existingItemIds = db.collection(ITEMS_COLLECTION)
                .whereEqualTo("visibility", "public")
                .get()
                .await()
                .documents
                .map { it.id }
                .toSet()

            val itemBatch = db.batch()
            VaultCatalog.allAssets.forEach { asset ->
                val itemRef = db.collection(ITEMS_COLLECTION).document(asset.id)
                if (existingItemIds.contains(asset.id)) {
                    val updates = mutableMapOf<String, Any>(
                        "categoryId" to asset.category.name,
                        "name" to asset.name,
                        "subtitle" to asset.subtitle,
                        "pointCost" to asset.pointCost,
                        "rarity" to asset.rarity.name,
                        "artworkKey" to asset.artwork.name,
                        "primaryColorHex" to colorToHex(asset.primaryThemeColor),
                        "secondaryColorHex" to colorToHex(asset.secondaryThemeColor),
                        "visibility" to "public",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (asset.evoSubCategory != null) {
                        updates["evoSubCategory"] = asset.evoSubCategory.name
                    }
                    itemBatch.update(itemRef, updates)
                } else {
                    val payload = mapOf(
                        "categoryId" to asset.category.name,
                        "name" to asset.name,
                        "subtitle" to asset.subtitle,
                        "pointCost" to asset.pointCost,
                        "rarity" to asset.rarity.name,
                        "artworkKey" to asset.artwork.name,
                        "evoSubCategory" to asset.evoSubCategory?.name,
                        "primaryColorHex" to colorToHex(asset.primaryThemeColor),
                        "secondaryColorHex" to colorToHex(asset.secondaryThemeColor),
                        "visibility" to "public",
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null } as Map<String, Any>
                    itemBatch.set(itemRef, payload)
                }
            }
            itemBatch.commit().await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, CATEGORIES_COLLECTION)
            Result.failure(e)
        }
    }

    companion object {
        const val USERS_COLLECTION = "users"
        const val CATEGORIES_COLLECTION = "categories"
        const val ITEMS_COLLECTION = "catalog_items"
        const val ITEM_STATS_COLLECTION = "item_stats"
        const val ADMINS_COLLECTION = "admins"
        const val BOOTSTRAPPED_ADMIN_EMAIL = "skvoss45@gmail.com"
    }
}
