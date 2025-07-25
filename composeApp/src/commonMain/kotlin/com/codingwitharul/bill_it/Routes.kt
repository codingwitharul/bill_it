package com.codingwitharul.bill_it

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.window.core.layout.WindowSizeClass
import com.codingwitharul.bill_it.presentation.MainViewModel
import com.codingwitharul.bill_it.presentation.ui.home.HomeScreen
import com.codingwitharul.bill_it.presentation.ui.login.LoginScreen
import com.codingwitharul.bill_it.presentation.ui.splash.SplashScreen
import multiplatform.network.cmptoast.showToast
import org.koin.compose.koinInject

@Composable
fun Router(windowSizeClass: WindowSizeClass) {
    val navController = rememberNavController()
    val mainVm: MainViewModel = koinInject()

    val data by remember {
        derivedStateOf { mainVm.timerState.value > 30 }
    }
    LaunchedEffect(data) {
        showToast("Timer state is greater than 30")
    }

    NavHost(navController = navController, startDestination = AppRoutes.Splash.route) {
        composable(AppRoutes.Splash.route) {
            SplashScreen { userInfo ->
//                if (userInfo != null) {
//                    if (userInfo.isUserOnBoarded)
//                        navController.toHome()
//                    else
//                        navController.toOnBoardScreen()
//                } else {
                    navController.toLogin()
//                }
            }
        }
        composable(AppRoutes.Login.route) {
            LoginScreen(mainVm) {
                navController.navigate(AppRoutes.Home.route)
            }
        }
        composable(AppRoutes.Home.route) {
            HomeScreen()
        }

        composable(
            route = AppRoutes.OnBoardScreen().route,
            arguments = listOf(navArgument("imagePath") {
                type = NavType.StringType
                nullable = true
            })
        ) {

        }
    }
}


sealed class AppRoutes(val route: String) {
    object Splash : AppRoutes("splash")
    object Login : AppRoutes("login")
    object Pokedex : AppRoutes("pokedex")
    object Booking : AppRoutes("booking")
    object Home : AppRoutes("home")
    data class OnBoardScreen(val imagePath: String? = null) :
        AppRoutes("OnBoardScreen/${imagePath ?: "{imagePath}"}")

}


fun NavController.toBooking(
    popUpToRoute: AppRoutes? = AppRoutes.Booking,
    inclusiveRoute: Boolean = true
) {
    this.navigate(AppRoutes.Booking.route) {
        popUpToRoute?.let {
            popUpTo(popUpToRoute.route) {
                inclusive = inclusiveRoute
            }
        }
        launchSingleTop = true
    }
}


private fun NavHostController.toOnBoardScreen() {
    this.navigate(AppRoutes.OnBoardScreen().route) {
        popUpTo(AppRoutes.Splash.route) {
            inclusive = true
        }
    }
}


fun NavHostController.navigate(routes: AppRoutes) {
    this.navigate(routes.route)
}

fun NavController.toLogin(
    popUpToRoute: AppRoutes? = AppRoutes.Login,
    inclusiveRoute: Boolean = true
) {
    this.navigate(AppRoutes.Login.route) {
        popUpToRoute?.let {
            popUpTo(popUpToRoute.route) {
                inclusive = inclusiveRoute
            }
        }
        launchSingleTop = true
    }
}

fun NavController.toHome(
    replaceRoute: Boolean = true,
    inclusiveRoute: Boolean = true
) {
    this.navigate(AppRoutes.Home.route) {
        if (replaceRoute)
            popUpTo(AppRoutes.Home.route) {
                inclusive = inclusiveRoute
            }
        launchSingleTop = true
    }
}