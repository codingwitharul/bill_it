package com.codingwitharul.bill_it

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.window.core.layout.WindowSizeClass
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

import bill_it.composeapp.generated.resources.Res
import bill_it.composeapp.generated.resources.compose_multiplatform
import com.codingwitharul.bill_it.di.appModule
import com.codingwitharul.bill_it.presentation.theme.AppTheme
import org.koin.compose.KoinApplication
import org.koin.dsl.KoinAppDeclaration

@Composable
@Preview
@Preview
fun App(
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass,
    koinAppDeclaration: KoinAppDeclaration? = null
) {
    KoinApplication(application = {
        modules(appModule())
        koinAppDeclaration?.invoke(this)
    }) {
        AppTheme {
            Router(windowSizeClass)
        }
    }
}