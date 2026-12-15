package com.yatra.ai.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.yatra.ai.core.designsystem.LocalReduceMotion
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yatra.ai.R
import com.yatra.ai.domain.model.ThemePreference
import com.yatra.ai.ui.screens.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.*
import androidx.compose.animation.core.Animatable


private enum class Destination(
    val route: String,
    @field:StringRes val title: Int,
    @field:DrawableRes val icon: Int
) {
    Home("home", R.string.nav_home, R.drawable.ic_home),
    Assistant("assistant", R.string.nav_assistant, R.drawable.ic_assistant),
    Trips("trips", R.string.nav_trips, R.drawable.ic_trips),
    Profile("profile", R.string.nav_profile, R.drawable.ic_profile)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun YatraApp(
    preferences: PreferencesUiState,
    trips: TripsUiState,
    history: DemoHistory,
    planner: TripPlanner,
    addJourney: (String, String, String) -> Unit,
    setCompleted: (String, Boolean) -> Unit,
    onThemeSelected: (ThemePreference) -> Unit,
    onMotionSelected: (Boolean) -> Unit,
    finishWelcome: () -> Unit,
    select: (String) -> Unit,
    toggle: (String) -> Unit
) = CompositionLocalProvider(LocalReduceMotion provides preferences.reducedMotion) {
    var launched by rememberSaveable { mutableStateOf(false) }
    val journal = preferences.journal
    if (!launched || journal == null) {
        val growth = remember { Animatable(0f) }
        LaunchedEffect(journal != null) {
            if (journal != null) {
                growth.animateTo(1f, tween(if (preferences.reducedMotion) 0 else 380))
                launched = true
            }
        }
        Surface(Modifier.fillMaxSize()) {
            Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                TreeIllustration(Modifier.size(130.dp), growth.value)
                Text("Yatra AI", style = MaterialTheme.typography.displaySmall)
            }
        }
        return@CompositionLocalProvider
    }
    if (!journal.welcomeSeen) {
        Welcome(preferences.saveFailed) { history.useInstalledModel(); finishWelcome() }
        return@CompositionLocalProvider
    }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val selected = Destination.entries.firstOrNull { it.route == backStackEntry?.destination?.route }
        ?: Destination.Home
    val navigate: (Destination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val route = backStackEntry?.destination?.route
    val detail = route != null && Destination.entries.none { it.route == route }
    val openPlan: (Sample) -> Unit = { navController.navigate("plan/" + it.city) }
    val snackbar = remember { SnackbarHostState() }
    if (planner.visible) com.yatra.ai.ui.screens.PlanEditor(planner)
    LaunchedEffect(preferences.saveFailed) {
        if (preferences.saveFailed) snackbar.showSnackbar("Could not save. Please try again.")
    }
    val compact = LocalConfiguration.current.screenWidthDp / LocalDensity.current.fontScale < 345
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (detail) TextButton(onClick = { navController.popBackStack() }) { Text("‹ Back") }
                Icon(painterResource(R.drawable.ic_home), null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
            }
        },
        bottomBar = {
            if (!detail && !WindowInsets.isImeVisible) NavigationBar(
                modifier = Modifier.navigationBarsPadding().padding(if (compact) 4.dp else 10.dp).clip(MaterialTheme.shapes.large),
                windowInsets = WindowInsets(0)
            ) {
                Destination.entries.forEach { destination ->
                    val scale by animateFloatAsState(
                        if (selected == destination) 1.12f else 1f,
                        tween(if (preferences.reducedMotion) 0 else 200), label = "Tab selection"
                    )
                    NavigationBarItem(
                        selected = selected == destination,
                        alwaysShowLabel = !compact,
                        onClick = { navigate(destination) },
                        icon = {
                            val description = if (compact && selected != destination) stringResource(destination.title) else null
                            Icon(painterResource(destination.icon), description, Modifier.graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            })
                        },
                        label = { Text(stringResource(destination.title)) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            enterTransition = { if (preferences.reducedMotion) EnterTransition.None else fadeIn(tween(170)) },
            exitTransition = { if (preferences.reducedMotion) ExitTransition.None else fadeOut(tween(150)) },
            startDestination = Destination.Home.route,
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
                .wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = 720.dp).fillMaxWidth()
        ) {
            composable(Destination.Home.route) {
                HomeScreen(trips, journal, history, select, { navController.navigate("place/" + it.city) },
                    openPlan = openPlan,
                    onPlanTrip = { navigate(Destination.Assistant) },
                    onViewTrips = { navigate(Destination.Trips) }
                )
            }
            composable(Destination.Assistant.route) {
                AssistantScreen(history, { navController.navigate("history") }, openPlan) { planner.open(question = it) }
            }
            composable("history") {
                HistoryPage(history) { navController.popBackStack() }
            }
            composable(Destination.Trips.route) {
                TripsScreen(trips, journal, openPlan, addJourney, setCompleted, preferences.saving) { planner.open(it) }
            }
            composable(Destination.Profile.route) {
                ProfileScreen(trips, preferences, onThemeSelected, onMotionSelected, select) {
                    navController.navigate("welcome")
                }
            }
            composable("welcome") { Welcome(false) { navController.popBackStack() } }
            listOf("place", "plan").forEach { kind ->
                composable("$kind/{city}") { entry ->
                    val sample = samples.first { it.city == entry.arguments?.getString("city") }
                    PlacePage(sample, kind == "plan", sample.city in journal.bookmarks,
                        toggle = { toggle(sample.city) },
                        openPlan = { openPlan(sample) },
                        ask = {
                            history.open(DemoChat())
                            history.send("Plan a trip to " + sample.city)
                            navController.navigate(Destination.Assistant.route) {
                                popUpTo(Destination.Home.route)
                                launchSingleTop = true
                            }
                        })
                }
            }
        }
    }
}
