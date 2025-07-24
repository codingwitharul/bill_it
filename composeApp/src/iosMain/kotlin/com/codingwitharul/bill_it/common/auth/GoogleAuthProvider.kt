package com.codingwitharul.bill_it.common.auth

import androidx.compose.runtime.Composable

actual class GoogleAuthProvider {
    @Composable
    actual fun getUiProvider(): GoogleAuthenticator = GoogleAuthenticator(scope)


    actual suspend fun signOut() {

    }
}