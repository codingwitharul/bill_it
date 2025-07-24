package com.codingwitharul.bill_it.common.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import com.google.firebase.auth.FirebaseAuth

actual class GoogleAuthProvider(val credentialManager: CredentialManager) {
    @Composable
    actual fun getUiProvider(): GoogleAuthenticator {
        val activityContext = LocalContext.current
        return GoogleAuthenticator(credentialManager, activityContext)
    }

    actual suspend fun signOut() {
        FirebaseAuth.getInstance().signOut()
    }
}