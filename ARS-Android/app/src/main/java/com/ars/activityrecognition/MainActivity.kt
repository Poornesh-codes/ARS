package com.ars.activityrecognition

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ars.activityrecognition.ui.ArsViewModel
import com.ars.activityrecognition.ui.screens.AboutScreen
import com.ars.activityrecognition.ui.screens.AnalyticsScreen
import com.ars.activityrecognition.ui.screens.HistoryScreen
import com.ars.activityrecognition.ui.screens.HomeScreen
import com.ars.activityrecognition.ui.screens.LiveScreen
import com.ars.activityrecognition.ui.theme.ArsAccentCyan
import com.ars.activityrecognition.ui.theme.ArsBgCard
import com.ars.activityrecognition.ui.theme.ArsBgPrimary
import com.ars.activityrecognition.ui.theme.ArsTextPrimary
import com.ars.activityrecognition.ui.theme.ArsTextSecondary
import com.ars.activityrecognition.ui.theme.ArsTheme

sealed class ArsDestination(val route: String, val label: String, val icon: ImageVector) {
    data object Home : ArsDestination("home", "Home", Icons.Rounded.Home)
    data object Live : ArsDestination("live", "Live", Icons.Rounded.Sensors)
    data object Analytics : ArsDestination("analytics", "Analytics", Icons.Rounded.Analytics)
    data object History : ArsDestination("history", "History", Icons.Rounded.History)
    data object About : ArsDestination("about", "About", Icons.Rounded.Info)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ArsTheme {
                ArsApp()
            }
        }
    }
}

@Composable
fun ArsApp(viewModel: ArsViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.updatePermissionState(granted)
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
            viewModel.updatePermissionState(granted)
            if (!granted) {
                permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
            }
        }
    }

    val destinations = listOf(
        ArsDestination.Home,
        ArsDestination.Live,
        ArsDestination.Analytics,
        ArsDestination.History,
        ArsDestination.About
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = ArsBgPrimary,
        bottomBar = {
            NavigationBar(containerColor = ArsBgCard) {
                destinations.forEach { dest ->
                    val selected = currentRoute == dest.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(ArsDestination.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ArsAccentCyan,
                            selectedTextColor = ArsAccentCyan,
                            unselectedIconColor = ArsTextSecondary,
                            unselectedTextColor = ArsTextSecondary,
                            indicatorColor = ArsAccentCyan.copy(alpha = 0.14f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ArsDestination.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ArsDestination.Home.route) {
                HomeScreen(
                    uiState = uiState,
                    totalSessionsCount = sessions.size,
                    onStartClick = { viewModel.startRecognition() },
                    onStopClick = { viewModel.stopRecognition() },
                    onNavigateToAnalytics = {
                        navController.navigate(ArsDestination.Analytics.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToHistory = {
                        navController.navigate(ArsDestination.History.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(ArsDestination.Live.route) {
                LiveScreen(uiState = uiState)
            }
            composable(ArsDestination.Analytics.route) {
                AnalyticsScreen(sessions = sessions)
            }
            composable(ArsDestination.History.route) {
                HistoryScreen(
                    sessions = sessions,
                    onDeleteSession = { viewModel.deleteSession(it) },
                    onLoadPredictions = { viewModel.loadSessionPredictions(it) }
                )
            }
            composable(ArsDestination.About.route) {
                AboutScreen()
            }
        }
    }
}
