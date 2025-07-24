package com.codingwitharul.bill_it.domain.repo

import com.codingwitharul.bill_it.common.model.GoogleUser
import com.codingwitharul.billit.db.UserInfo

interface AuthRepo {
    suspend fun sendVerificationCode(phone: String): Result<String> // returns verificationId
    suspend fun verifyCode(verificationId: String, code: String): Result<Unit>
    suspend fun loginWithOAuthOnServer(user: GoogleUser): Result<UserInfo>
    suspend fun getSavedUserInfo(): Result<UserInfo>
    suspend fun updateOnBoardInfo(isOnBoarded: Boolean): Result<Unit>
}