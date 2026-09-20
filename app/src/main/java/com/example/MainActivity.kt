package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.FluidViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: FluidViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FluidMotionTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: "clock"

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = DeepOceanNavy,
                    bottomBar = {
                        NavigationBar(
                            containerColor = NavBackgroundDark,
                            contentColor = TextPrimaryWhite,
                            modifier = Modifier
                                .testTag("main_navigation_bar")
                                .navigationBarsPadding()
                        ) {
                            listOf(
                                NavItem("clock", "Clock", Icons.Default.AccessTime),
                                NavItem("isp", "ISP Hub", Icons.Default.Wifi),
                                NavItem("enigma", "Enigma", Icons.Default.Lock),
                                NavItem("beats", "Beats", Icons.Default.MusicNote),
                                NavItem("jewel", "Jewel", Icons.Default.Diamond)
                            ).forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (currentRoute != item.route) {
                                            navController.navigate(item.route) {
                                                popUpTo("clock") { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                            tint = if (selected) OceanCyan else TextMutedGray
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selected) OceanCyan else TextMutedGray
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = CardBorderNavy
                                    ),
                                    modifier = Modifier.testTag("nav_${item.route}")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "clock",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("clock") {
                            ClockScreen(viewModel = viewModel)
                        }
                        composable("isp") {
                            IspScreen(viewModel = viewModel)
                        }
                        composable("enigma") {
                            EnigmaScreen(viewModel = viewModel)
                        }
                        composable("beats") {
                            BeatStudioScreen(viewModel = viewModel)
                        }
                        composable("jewel") {
                            JewelHubScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

private data class NavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
