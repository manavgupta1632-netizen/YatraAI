package com.yatra.ai.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.yatra.ai.domain.model.ThemePreference
import androidx.datastore.preferences.core.stringSetPreferencesKey
import javax.inject.Inject
import kotlinx.coroutines.flow.map

data class JournalPreferences(
    val welcomeSeen: Boolean = false,
    val interest: String = "All",
    val bookmarks: Set<String> = emptySet()
)

private val SeenKey = booleanPreferencesKey("welcome_seen")
private val InterestKey = stringPreferencesKey("interest")
private val SamplesKey = stringSetPreferencesKey("sample_plans")
private val MotionKey = booleanPreferencesKey("reduce_motion")
private val ThemeKey = stringPreferencesKey("theme")

class PreferencesRepository @Inject constructor(
    private val store: DataStore<Preferences>
) {
    val journal = store.data.map {
        JournalPreferences(it[SeenKey] ?: false, it[InterestKey] ?: "All", it[SamplesKey].orEmpty())
    }

    suspend fun finishWelcome() {
        store.edit { it[SeenKey] = true }
    }

    suspend fun setInterest(value: String) {
        store.edit { it[InterestKey] = value }
    }

    suspend fun toggleSample(id: String) {
        store.edit {
            val saved = it[SamplesKey].orEmpty()
            it[SamplesKey] = if (id in saved) saved - id else saved + id
        }
    }

    val reducedMotion = store.data.map { it[MotionKey] ?: false }

    suspend fun setReducedMotion(enabled: Boolean) {
        store.edit { it[MotionKey] = enabled }
    }

    val theme = store.data.map { preferences ->
        ThemePreference.entries.firstOrNull { it.storageKey == preferences[ThemeKey] }
            ?: ThemePreference.System
    }

    suspend fun setTheme(theme: ThemePreference) {
        store.edit { it[ThemeKey] = theme.storageKey }
    }
}
