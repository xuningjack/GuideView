package com.example.guideview.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.guideDataStore: DataStore<Preferences> by preferencesDataStore(name = "guide_config")

/**
 * One preference replaces the old pair of flags.
 * The previous code wrote the version before the guide finished, and the
 * "already entered" boolean was left uncommitted, so a process death could
 * skip the guide or show it forever.
 */
class GuideRepository(context: Context) {
    private val dataStore = context.applicationContext.guideDataStore

    val completedVersion: Flow<String?> = dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences -> preferences[Keys.COMPLETED_VERSION] }

    suspend fun markGuideCompleted(versionName: String) {
        dataStore.edit { preferences ->
            preferences[Keys.COMPLETED_VERSION] = versionName
        }
    }

    private object Keys {
        val COMPLETED_VERSION = stringPreferencesKey("guide_completed_version")
    }
}
