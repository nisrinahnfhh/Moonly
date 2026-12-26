package com.example.moonly.screen.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.moonly.AppContainer
import com.example.moonly.screen.auth.LoginScreen
import com.example.moonly.screen.auth.RegisterScreen
import com.example.moonly.screen.calendar.CalendarScreen
import com.example.moonly.screen.calendar.StatsScreen
import com.example.moonly.screen.cycle.CycleFormScreen
import com.example.moonly.screen.cycle.CycleListScreen
import com.example.moonly.screen.home.HomeScreen
import com.example.moonly.screen.log.LogFormScreen
import com.example.moonly.screen.log.LogListScreen
import com.example.moonly.screen.profile.ExportScreen
import com.example.moonly.screen.profile.ProfileScreen
import com.example.moonly.screen.reminder.ReminderListScreen
import com.example.moonly.screen.symptom.SymptomListScreen
import com.example.moonly.util.SessionEvents
import com.example.moonly.util.todayString
import kotlinx.coroutines.flow.first

private data class BottomItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Beranda", Icons.Filled.Home),
    BottomItem(Routes.CYCLES, "Siklus", Icons.Filled.DateRange),
    BottomItem(Routes.LOGS, "Log", Icons.Filled.Edit),
    BottomItem(Routes.REMINDERS, "Pengingat", Icons.Filled.Notifications),
    BottomItem(Routes.PROFILE, "Profil", Icons.Filled.Person)
)

private fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun MoonlyNavHost(container: AppContainer) {
    var startRoute by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        startRoute = if (container.tokenStore.isLoggedIn.first()) Routes.HOME else Routes.LOGIN
    }
    val start = startRoute
    if (start == null) return

    val navController = rememberNavController()
    var infoMessage by rememberSaveable { mutableStateOf<String?>(null) }

    // Sesi berakhir (refresh token tidak valid): kembali ke Login
    LaunchedEffect(Unit) {
        SessionEvents.expired.collect {
            navController.navigate(Routes.LOGIN) { popUpTo(0) }
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomItems.any { it.route == currentRoute }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = { navController.navigateTab(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = start,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            // ---------- Autentikasi ----------
            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onGoToRegister = { navController.navigate(Routes.REGISTER) },
                    infoMessage = infoMessage,
                    onInfoShown = { infoMessage = null }
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    onRegisterSuccess = {
                        infoMessage = "Registrasi berhasil, silakan masuk"
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // ---------- Beranda ----------
            composable(Routes.HOME) {
                HomeScreen(
                    onAddCycle = { navController.navigate(Routes.cycleForm()) },
                    onOpenLog = { navController.navigate(Routes.logForm(date = todayString())) },
                    onOpenCalendar = { navController.navigate(Routes.CALENDAR) },
                    onOpenStats = { navController.navigate(Routes.STATS) }
                )
            }

            // ---------- Siklus ----------
            composable(Routes.CYCLES) {
                CycleListScreen(
                    onAdd = { navController.navigate(Routes.cycleForm()) },
                    onEdit = { id -> navController.navigate(Routes.cycleForm(id)) }
                )
            }
            composable(
                route = Routes.CYCLE_FORM,
                arguments = listOf(navArgument("cycleId") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt("cycleId") ?: -1
                CycleFormScreen(
                    cycleId = id.takeIf { it > 0 },
                    onBack = { navController.popBackStack() }
                )
            }

            // ---------- Log harian ----------
            composable(Routes.LOGS) {
                LogListScreen(
                    onAdd = { navController.navigate(Routes.logForm()) },
                    onEdit = { id -> navController.navigate(Routes.logForm(id)) },
                    onOpenSymptoms = { navController.navigate(Routes.SYMPTOMS) }
                )
            }
            composable(
                route = Routes.LOG_FORM,
                arguments = listOf(
                    navArgument("logId") { type = NavType.IntType },
                    navArgument("date") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { entry ->
                val id = entry.arguments?.getInt("logId") ?: -1
                val date = entry.arguments?.getString("date")
                LogFormScreen(
                    logId = id.takeIf { it > 0 },
                    presetDate = date?.takeIf { it.isNotBlank() },
                    onBack = { navController.popBackStack() }
                )
            }

            // ---------- Gejala kustom ----------
            composable(Routes.SYMPTOMS) {
                SymptomListScreen(onBack = { navController.popBackStack() })
            }

            // ---------- Pengingat ----------
            composable(Routes.REMINDERS) {
                ReminderListScreen()
            }

            // ---------- Kalender dan statistik ----------
            composable(Routes.CALENDAR) {
                CalendarScreen(
                    onBack = { navController.popBackStack() },
                    onDateClick = { date -> navController.navigate(Routes.logForm(date = date)) },
                    onOpenStats = { navController.navigate(Routes.STATS) }
                )
            }
            composable(Routes.STATS) {
                StatsScreen(onBack = { navController.popBackStack() })
            }

            // ---------- Profil dan ekspor ----------
            composable(Routes.PROFILE) {
                ProfileScreen(
                    onOpenSymptoms = { navController.navigate(Routes.SYMPTOMS) },
                    onOpenExport = { navController.navigate(Routes.EXPORTS) },
                    onLoggedOut = {
                        navController.navigate(Routes.LOGIN) { popUpTo(0) }
                    }
                )
            }
            composable(Routes.EXPORTS) {
                ExportScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}