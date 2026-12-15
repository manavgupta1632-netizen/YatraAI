package com.yatra.ai.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.yatra.ai.core.designsystem.LocalReduceMotion
import com.yatra.ai.domain.model.Growth
import com.yatra.ai.domain.model.TravelProgress
import com.yatra.ai.ui.TripsUiState
import java.util.UUID

@Composable
internal fun TravelTree(state: TripsUiState, passport: Boolean = false) {
    if (state !is TripsUiState.Ready) return
    val progress = remember(state) { TravelProgress(state.trips) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val level by animateFloatAsState(progress.growth.ordinal.toFloat(),
        tween(if (LocalReduceMotion.current) 0 else 380), label = "Branches")
    Card(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(92.dp)) {
                val base = Offset(center.x, size.height * .88f)
                val unit = size.width / 100
                drawLine(colors.outline, base - Offset(32 * unit, 0f), base + Offset(32 * unit, 0f),
                    4 * unit, StrokeCap.Round)
                drawCircle(colors.secondary, 6 * unit, base - Offset(0f, 5 * unit))
                val height = (level.coerceAtMost(3f) * 15 + 19) * unit * level.coerceAtMost(1f)
                drawLine(colors.secondary, base, base - Offset(0f, height), 5 * unit, StrokeCap.Round)
                repeat(3) { tier ->
                    val amount = (level - tier).coerceIn(0f, 1f)
                    if (amount > 0) for (side in -1..1 step 2) {
                        val start = base - Offset(0f, height * (tier + 1) / 4)
                        val end = start + Offset(side * (14 + tier * 3) * unit, -17 * unit) * amount
                        drawLine(colors.secondary, start, end, 3 * unit, StrokeCap.Round)
                        drawCircle(if (side < 0) colors.outline else colors.primary, (9 + tier * 4) * amount * unit, end)
                        if (level > 3) drawCircle(colors.secondaryContainer, (level - 3) * 4 * unit, end)
                    }
                }
            }
            Column(Modifier.weight(1f).padding(8.dp)) {
                Text("Travel tree · " + progress.growth.label, style = MaterialTheme.typography.titleMedium)
                Text("${progress.saved} saved · ${progress.completed} completed")
                Text(if (expanded) "Hide milestones" else "View milestones", color = colors.primary)
            }
        }
        if (expanded) Column(Modifier.padding(16.dp)) {
            Text(progress.growth.hint, style = MaterialTheme.typography.titleMedium)
            Text("Add personal journeys in My Trips. Sample bookmarks stay separate.")
            Growth.entries.forEach {
                Text((if (it <= progress.growth) "✓  " else "○  ") + it.label)
            }
        }
    }
    if (passport || expanded) {
        Heading("Regional stamps · ${progress.regions.size}")
        if (progress.regions.isEmpty()) Text("Mark a personal journey complete to collect your first stamp.")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            progress.regions.forEach { region ->
                val stamp = remember(region) { Animatable(.82f) }
                val reduced = LocalReduceMotion.current
                LaunchedEffect(region, reduced) {
                    if (reduced) stamp.snapTo(1f) else stamp.animateTo(1f, tween(240))
                }
                Row(Modifier.graphicsLayer {
                    scaleX = stamp.value
                    scaleY = stamp.value
                }.border(1.dp, colors.primary, CircleShape).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Canvas(Modifier.size(24.dp)) {
                        drawCircle(colors.primary, style = Stroke(1.dp.toPx()))
                        repeat(8) {
                            val angle = it * Math.PI / 4
                            drawLine(colors.primary, center, center + Offset(kotlin.math.cos(angle).toFloat(),
                                kotlin.math.sin(angle).toFloat()) * size.width * .38f, 1.dp.toPx())
                        }
                    }
                    Text(region, Modifier.padding(start = 6.dp), color = colors.primary)
                }
            }
        }
        if (progress.awards.isNotEmpty()) {
            Heading("Achievements")
            progress.awards.forEach { Text("★  " + it) }
        }
    }
}

@Composable
internal fun AddJourney(enabled: Boolean, save: (String, String, String) -> Unit) {
    var visible by rememberSaveable { mutableStateOf(false) }
    Button(onClick = { visible = true }, enabled = enabled) { Text("Add personal journey") }
    if (!visible) return
    var city by rememberSaveable { mutableStateOf("Puri") }
    var title by rememberSaveable { mutableStateOf("") }
    val id = rememberSaveable { UUID.randomUUID().toString() }
    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = { visible = false },
        title = { Text("Personal journey") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Choose a destination")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Puri", "Darjeeling", "Jaipur", "Manali", "Varanasi", "Panaji").forEach { option ->
                        FilterChip(city == option, { city = option }, { Text(option) })
                    }
                }
                OutlinedTextField(title, { title = it.take(70) }, label = { Text("Name (optional)") },
                    placeholder = { Text("Trip to " + city) }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(enabled = enabled, onClick = {
                save(id, title.ifBlank { "Trip to " + city }, city)
                visible = false
            }) { Text("Save journey") }
        },
        dismissButton = { TextButton(onClick = { visible = false }) { Text("Cancel") } }
    )
}
