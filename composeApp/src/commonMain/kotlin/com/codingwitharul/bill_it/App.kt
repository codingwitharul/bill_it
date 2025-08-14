package com.codingwitharul.bill_it

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.codingwitharul.bill_it.di.appModule
import com.codingwitharul.bill_it.presentation.SharedViewModel
import com.codingwitharul.bill_it.presentation.theme.AppTheme
import kotlinx.coroutines.flow.SharedFlow
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.dsl.KoinAppDeclaration


sealed class AppEvent {
    object Logout : AppEvent()
    data class ShowDialog(val message: String) : AppEvent()
}

@Composable
@Preview
@Preview
fun App(
    appEventFlow: SharedFlow<AppEvent>,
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