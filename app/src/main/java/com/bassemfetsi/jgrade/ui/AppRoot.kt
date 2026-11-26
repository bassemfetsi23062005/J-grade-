package com.bassemfetsi.jgrade.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bassemfetsi.jgrade.R

@Composable
fun SplashScreen() {
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(600)) }
    Box(Modifier.fillMaxSize().background(Navy), contentAlignment = Alignment.Center) {
        Column(
            Modifier.alpha(appear.value).scale(0.92f + 0.08f * appear.value),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(R.drawable.ic_logo_foreground), null, Modifier.size(150.dp))
            Text("J-GRADE", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Text(stringResource(R.string.tagline), color = Gold)
        }
        Text(
            stringResource(R.string.developed_by),
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(24.dp),
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

private data class Tab(val route: String, val label: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppRoot(state: AppState, vm: AppViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val message by vm.message.collectAsStateWithLifecycle()
    LaunchedEffect(message) {
        message?.let {
            val text = context.getString(it)
            snackbar.showSnackbar(text)
            vm.messageShown()
        }
    }
    val tabs = listOf(
        Tab("home", R.string.nav_home, Icons.Filled.Home),
        Tab("grades", R.string.nav_grades, Icons.AutoMirrored.Filled.List),
        Tab("results", R.string.nav_results, Icons.Filled.DateRange),
        Tab("settings", R.string.nav_settings, Icons.Filled.Settings),
    )
    // The navigation graph is built once; destinations read the latest data through this state.
    val current by rememberUpdatedState(state)
    val openSemester: (String) -> Unit =
        remember(nav) { { nav.navigate("semester/$it") { launchSingleTop = true } } }
    val openSpec: (String) -> Unit =
        remember(nav) { { nav.navigate("spec/$it") { launchSingleTop = true } } }
    val openTab: (String) -> Unit = remember(nav) {
        { target ->
            if (target == "home") nav.popBackStack("home", inclusive = false)
            else nav.navigate(target) {
                popUpTo("home")
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            // Hidden while typing, to leave room for the fields and results.
            if (!WindowInsets.isImeVisible) NavigationBar {
                tabs.forEach { tab ->
                    val selected = route == tab.route ||
                        (tab.route == "home" && tabs.none { it.route == route })
                    NavigationBarItem(
                        selected = selected,
                        onClick = { openTab(tab.route) },
                        icon = { Icon(tab.icon, null) },
                        label = { Text(stringResource(tab.label), maxLines = 1) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            nav, startDestination = "home",
            modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding(),
        ) {
            composable("home") { HomeScreen(current, openSpec, openSemester) }
            composable("grades") { MyGradesScreen(current, openSemester) { openTab("home") } }
            composable("results") { ResultsScreen(current, vm) }
            composable("settings") { SettingsScreen(current, vm) }
            composable("spec/{id}") { back ->
                val spec = current.specialization(back.arguments?.getString("id").orEmpty())
                if (spec != null) SpecializationScreen(current, spec, vm, openSemester) { nav.popBackStack() }
            }
            composable("semester/{id}") { back ->
                val semester = current.semester(back.arguments?.getString("id").orEmpty())
                if (semester != null) SemesterScreen(current, semester, vm) { nav.popBackStack() }
            }
        }
    }
}
