package com.codingwitharul.bill_it.presentation.ui.home.component


import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import bill_it.composeapp.generated.resources.Res
import bill_it.composeapp.generated.resources.bell
import bill_it.composeapp.generated.resources.home
import bill_it.composeapp.generated.resources.payment
import bill_it.composeapp.generated.resources.profile
import bill_it.composeapp.generated.resources.search

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

sealed class BottomBarScreen(
    val route: String,
    val title: String,
    val icon: DrawableResource
) {
    object Bill : BottomBarScreen("Bill", "Bill", Res.drawable.bell)
    object Dashboard : BottomBarScreen("dashboard", "Dashboard", Res.drawable.home)
    object History : BottomBarScreen("history", "History", Res.drawable.search)
    object Profile : BottomBarScreen("profile", "Profile", Res.drawable.profile)
}

val bottomBarScreens = listOf(
    BottomBarScreen.Bill,
    BottomBarScreen.Dashboard,
    BottomBarScreen.History,
    BottomBarScreen.Profile
)

@Composable
fun AppBottomBar(
    currentDestination: String?,
    onItemSelected: (BottomBarScreen) -> Unit
) {
    NavigationBar {
        bottomBarScreens.forEach { screen ->
            NavigationBarItem(
                selected = currentDestination == screen.route,
                onClick = { onItemSelected(screen) },
                icon = { Icon(painterResource(screen.icon), contentDescription = screen.title) },
                label = { Text(screen.title) }
            )
        }
    }
}

@Preview()
@Composable
fun AppBottomBarPreview() {
    var currentRoute by remember { mutableIntStateOf(0) }
    AppBottomBar(
        currentDestination = bottomBarScreens[currentRoute].route,
        onItemSelected = { route -> currentRoute = bottomBarScreens.indexOfFirst { it == route } }
    )
}