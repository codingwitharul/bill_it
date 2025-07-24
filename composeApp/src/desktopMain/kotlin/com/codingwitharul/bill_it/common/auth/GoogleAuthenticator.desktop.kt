package com.codingwitharul.bill_it.common.auth

import com.codingwitharul.bill_it.common.model.GoogleUser
import com.codingwitharul.bill_it.data.networking.ApiClientHelper
import com.codingwitharul.bill_it.domain.repo.AuthRepo
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.sun.org.apache.xpath.internal.operations.Plus
import io.github.aakira.napier.Napier
import kotlinx.coroutines.runBlocking
import java.awt.Desktop
import java.net.URI


actual class GoogleAuthenticator(val googleOAuth: GoogleOAuth) {

    actual suspend fun login(): Result<GoogleUser?> {
        return runBlocking {
            val tokenJson = googleOAuth.authenticate()
            Napier.e("TOken Json: $tokenJson")
            Result.success(tokenJson)
        }
    }
}