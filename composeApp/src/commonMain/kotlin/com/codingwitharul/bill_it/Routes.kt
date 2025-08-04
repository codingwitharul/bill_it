package com.codingwitharul.bill_it

import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.navigation.toRoute
import androidx.window.core.layout.WindowSizeClass
import com.codingwitharul.bill_it.presentation.SharedViewModel
import com.codingwitharul.bill_it.presentation.ui.home.HomeScreen
import com.codingwitharul.bill_it.presentation.ui.login.LoginScreen
import com.codingwitharul.bill_it.presentation.ui.product.AddProductScreen
import com.codingwitharul.bill_it.presentation.ui.splash.SplashScreen
import kotlinx.serialization.Serializable
import multiplatform.network.cmptoast.showToast
import org.koin.compose.koinInject

@Serializable
object SplashRoute

@Serializable
object LoginRoute

@Serializable
object HomeRoute

@Serializable
data class ProductRoute(val isNewProduct: Boolean = false)

@Composable
fun Router(windowSizeClass: WindowSizeClass) {
    val navController = rememberNavController()
    val mainVm: SharedViewModel = koinInject()

    val data by remember {
        derivedStateOf { mainVm.timerState.value > 30 }
    }
    LaunchedEffect(data) {
        showToast("Timer state is greater than 30")
    }
    NavHost(navController = navController, startDestination = AppRoutes.Splash) {

        composable<AppRoutes.Splash> {
            SplashScreen { userInfo ->
                if (userInfo != null) {
                    if (userInfo.isUserOnBoarded)
                        navController.toHome()
                    else
                        navController.toOnBoardScreen()
                } else {
                    navController.toLogin()
                }
            }
        }
        composable<AppRoutes.Login> {
            LoginScreen(mainVm) {
                navController.navigate(AppRoutes.Home)
            }
        }
        composable<AppRoutes.Home> {
            HomeScreen { isNewProduct ->
                navController.navigate(AppRoutes.Product(isNewProduct))
            }
        }

        composable<AppRoutes.Product>(
            enterTransition = {
                slideInVertically(initialOffsetY = { it })
            },

            exitTransition = {
                slideOutVertically(targetOffsetY = { it })
            }
        ) { backStackEntry ->
            val data = backStackEntry.toRoute<AppRoutes.Product>()
            AddProductScreen(navController, data.isNewProduct)
        }

        composable<AppRoutes.OnBoardScreen> {

        }
    }
}

@Serializable
sealed class AppRoutes {
    @Serializable
    object Splash : AppRoutes()
    @Serializable
    object Login : AppRoutes()

    @Serializable
    object Booking : AppRoutes()
    @Serializable
    object Home : AppRoutes()

    @Serializable
    data class Product(val isNewProduct: Boolean = false): AppRoutes()
    @Serializable
    data class OnBoardScreen(val imagePath: String? = null) : AppRoutes()
}


fun NavController.toBooking(
    popUpToRoute: AppRoutes? = AppRoutes.Booking,
    inclusiveRoute: Boolean = true
) {
    this.navigate(AppRoutes.Booking) {
        popUpToRoute?.let {
            popUpTo(popUpToRoute) {
                inclusive = inclusiveRoute
            }
        }
        launchSingleTop = true
    }
}


private fun NavHostController.toOnBoardScreen() {
    this.navigate(AppRoutes.OnBoardScreen()) {
        popUpTo(AppRoutes.Splash) {
            inclusive = true
        }
    }
}


fun NavHostController.navigate(routes: AppRoutes) {
    this.navigate(routes)
}

fun NavController.toLogin(
    popUpToRoute: AppRoutes? = AppRoutes.Login,
    inclusiveRoute: Boolean = true
) {
    this.navigate(LoginRoute) {
        popUpToRoute?.let {
            popUpTo(LoginRoute) {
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
    this.navigate(AppRoutes.Home) {
        if (replaceRoute)
            popUpTo(AppRoutes.Home) {
                inclusive = inclusiveRoute
            }
        launchSingleTop = true
    }
}