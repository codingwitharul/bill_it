package com.codingwitharul.bill_it.common.auth

import com.codingwitharul.bill_it.common.model.GoogleUser
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope


actual class GoogleAuthenticator(val googleOAuth: GoogleOAuthDesktop) {

    actual suspend fun login(): Result<GoogleUser?> {
        return coroutineScope {
            val result = async {
                googleOAuth.authenticate()
            }
            result.await()
        }
    }
}