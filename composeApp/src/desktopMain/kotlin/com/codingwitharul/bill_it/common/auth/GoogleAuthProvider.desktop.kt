package com.codingwitharul.bill_it.common.auth

import androidx.compose.runtime.Composable

actual class GoogleAuthProvider(val oauth: GoogleOAuthDesktop) {
    @Composable
    actual fun getUiProvider(): GoogleAuthenticator {
        return GoogleAuthenticator(oauth)
    }

    actual suspend fun signOut() {
//        custom signOut
    }
}