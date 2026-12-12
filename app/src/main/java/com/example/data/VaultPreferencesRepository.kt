package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.vaultDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vaultforge_preferences"
)

data class VaultUserProfile(
    val playerId: String,
    val vaultPoints: Int,
    val unlockedAssetIds: Set<String>,
    val adFreePassIds: Set<String>,
    val soundEnabled: Boolean
)

class VaultPreferencesRepository(private val context: Context) {

    private object Keys {
        val PLAYER_ID = stringPreferencesKey("player_id")
        val VAULT_POINTS = intPreferencesKey("vault_points")
        val UNLOCKED_ASSETS = stringSetPreferencesKey("unlocked_assets")
        val AD_FREE_PASSES = stringSetPreferencesKey("ad_free_passes")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    }

    val userProfileFlow: Flow<VaultUserProfile> = context.vaultDataStore.data.map { prefs ->
        val existingId = prefs[Keys.PLAYER_ID]
        VaultUserProfile(
            playerId = existingId ?: "",
            vaultPoints = prefs[Keys.VAULT_POINTS] ?: INITIAL_VAULT_POINTS,
            unlockedAssetIds = prefs[Keys.UNLOCKED_ASSETS] ?: emptySet(),
            adFreePassIds = prefs[Keys.AD_FREE_PASSES] ?: emptySet(),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true
        )
    }

    suspend fun ensurePlayerProfileInitialized() {
        context.vaultDataStore.edit { prefs ->
            if (prefs[Keys.PLAYER_ID].isNullOrBlank()) {
                val randomTag = UUID.randomUUID().toString()
                    .replace("-", "")
                    .take(6)
                    .uppercase()
                prefs[Keys.PLAYER_ID] = "VF-$randomTag"
            }
            if (prefs[Keys.VAULT_POINTS] == null) {
                prefs[Keys.VAULT_POINTS] = INITIAL_VAULT_POINTS
            }
        }
    }

    suspend fun addVaultPoints(delta: Int) {
        context.vaultDataStore.edit { prefs ->
            val current = prefs[Keys.VAULT_POINTS] ?: INITIAL_VAULT_POINTS
            prefs[Keys.VAULT_POINTS] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun grantAdFreePass(assetId: String) {
        context.vaultDataStore.edit { prefs ->
            val current = prefs[Keys.AD_FREE_PASSES] ?: emptySet()
            prefs[Keys.AD_FREE_PASSES] = current + assetId
        }
    }

    suspend fun commitGenerationClaims(
        claimedAssets: List<VaultAsset>,
        pointsSpent: Int
    ) {
        context.vaultDataStore.edit { prefs ->
            val currentVp = prefs[Keys.VAULT_POINTS] ?: INITIAL_VAULT_POINTS
            prefs[Keys.VAULT_POINTS] = (currentVp - pointsSpent).coerceAtLeast(0)

            val unlocked = prefs[Keys.UNLOCKED_ASSETS] ?: emptySet()
            val claimedIds = claimedAssets.map { it.id }.toSet()
            prefs[Keys.UNLOCKED_ASSETS] = unlocked + claimedIds

            val passes = prefs[Keys.AD_FREE_PASSES] ?: emptySet()
            prefs[Keys.AD_FREE_PASSES] = passes - claimedIds
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun resetDemoProgress() {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.VAULT_POINTS] = INITIAL_VAULT_POINTS
            prefs[Keys.UNLOCKED_ASSETS] = emptySet()
            prefs[Keys.AD_FREE_PASSES] = emptySet()
        }
    }

    companion object {
        const val INITIAL_VAULT_POINTS = 500
    }
}
