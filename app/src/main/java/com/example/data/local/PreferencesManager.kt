package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dhanvarshaDataStore by preferencesDataStore(name = "dhanvarsha_prefs_v2")

data class AppPreferences(
    val themeMode: AppThemeMode = AppThemeMode.GOLDEN,
    val coinRainEnabled: Boolean = false,
    val privacyShieldEnabled: Boolean = false,
    val mpinHash: String = "",
    val biometricEnabled: Boolean = false,
    val lockedSections: Set<String> = emptySet(),
    val activeSpaceId: Long = 1L,
    val driveFolderRef: String = "",
    val safBackupTreeUri: String = "",
    val autoBackupEnabled: Boolean = true,
    val lastAutoBackupTime: Long = 0L,
    val lastAutoBackupTarget: String = "Local Vault",
    val hasSeededDefaults: Boolean = false
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COIN_RAIN = booleanPreferencesKey("coin_rain_enabled")
        val PRIVACY_SHIELD = booleanPreferencesKey("privacy_shield_enabled")
        val MPIN_HASH = stringPreferencesKey("mpin_hash")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val LOCKED_SECTIONS = stringSetPreferencesKey("locked_sections")
        val ACTIVE_SPACE_ID = longPreferencesKey("active_space_id")
        val DRIVE_FOLDER_REF = stringPreferencesKey("drive_folder_ref")
        val SAF_BACKUP_TREE_URI = stringPreferencesKey("saf_backup_tree_uri")
        val AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
        val LAST_AUTO_BACKUP_TIME = longPreferencesKey("last_auto_backup_time")
        val LAST_AUTO_BACKUP_TARGET = stringPreferencesKey("last_auto_backup_target")
        val HAS_SEEDED_DEFAULTS = booleanPreferencesKey("has_seeded_defaults")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dhanvarshaDataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: AppThemeMode.GOLDEN.name
        val theme = AppThemeMode.entries.find { it.name == themeStr } ?: AppThemeMode.GOLDEN
        AppPreferences(
            themeMode = theme,
            coinRainEnabled = prefs[Keys.COIN_RAIN] ?: false,
            privacyShieldEnabled = prefs[Keys.PRIVACY_SHIELD] ?: false,
            mpinHash = prefs[Keys.MPIN_HASH] ?: "",
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            lockedSections = prefs[Keys.LOCKED_SECTIONS] ?: emptySet(),
            activeSpaceId = prefs[Keys.ACTIVE_SPACE_ID] ?: 1L,
            driveFolderRef = prefs[Keys.DRIVE_FOLDER_REF] ?: "",
            safBackupTreeUri = prefs[Keys.SAF_BACKUP_TREE_URI] ?: "",
            autoBackupEnabled = prefs[Keys.AUTO_BACKUP_ENABLED] ?: true,
            lastAutoBackupTime = prefs[Keys.LAST_AUTO_BACKUP_TIME] ?: 0L,
            lastAutoBackupTarget = prefs[Keys.LAST_AUTO_BACKUP_TARGET] ?: "Local Vault",
            hasSeededDefaults = prefs[Keys.HAS_SEEDED_DEFAULTS] ?: false
        )
    }

    suspend fun getSnapshot(): AppPreferences = preferencesFlow.first()

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dhanvarshaDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setCoinRainEnabled(enabled: Boolean) {
        context.dhanvarshaDataStore.edit { it[Keys.COIN_RAIN] = enabled }
    }

    suspend fun setPrivacyShieldEnabled(enabled: Boolean) {
        context.dhanvarshaDataStore.edit { it[Keys.PRIVACY_SHIELD] = enabled }
    }

    suspend fun setMpinHash(hash: String) {
        context.dhanvarshaDataStore.edit { it[Keys.MPIN_HASH] = hash }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dhanvarshaDataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun toggleSectionLock(sectionKey: String) {
        context.dhanvarshaDataStore.edit { prefs ->
            val current = prefs[Keys.LOCKED_SECTIONS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(sectionKey)) current.remove(sectionKey) else current.add(sectionKey)
            prefs[Keys.LOCKED_SECTIONS] = current
        }
    }

    suspend fun setActiveSpaceId(spaceId: Long) {
        context.dhanvarshaDataStore.edit { it[Keys.ACTIVE_SPACE_ID] = spaceId }
    }

    suspend fun setDriveFolderRef(ref: String) {
        context.dhanvarshaDataStore.edit { it[Keys.DRIVE_FOLDER_REF] = ref.trim() }
    }

    suspend fun setSafBackupTreeUri(uriString: String) {
        context.dhanvarshaDataStore.edit { it[Keys.SAF_BACKUP_TREE_URI] = uriString }
    }

    suspend fun setAutoBackupEnabled(enabled: Boolean) {
        context.dhanvarshaDataStore.edit { it[Keys.AUTO_BACKUP_ENABLED] = enabled }
    }

    suspend fun recordAutoBackup(timestamp: Long, targetLabel: String) {
        context.dhanvarshaDataStore.edit {
            it[Keys.LAST_AUTO_BACKUP_TIME] = timestamp
            it[Keys.LAST_AUTO_BACKUP_TARGET] = targetLabel
        }
    }

    suspend fun markDefaultsSeeded(seeded: Boolean) {
        context.dhanvarshaDataStore.edit { it[Keys.HAS_SEEDED_DEFAULTS] = seeded }
    }
}
