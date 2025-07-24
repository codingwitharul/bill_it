package com.codingwitharul.bill_it.common.auth

import com.codingwitharul.bill_it.common.model.GoogleUser
import com.codingwitharul.bill_it.domain.repo.AuthRepo

expect class GoogleAuthenticator {
    suspend fun login(): Result<GoogleUser?>
}