package com.yatra.ai.ui.screens

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Box
import com.yatra.ai.core.designsystem.*
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.yatra.ai.data.repository.JournalPreferences
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.yatra.ai.R
import com.yatra.ai.domain.model.ThemePreference
import com.yatra.ai.ui.PreferencesUiState
import com.yatra.ai.ui.TripsUiState

@Composable
internal fun HomeScreen(
    state: TripsUiState,
    journal: JournalPreferences,
    history: DemoHistory,
    select: (String) -> Unit,
    open: (Sample) -> Unit,
    openPlan: (Sample) -> Unit,
    onPlanTrip: () -> Unit,
    onViewTrips: () -> Unit
) {
    Page {
        val hour = currentHour()
        val greeting = when (hour) {
            in 5..11 -> R.string.morning
            in 12..16 -> R.string.afternoon
            else -> R.string.evening
        }
        Column {
            Text(stringResource(greeting), color = MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.home_headline), style = MaterialTheme.typography.displaySmall)
        }
        ValleyCover(hour)
        Text(stringResource(R.string.home_description), style = MaterialTheme.typography.bodyLarge)
        AdventureButton(onPlanTrip)
        TravelTree(state)
        Discovery(journal.interest, select, open)
        if (history.current.turns.isNotEmpty()) {
            Heading("Continue planning")
            TextButton(onClick = onPlanTrip) { Text(history.current.title, maxLines = 2) }
        }
        FlowRow(itemVerticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.home_saved_title), style = MaterialTheme.typography.titleLarge)
            AnimatedTravelPath(Modifier.weight(1f).padding(start = 16.dp))
        }
        samples.filter { it.city in journal.bookmarks }.forEach { sample ->
            SampleRow(sample) { openPlan(sample) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.home_saved_description), Modifier.weight(1f))
            TextButton(onClick = onViewTrips, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.home_open_trips))
            }
        }
    }
}

@Composable
internal fun TripsScreen(
    state: TripsUiState,
    journal: JournalPreferences,
    open: (Sample) -> Unit,
    add: (String, String, String) -> Unit,
    complete: (String, Boolean) -> Unit,
    saving: Boolean,
    plan: (com.yatra.ai.domain.model.SavedTrip?) -> Unit
) {
    var view by rememberSaveable { mutableStateOf("List") }
    val saved = samples.filter { it.city in journal.bookmarks }
    LazyColumn(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { ScreenTitle(R.string.nav_trips) }
        item { Button({ plan(null) }) { Text("Plan a trip offline") } }
        if (state is TripsUiState.Ready) {
            item { AddJourney(!saving, add) }
            for (done in listOf(false, true)) {
                val group = state.trips.filter { it.completed == done }
                if (group.isNotEmpty()) item { Heading(if (done) "Completed" else "Upcoming") }
                items(group, key = { it.id }) { trip ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Text(trip.title, style = MaterialTheme.typography.titleMedium)
                            Text(trip.destination)
                            if (trip.itinerary != null) OutlinedButton({ plan(trip) }) { Text("Edit itinerary") }
                            TextButton(enabled = !saving, onClick = { complete(trip.id, !done) }) {
                                Text(if (done) "Undo completion" else "Mark completed")
                            }
                        }
                    }
                }
            }
        }
        if (saved.isNotEmpty()) {
            item { Heading("Saved samples") }
            item { Choices(listOf("List", "Timeline"), view) { view = it } }
            items(saved) { sample ->
                SampleRow(sample) { open(sample) }
                if (view == "Timeline") sample.days.forEachIndexed { i, day ->
                    Text("Day ${i + 1}   ·   ${day.title}", Modifier.padding(10.dp))
                    if (i < sample.days.lastIndex) AnimatedTravelPath(Modifier.fillMaxWidth(.4f))
                }
            }
        }
        when (state) {
            TripsUiState.Loading -> item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            TripsUiState.Unavailable -> item {
                Text(stringResource(R.string.trips_load_error), color = MaterialTheme.colorScheme.error)
            }
            is TripsUiState.Ready -> if (state.trips.isEmpty() && saved.isEmpty()) {
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            YatriMascot(Modifier.size(110.dp))
                            Text(stringResource(R.string.trips_empty_title), style = MaterialTheme.typography.titleLarge)
                            Text(stringResource(R.string.trips_empty_description))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ProfileScreen(
    state: TripsUiState,
    preferences: PreferencesUiState,
    onThemeSelected: (ThemePreference) -> Unit,
    onMotionSelected: (Boolean) -> Unit,
    select: (String) -> Unit,
    replay: () -> Unit
) {
    Page {
        val journal = preferences.journal ?: return@Page
        Heading("My travel journal")
        TravelTree(state, passport = true)
        Text("Saved samples · ${journal.bookmarks.size}")
        Text("Favourite landscape", style = MaterialTheme.typography.titleMedium)
        Choices(listOf("All") + samples.map { it.interest }, journal.interest, select)
        TextButton(onClick = replay) { Text("Replay introduction") }
        ScreenTitle(R.string.profile_title)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp).selectableGroup()) {
                Text(stringResource(R.string.profile_appearance), style = MaterialTheme.typography.titleLarge)
                ThemePreference.entries.forEach { option ->
                    val selected = preferences.theme == option
                    val label = when (option) {
                        ThemePreference.System -> R.string.theme_system
                        ThemePreference.Light -> R.string.theme_light
                        ThemePreference.Dark -> R.string.theme_dark
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(
                                selected = selected,
                                enabled = !preferences.saving && !preferences.readFailed,
                                role = Role.RadioButton,
                                onClick = { onThemeSelected(option) }
                            ),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected, onClick = null)
                        Text(stringResource(label))
                    }
                }
            }
        }
        val enabled = !preferences.saving && !preferences.readFailed
        Row(
            Modifier.toggleable(
                value = preferences.reducedMotion,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onMotionSelected
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.reduce_motion), Modifier.weight(1f))
            Switch(checked = preferences.reducedMotion, enabled = enabled, onCheckedChange = null)
        }
        if (preferences.readFailed) {
            Text(stringResource(R.string.theme_read_error), color = MaterialTheme.colorScheme.error)
        }
        if (preferences.saveFailed) {
            Text(stringResource(R.string.theme_save_error), color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
internal fun Page(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content
        )
    }
}

@Composable
private fun ScreenTitle(@StringRes title: Int) {
    Text(stringResource(title), style = MaterialTheme.typography.headlineLarge)
}
