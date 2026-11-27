package com.bassemfetsi.jgrade.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppRoot(state: AppState, vm: AppViewModel) {
    val nav = rememberNavController()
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
    // The navigation graph is built once; destinations read the latest data through this state.
    val current by rememberUpdatedState(state)
    val open: (String) -> Unit = remember(nav) { { nav.navigate(it) { launchSingleTop = true } } }
    val back: () -> Unit = remember(nav) { { nav.popBackStack() } }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        NavHost(
            nav, startDestination = "home",
            modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding(),
        ) {
            composable("home") {
                HomeScreen(current, { open("spec/$it") }, { open("settings") })
            }
            composable("settings") { SettingsScreen(current, vm, back) }
            composable("spec/{id}") { entry ->
                val spec = current.specialization(entry.arguments?.getString("id").orEmpty())
                if (spec != null) SpecializationScreen(current, spec, { open("year/${spec.id}/$it") }, back)
            }
            composable("year/{id}/{year}") { entry ->
                val spec = current.specialization(entry.arguments?.getString("id").orEmpty())
                val year = entry.arguments?.getString("year")?.toIntOrNull()
                if (spec != null && year != null && year in spec.years) YearScreen(current, spec, year, vm, back)
            }
        }
    }
}
