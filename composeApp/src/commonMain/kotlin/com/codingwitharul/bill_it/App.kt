package com.codingwitharul.bill_it

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.codingwitharul.bill_it.di.appModule
import com.codingwitharul.bill_it.presentation.SharedViewModel
import com.codingwitharul.bill_it.presentation.theme.AppTheme
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.dsl.KoinAppDeclaration


sealed class AppEvent {
    object Logout : AppEvent()
    data class ShowDialog(val message: String) : AppEvent()
}

/**
 * This is the main Composable function for the application.
 * It sets up the Koin dependency injection, handles global app events,
 * and defines the overall theme and navigation structure.
 *
 * @param appEventFlow A [SharedFlow] for emitting and collecting global application events.
 * @param koinAppDeclaration An optional [KoinAppDeclaration] for customizing Koin setup.
 *
 */
@Composable
@Preview
@Preview
fun App(
    appEventFlow: SharedFlow<AppEvent> = MutableSharedFlow(),
    koinAppDeclaration: KoinAppDeclaration? = null
) {
    KoinApplication(application = {
        modules(appModule())
        koinAppDeclaration?.invoke(this)
    }) {
        val mainVm: SharedViewModel = koinInject()

        LaunchedEffect(Unit) {
            appEventFlow.collect {
                when (it) {
                    AppEvent.Logout -> {
                        mainVm.logout()
                    }

                    is AppEvent.ShowDialog -> {

                    }
                }

            }
        }
        AppTheme {
            Router(mainVm)
        }
    }
}