package com.codingwitharul.bill_it.presentation.ui.home


import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowWidthSizeClass
import bill_it.composeapp.generated.resources.Res
import bill_it.composeapp.generated.resources.setting2
import com.codingwitharul.bill_it.presentation.components.AnimatedNavigationBar
import com.codingwitharul.bill_it.presentation.theme.PrimaryBackground
import com.codingwitharul.bill_it.presentation.ui.home.component.BottomBarScreen
import com.codingwitharul.bill_it.presentation.ui.home.component.bottomBarScreens
import com.codingwitharul.bill_it.presentation.ui.home.screens.bill.BillScreen
import com.codingwitharul.bill_it.presentation.ui.home.screens.dashboard.DashboardScreen
import com.codingwitharul.bill_it.presentation.ui.home.screens.history.HistoryScreen
import com.codingwitharul.bill_it.presentation.ui.home.screens.profile.ProfileScreen
import org.jetbrains.compose.resources.vectorResource

@Composable
fun HomeScreen(onRouteToProduct: (newProduct: Boolean) -> Unit) {
    val navController = rememberNavController()
    var currentDestination by rememberSaveable { mutableStateOf(BottomBarScreen.Dashboard.route) }
    val adaptiveInfo = currentWindowAdaptiveInfo()

    val useNavRail =
        adaptiveInfo.windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.EXPANDED

    Scaffold(
        containerColor = PrimaryBackground,
        floatingActionButtonPosition = FabPosition.End,
        bottomBar = {
            if (useNavRail.not())
                AnimatedNavigationBar(
                    buttons = bottomBarScreens,
                    barColor = MaterialTheme.colorScheme.primary,
                    circleColor = MaterialTheme.colorScheme.primary,
                    selectedColor = Color.White,
                    unselectedColor = Color.LightGray,
                ) { screen ->
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                }
        }
    ) {
        if (useNavRail) {
            Row(horizontalArrangement = Arrangement.Center) {
                NavigationRail(windowInsets = NavigationRailDefaults.windowInsets) {
                    bottomBarScreens.forEach { item ->
                        NavigationRailItem(
                            selected = currentDestination == item.route,
                            onClick = {
                                currentDestination = item.route
                            },
                            modifier = Modifier.padding(vertical = 8.dp),
                            icon = {
                                Image(vectorResource(item.icon), contentDescription = item.title, modifier = Modifier.size(32.dp))
                            },
                            colors = NavigationRailItemDefaults.colors(),
                            label = { Text(item.title) }
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = {  }) {
                        Icon(imageVector = vectorResource(Res.drawable.setting2), contentDescription = "Settings")
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    when (currentDestination) {
                        BottomBarScreen.Bill.route -> BillScreen(adaptiveInfo.windowSizeClass.windowWidthSizeClass, navController, onRouteToProduct)
                        BottomBarScreen.Dashboard.route -> DashboardScreen(adaptiveInfo.windowSizeClass.windowWidthSizeClass)
                        BottomBarScreen.History.route -> HistoryScreen()
                        BottomBarScreen.Profile.route -> ProfileScreen()
                    }
                }
            }
        } else {
            Box(Modifier.padding(bottom = it.calculateBottomPadding())) {
                NavHost(
                    navController = navController,
                    startDestination = BottomBarScreen.Bill.route
                ) {
                    composable(BottomBarScreen.Bill.route) { BillScreen(adaptiveInfo.windowSizeClass.windowWidthSizeClass, navController, onRouteToProduct) }
                    composable(BottomBarScreen.Dashboard.route) { DashboardScreen(adaptiveInfo.windowSizeClass.windowWidthSizeClass) }
                    composable(BottomBarScreen.History.route) { HistoryScreen() }
                    composable(BottomBarScreen.Profile.route) { ProfileScreen() }
                }
            }
        }
    }
}