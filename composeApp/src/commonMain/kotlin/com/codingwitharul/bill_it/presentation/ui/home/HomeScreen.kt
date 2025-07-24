package com.codingwitharul.bill_it.presentation.ui.home


import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowWidthSizeClass
import com.codingwitharul.bill_it.presentation.ui.home.component.AppBottomBar
import com.codingwitharul.bill_it.presentation.ui.home.component.BottomBarScreen
import com.codingwitharul.bill_it.presentation.ui.home.component.bottomBarScreens
import com.codingwitharul.bill_it.presentation.ui.home.screens.dashboard.DashboardScreen
import com.codingwitharul.bill_it.presentation.ui.home.screens.history.HistoryScreen
import com.codingwitharul.bill_it.presentation.ui.home.screens.profile.ProfileScreen
import org.jetbrains.compose.resources.vectorResource

@Composable
fun HomeScreen() {
    val navController = rememberNavController()
    var currentDestination by rememberSaveable { mutableStateOf(BottomBarScreen.Dashboard.route) }
    val adaptiveInfo = currentWindowAdaptiveInfo()

    val useNavRail =
        adaptiveInfo.windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.EXPANDED

    if (useNavRail) {
        Row(horizontalArrangement = Arrangement.Center) {
            NavigationRail(windowInsets = NavigationRailDefaults.windowInsets) {
                Spacer(Modifier.weight(1f))
                bottomBarScreens.forEach { item ->
                    NavigationRailItem(
                        selected = currentDestination == item.route,
                        onClick = {
                            currentDestination = item.route
                        },
                        icon = {
                            Image(vectorResource(item.icon), contentDescription = item.title)
                        },
                        label = { Text(item.title) }
                    )
                }
                Spacer(Modifier.weight(1f))
            }
            Column(modifier = Modifier.weight(1f)) {
                when (currentDestination) {
                    BottomBarScreen.Dashboard.route -> DashboardScreen(adaptiveInfo.windowSizeClass.windowWidthSizeClass)
                    BottomBarScreen.History.route -> HistoryScreen()
                    BottomBarScreen.Profile.route -> ProfileScreen()
                }
            }
        }
    } else {
        Scaffold(
            bottomBar = {
                AppBottomBar(
                    currentDestination = currentDestination,
                    onItemSelected = { screen ->
                        currentDestination = screen.route
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                )
            }
        ) {
            Box(Modifier.padding(bottom = it.calculateBottomPadding())) {
                NavHost(
                    navController = navController,
                    startDestination = BottomBarScreen.Dashboard.route
                ) {
                    composable(BottomBarScreen.Dashboard.route) { DashboardScreen(adaptiveInfo.windowSizeClass.windowWidthSizeClass) }
                    composable(BottomBarScreen.History.route) { HistoryScreen() }
                    composable(BottomBarScreen.Profile.route) { ProfileScreen() }
                }
            }
        }
    }

}