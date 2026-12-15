package com.yatra.ai.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.yatra.ai.core.designsystem.AnimatedTravelPath

@Composable
internal fun Heading(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge)
}

@Composable
internal fun Photo(sample: Sample, modifier: Modifier) {
    Image(painterResource(sample.photo), sample.city, modifier.clip(MaterialTheme.shapes.medium),
        contentScale = ContentScale.Crop)
}

@Composable
internal fun SampleRow(sample: Sample, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Photo(sample, Modifier.size(76.dp))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(sample.city, style = MaterialTheme.typography.titleMedium)
                Text("${sample.days.size} days · ${rupees(sample.total)}")
            }
            Text("›", style = MaterialTheme.typography.headlineLarge)
        }
    }
}

@Composable
internal fun Choices(options: List<String>, selected: String, select: (String) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(selected == option, onClick = { select(option) }, label = { Text(option) })
        }
    }
}

@Composable
internal fun Discovery(interest: String, select: (String) -> Unit, open: (Sample) -> Unit) {
    Heading("Explore India")
    Choices(listOf("All") + samples.map { it.interest }, interest, select)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        samples.filter { interest == "All" || it.interest == interest }.forEach { place ->
            Card(onClick = { open(place) }, modifier = Modifier.width(205.dp)) {
                Photo(place, Modifier.fillMaxWidth().height(132.dp))
                Column(Modifier.padding(14.dp)) {
                    Text(place.city, style = MaterialTheme.typography.titleMedium)
                    Text(place.state)
                }
            }
        }
    }
}

@Composable
internal fun PlacePage(
    place: Sample,
    itinerary: Boolean,
    bookmarked: Boolean,
    toggle: () -> Unit,
    openPlan: () -> Unit,
    ask: () -> Unit
) {
    Page {
        Text("${place.state}  /  ${place.interest}", color = MaterialTheme.colorScheme.primary)
        Text(place.city, style = MaterialTheme.typography.displaySmall)
        Photo(place, Modifier.fillMaxWidth().aspectRatio(2f))
        if (!itinerary) Text(place.description)
        Text("Sample · ${place.days.size} days · ${rupees(place.total)} per person",
            style = MaterialTheme.typography.titleMedium)
        if (itinerary) {
            OutlinedButton(onClick = toggle) { Text(if (bookmarked) "Remove from journal" else "Save to journal") }
            place.days.forEachIndexed { index, day ->
                var expanded by rememberSaveable { mutableStateOf(index == 0) }
                Card(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Day ${index + 1}  ·  ${day.title}  ${if (expanded) "−" else "+"}",
                            style = MaterialTheme.typography.titleMedium)
                        if (expanded) {
                            Text("09:00   " + day.morning)
                            AnimatedTravelPath(Modifier.fillMaxWidth(.5f))
                            Text("16:00   " + day.evening)
                        }
                    }
                }
            }
            Heading("Budget per person")
            place.costs.forEach { (label, cost) ->
                Row {
                    Text(label, Modifier.weight(1f))
                    Text(rupees(cost))
                }
            }
            HorizontalDivider()
            Heading("Total   ${rupees(place.total)}")
            Text("Illustrative costs from the first stop. Travel to that starting point is extra.")
        } else {
            Button(onClick = openPlan, modifier = Modifier.fillMaxWidth()) { Text("View itinerary") }
        }
        OutlinedButton(onClick = ask, modifier = Modifier.fillMaxWidth()) { Text("Ask Yatri about ${place.city}") }
        Text("Photo · ${place.credit} · resized", style = MaterialTheme.typography.bodyMedium)
        val links = LocalUriHandler.current
        Row {
            TextButton(onClick = { links.openUri("https://commons.wikimedia.org/wiki/File:" + place.source) }) {
                Text("Original photo")
            }
            TextButton(onClick = { links.openUri("https://creativecommons.org/${place.license}/") }) {
                Text("Licence")
            }
        }
    }
}
