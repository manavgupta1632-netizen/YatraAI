package com.yatra.ai.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.yatra.ai.core.designsystem.*

@Composable
internal fun TreeIllustration(modifier: Modifier, progress: Float = 1f) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier) {
        val unit = size.minDimension
        val base = center + Offset(0f, unit * .39f)
        val top = base - Offset(0f, unit * .56f * progress)
        drawCircle(colors.secondary, unit * .045f, base)
        drawLine(colors.secondary, base, top, unit * .055f)
        for (i in -1..1) {
            val crown = top + Offset(i * unit * .17f, (if (i == 0) -.06f else .09f) * unit) * progress
            drawCircle(if (i == -1) colors.outline else colors.primary, unit * .195f * progress, crown)
        }
        for (i in -1..1) {
            val branch = top + Offset(i * unit * .17f, (if (i == 0) -.06f else .09f) * unit) * progress
            drawLine(colors.secondary, base + (top - base) * .64f, branch, unit * .029f * progress)
            drawCircle(colors.secondaryContainer, unit * .035f * progress, branch)
        }
    }
}

@Composable
internal fun Welcome(failed: Boolean, finish: () -> Unit) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(index > 0) { index-- }
    val reduced = LocalReduceMotion.current
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.safeDrawingPadding()) {
            Page {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Yatra AI", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = finish) { Text("Skip") }
                }
                AnimatedContent(index, transitionSpec = {
                    if (reduced) EnterTransition.None togetherWith ExitTransition.None
                    else fadeIn(tween(240)) togetherWith fadeOut(tween(150))
                }, label = "Journal pages") { page ->
                    val reveal = remember { Animatable(if (reduced) 1f else 0f) }
                    LaunchedEffect(Unit) { reveal.animateTo(1f, tween(400)) }
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Box(Modifier.fillMaxWidth().aspectRatio(1.65f), contentAlignment = Alignment.Center) {
                            when (page) {
                                0 -> Box(Modifier.scale(.96f + reveal.value * .04f)) { ValleyCover() }
                                1 -> MapIllustration(reveal.value)
                                else -> {
                                    TreeIllustration(Modifier.fillMaxSize(), reveal.value)
                                    YatriMascot(Modifier.align(Alignment.BottomEnd).fillMaxHeight(.55f).aspectRatio(1f))
                                }
                            }
                        }
                        Text(listOf("Discover India", "Plan your adventure", "Grow your journey")[page],
                            style = MaterialTheme.typography.displaySmall)
                        Text(listOf(
                            "Meet Yatri, your red panda guide to tea hills, coastal villages and the Pink City.",
                            "Pick a place and try a sample conversation. Follow the daily trail and see where each rupee goes.",
                            "Bookmark sample routes for offline reading. Your journal starts with the first place you save."
                        )[page], style = MaterialTheme.typography.bodyLarge)
                    }
                }
                if (index == 2) ModelPanel()
                if (index != 1) AnimatedTravelPath(Modifier.fillMaxWidth())
                else Spacer(Modifier.height(32.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (index > 0) TextButton(onClick = { index-- }) { Text("Back") }
                    Text("${index + 1} / 3", Modifier.weight(1f).padding(8.dp))
                    Button(onClick = { if (index == 2) finish() else index++ }) {
                        Text(if (index == 2) "Start exploring" else "Next")
                    }
                }
                if (failed) Text("Could not save your preference. Try again.", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun MapIllustration(progress: Float) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth(.85f * progress).fillMaxHeight(.8f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val fold = size.width / 3
            for (i in 0..2) {
                val y = if (i == 1) 0f else size.height * .15f
                val x = fold * i
                val path = Path().apply {
                    moveTo(x, y)
                    lineTo(x + fold, size.height * .15f - y)
                    lineTo(x + fold, size.height - y)
                    lineTo(x, size.height * .85f + y)
                    close()
                }
                drawPath(path, if (i == 1) colors.secondaryContainer else colors.primaryContainer)
                val peak = Offset(x + fold * .5f, size.height * (if (i == 1) .65f else .28f))
                val radius = minOf(fold * .2f, size.height * .12f)
                val mountain = Path().apply {
                    moveTo(peak.x, peak.y - radius)
                    lineTo(peak.x + radius, peak.y + radius)
                    lineTo(peak.x - radius, peak.y + radius)
                    close()
                }
                drawPath(mountain, colors.primary)
            }
        }
        AnimatedTravelPath(Modifier.fillMaxWidth(.8f))
    }
}
