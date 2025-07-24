package com.codingwitharul.bill_it.common.auth

import androidx.compose.runtime.Composable
import com.codingwitharul.bill_it.common.auth.GoogleAuthenticator

expect class GoogleAuthProvider {

    @Composable
    fun getUiProvider(): GoogleAuthenticator

    suspend fun signOut()
}