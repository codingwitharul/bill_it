package com.codingwitharul.bill_it.common.auth

import androidx.compose.runtime.Composable

actual class GoogleAuthProvider() {
    @Composable
    actual fun getUiProvider(): GoogleAuthenticator = GoogleAuthenticator()


    actual suspend fun signOut() {
//        fireabse or custom signOut
    }
}