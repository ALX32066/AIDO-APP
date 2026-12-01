package com.aido.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aido.app.ui.components.GlassBottomBar
import com.aido.app.ui.components.LogoMark
import com.aido.app.ui.components.NavTab
import com.aido.app.ui.screens.AddScheduleScreen
import com.aido.app.ui.screens.DetailScreen
import com.aido.app.ui.screens.HealthScreen
import com.aido.app.ui.screens.HistoryScreen
import com.aido.app.ui.screens.HomeScreen
import com.aido.app.ui.screens.MedicationScreen
import com.aido.app.ui.screens.SettingsScreen
import com.aido.app.ui.theme.AidoColors
import com.aido.app.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay

private object Routes {
    const val HOME = "home"
    const val MEDICINE = "medicine"
    const val HEALTH = "health"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val ADD_SCHEDULE = "add_schedule"
    const val DETAIL = "detail/{title}"
    fun detail(title: String) = "detail/${android.net.Uri.encode(title)}"
}

private val Tabs = listOf(
    NavTab(Routes.HOME, "Home", Icons.Outlined.Home, Icons.Rounded.Home),
    NavTab(Routes.MEDICINE, "Medicine", Icons.Outlined.Medication, Icons.Rounded.Medication),
    NavTab(Routes.HEALTH, "Health", Icons.Outlined.FavoriteBorder, Icons.Rounded.Favorite),
    NavTab(Routes.HISTORY, "History", Icons.AutoMirrored.Outlined.Article, Icons.AutoMirrored.Rounded.Article),
    NavTab(Routes.SETTINGS, "Settings", Icons.Outlined.Settings, Icons.Rounded.Settings),
)

private fun NavController.navigateTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
fun AidoApp(appVm: AppViewModel) {
    RequestAppPermissions()

    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tabIndex = Tabs.indexOfFirst { it.route == route }
    val showBar = tabIndex >= 0
    val lastTab = remember { intArrayOf(0) }
    if (tabIndex >= 0) lastTab[0] = tabIndex

    val reduce = LocalReduceMotion.current
    val ms = if (reduce) 0 else 220

    val sosTriggered by ServiceLocator.mqttManager.sosTriggered.collectAsStateWithLifecycle()

    var showSplash by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1800)
        showSplash = false
    }

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(AidoColors.Pearl, AidoColors.PearlDeep)))
        ) {
            NavHost(
                navController = nav,
                startDestination = Routes.HOME,
                modifier = Modifier.fillMaxSize(),
                enterTransition = { fadeIn(tween(ms)) + slideInVertically(tween(ms)) { if (reduce) 0 else it / 40 } },
                exitTransition = { fadeOut(tween(ms / 2)) },
                popEnterTransition = { fadeIn(tween(ms)) },
                popExitTransition = { fadeOut(tween(ms / 2)) + slideOutVertically(tween(ms)) { if (reduce) 0 else it / 40 } },
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        appVm,
                        onViewSchedule = { nav.navigateTab(Routes.MEDICINE) },
                        onOpenHealth = { nav.navigateTab(Routes.HEALTH) },
                        onOpenProfile = { nav.navigateTab(Routes.SETTINGS) },
                        onOpenDetail = { nav.navigate(Routes.detail(it)) },
                    )
                }
                composable(Routes.MEDICINE) { MedicationScreen(appVm, onAddSchedule = { nav.navigate(Routes.ADD_SCHEDULE) }) }
                composable(Routes.HEALTH) { HealthScreen(appVm) }
                composable(Routes.HISTORY) { HistoryScreen(appVm) }
                composable(Routes.SETTINGS) { SettingsScreen(appVm, onOpenDetail = { nav.navigate(Routes.detail(it)) }) }
                composable(Routes.ADD_SCHEDULE) {
                    val vm: AddScheduleViewModel = viewModel(factory = AddScheduleViewModel.Factory)
                    AddScheduleScreen(appVm, vm, onBack = { nav.popBackStack() })
                }
                composable(Routes.DETAIL) { e: NavBackStackEntry ->
                    DetailScreen(e.arguments?.getString("title").orEmpty(), appVm, onBack = { nav.popBackStack() })
                }
            }
        }

        AnimatedVisibility(
            visible = showBar && !showSplash,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(tween(ms)) { if (reduce) 0 else it } + fadeIn(tween(ms)),
            exit = slideOutVertically(tween(ms)) { if (reduce) 0 else it } + fadeOut(tween(ms)),
        ) {
            GlassBottomBar(
                tabs = Tabs,
                selectedIndex = lastTab[0],
                onSelect = { i -> if (i != tabIndex) nav.navigateTab(Tabs[i].route) },
            )
        }

        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(),
            exit = fadeOut(tween(400)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(AidoColors.Pearl, AidoColors.PearlDeep))),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    LogoMark(130.dp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "AIDO",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 4.sp,
                        ),
                        color = AidoColors.Navy,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Care that never forgets",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal,
                        ),
                        color = AidoColors.NavySoft,
                    )
                }
            }
        }

        if (sosTriggered) {
            AlertDialog(
                onDismissRequest = { /* un-dismissible by clicking outside */ },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.PriorityHigh, null, tint = AidoColors.Danger)
                        Spacer(Modifier.width(8.dp))
                        Text("🚨 Hardware SOS Alert!", style = MaterialTheme.typography.headlineSmall, color = AidoColors.Danger)
                    }
                },
                text = {
                    Text(
                        "Emergency SOS button triggered on ESP32 device! Please check patient immediately.",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                },
                confirmButton = {
                    TextButton(onClick = { 
                        ServiceLocator.mqttManager.dismissSos()
                        // Stop remote ESP32 physical alarm when user acknowledges in-app
                        ServiceLocator.mqttManager.publishCommand("STOP_EMERGENCY")
                    }) {
                        Text("Acknowledge & Stop Alarm", color = AidoColors.Danger, style = MaterialTheme.typography.labelLarge)
                    }
                },
                containerColor = Color.White,
            )
        }
    }
}

@Composable
private fun RequestAppPermissions() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    LaunchedEffect(Unit) {
        val permissionsToRequest = mutableListOf<String>()

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(android.Manifest.permission.POST_NOTIFICATIONS)
            }
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.READ_MEDIA_IMAGES
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(android.Manifest.permission.READ_MEDIA_IMAGES)
            }
        } else {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.READ_EXTERNAL_STORAGE
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(android.Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }

        if (permissionsToRequest.isNotEmpty()) {
            permissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }
}
