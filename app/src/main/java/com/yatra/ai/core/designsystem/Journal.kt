package com.yatra.ai.core.designsystem

import android.animation.ValueAnimator
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.yatra.ai.R
import com.yatra.ai.ui.theme.YatraAITheme
import kotlin.math.sin
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.graphics.Color

internal val LocalReduceMotion = compositionLocalOf { false }

@Composable
internal fun YatriMascot(modifier: Modifier = Modifier, animate: Boolean = true) {
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val active = animate && lifecycle == Lifecycle.State.RESUMED && !LocalReduceMotion.current &&
        ValueAnimator.areAnimatorsEnabled()
    val lift = if (active) {
        rememberInfiniteTransition(label = "Yatri").animateFloat(
            initialValue = 0f,
            targetValue = -3f,
            animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
            label = "Breathing"
        )
    } else null
    Image(
        painterResource(R.drawable.yatri),
        contentDescription = stringResource(R.string.yatri),
        modifier = modifier.graphicsLayer { translationY = (lift?.value ?: 0f).dp.toPx() }
    )
}

@Composable
internal fun currentHour(): Int {
    val owner = LocalLifecycleOwner.current
    val hour by produceState(java.time.LocalTime.now().hour, owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                value = java.time.LocalTime.now().hour
                kotlinx.coroutines.delay(60_000)
            }
        }
    }
    return hour
}

@Composable
internal fun ValleyCover(hour: Int = java.time.LocalTime.now().hour) {
    Box(Modifier.fillMaxWidth().aspectRatio(1.9f).clip(MaterialTheme.shapes.medium)) {
        Image(
            painterResource(R.drawable.tea_valley),
            stringResource(R.string.valley),
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop
        )
        Sky(hour, Modifier.matchParentSize())
        YatriMascot(Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 6.dp)
            .fillMaxHeight(.54f).aspectRatio(1f))
    }
}

@Composable
internal fun AnimatedTravelPath(modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.primary
    val accent = MaterialTheme.colorScheme.tertiaryContainer
    val reduced = LocalReduceMotion.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(reduced) {
        if (reduced) progress.snapTo(1f) else progress.animateTo(1f, tween(360))
    }
    Canvas(modifier.height(32.dp)) {
        val steps = (size.width / 9.dp.toPx()).toInt().coerceAtLeast(2)
        for (i in 0..(steps * progress.value).toInt()) {
            val fraction = i.toFloat() / steps
            val point = Offset(5.dp.toPx() + (size.width - 10.dp.toPx()) * fraction,
                center.y + sin(fraction * 6.28f) * 7.dp.toPx())
            if (i == steps) {
                drawCircle(ink, 5.dp.toPx(), point)
                drawCircle(accent, 3.dp.toPx(), point)
            } else drawCircle(ink, 1.5.dp.toPx(), point)
        }
    }
}

@Composable
internal fun AdventureButton(onClick: () -> Unit) {
    Button(onClick, Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
        Icon(painterResource(R.drawable.ic_assistant), null)
        Spacer(Modifier.width(10.dp))
        Text(stringResource(R.string.home_plan_trip))
    }
}

@Preview(showBackground = true, widthDp = 380)
@Composable
private fun CoverPreview() {
    YatraAITheme { ValleyCover() }
}

@Preview(showBackground = true)
@Composable
private fun CompanionPreview() {
    YatraAITheme { YatriMascot(Modifier.size(100.dp)) }
}

@Composable
private fun Sky(hour: Int, modifier: Modifier) {
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val night = hour !in 5..18
    val motion = lifecycle == Lifecycle.State.RESUMED && !LocalReduceMotion.current &&
        ValueAnimator.areAnimatorsEnabled()
    val phase = if (motion) rememberInfiniteTransition(label = "Sky").animateFloat(
        0f, 1f, infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Reverse),
        label = "Breeze"
    ) else null
    val tint = when (hour) {
        in 5..9 -> Color(0x18FFB552)
        in 10..16 -> Color.Transparent
        in 17..18 -> Color(0x52E66032)
        else -> Color(0xB50A203B)
    }
    Canvas(modifier.graphicsLayer { }) {
        drawRect(tint)
        val t = phase?.value ?: 0f
        val w = size.width
        val h = size.height
        if (night) {
            drawCircle(Color(0xFFFFF5CF), h * .052f, Offset(w * .5f, h * .106f))
            repeat(19) { i ->
                val pulse = sin(i + t * 16f)
                val point = Offset(w * (.05f + i * 37 % 90 / 100f), h * (.48f + i * 23 % 48 / 100f + pulse * .025f))
                drawCircle(Color(0xFFF4CE72).copy(alpha = .62f + pulse * .34f), 1.6.dp.toPx(), point)
                drawCircle(Color(0x22F4CE72), 4.dp.toPx(), point)
            }
        } else if (hour in 10..16) {
            repeat(2) { i ->
                val x = w * (.17f + .48f * i + t * .13f)
                val y = h * (.13f - i * .05f)
                for (j in -1..1) drawCircle(Color(0xA6FFFFFF), h * (if (j == 0) .039f else .025f),
                    Offset(x + j * h * .041f, y))
            }
        } else {
            repeat(3) { i ->
                val p = Offset(w * (.26f + .35f * t + .05f * i), h * (.13f + .04f * (i % 2)))
                for (side in -1..1 step 2) drawLine(Color(0xFF19332B), p,
                    p + Offset(side * 5.dp.toPx(), (-2 + sin(t * 32)).dp.toPx()), 1.4.dp.toPx())
            }
        }
    }
}
