package com.codingwitharul.bill_it.common.auth

import androidx.compose.runtime.Composable
import com.codingwitharul.bill_it.data.networking.ApiClientHelper
import com.codingwitharul.bill_it.domain.repo.AuthRepo

actual class GoogleAuthProvider(val oauth: GoogleOAuth) {
    @Composable
    actual fun getUiProvider(): GoogleAuthenticator {
        return GoogleAuthenticator(oauth)
    }

    actual suspend fun signOut() {
    }
}