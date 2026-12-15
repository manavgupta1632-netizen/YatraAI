package com.yatra.ai.ui

import android.database.SQLException
import com.yatra.ai.data.repository.JournalPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yatra.ai.data.repository.PreferencesRepository
import com.yatra.ai.data.repository.SavedTripsRepository
import com.yatra.ai.domain.model.SavedTrip
import com.yatra.ai.domain.model.ThemePreference
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class PreferencesUiState(
    val journal: JournalPreferences? = null,
    val theme: ThemePreference = ThemePreference.System,
    val reducedMotion: Boolean = false,
    val saving: Boolean = false,
    val readFailed: Boolean = false,
    val saveFailed: Boolean = false
)

internal sealed interface TripsUiState {
    data object Loading : TripsUiState
    data object Unavailable : TripsUiState
    data class Ready(val trips: List<SavedTrip>) : TripsUiState
}

@HiltViewModel
class YatraViewModel @Inject constructor(
    local: com.yatra.ai.local.LlamaEngine,
    database: com.yatra.ai.core.database.YatraDatabase,
    client: com.yatra.ai.data.remote.ChatClient,
    private val repository: PreferencesRepository,
    private val savedTrips: SavedTripsRepository
) : ViewModel() {
    internal val planner = TripPlanner(viewModelScope, local, database.savedTripDao())
    internal val history = com.yatra.ai.ui.screens.DemoHistory(viewModelScope, client, database.chatDao(), local)
    private val editStatus = MutableStateFlow(EditStatus.Idle)

    internal val preferences = repository.theme
        .combine(repository.reducedMotion) { theme, reduced ->
            PreferencesUiState(theme = theme, reducedMotion = reduced)
        }
        .combine(repository.journal) { state, journal -> state.copy(journal = journal) }
        .catch { error ->
            if (error !is IOException) throw error
            emit(PreferencesUiState(readFailed = true, journal = JournalPreferences(welcomeSeen = true)))
        }
        .combine(editStatus) { current, status ->
            current.copy(saving = status == EditStatus.Saving, saveFailed = status == EditStatus.Failed)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PreferencesUiState())

    internal val trips = savedTrips.trips
        .map<List<SavedTrip>, TripsUiState> { TripsUiState.Ready(it) }
        .catch { error ->
            if (error !is SQLException) throw error
            emit(TripsUiState.Unavailable)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TripsUiState.Loading)

    fun finishWelcome() = save { repository.finishWelcome() }

    fun setInterest(value: String) = save { repository.setInterest(value) }

    fun toggleSample(id: String) = save { repository.toggleSample(id) }

    fun addJourney(id: String, title: String, city: String) = save {
        savedTrips.add(id, title, city)
    }

    fun setCompleted(id: String, done: Boolean) = save {
        savedTrips.setCompleted(id, done)
    }

    fun setTheme(theme: ThemePreference) = save { repository.setTheme(theme) }

    fun setReducedMotion(enabled: Boolean) = save { repository.setReducedMotion(enabled) }

    private fun save(write: suspend () -> Unit) {
        if (editStatus.value == EditStatus.Saving) return
        editStatus.value = EditStatus.Saving
        viewModelScope.launch {
            editStatus.value = try {
                write()
                EditStatus.Idle
            } catch (_: SQLException) {
                EditStatus.Failed
            } catch (_: IOException) {
                EditStatus.Failed
            }
        }
    }

    private enum class EditStatus { Idle, Saving, Failed }
}
