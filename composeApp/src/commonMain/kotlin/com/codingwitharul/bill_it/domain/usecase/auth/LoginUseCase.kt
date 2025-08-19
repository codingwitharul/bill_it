package com.codingwitharul.bill_it.domain.usecase.auth

import com.codingwitharul.bill_it.common.model.GoogleUser
import com.codingwitharul.bill_it.domain.repo.AuthRepo
import com.codingwitharul.billit.db.UserInfo

class LoginUseCase(private val repo: AuthRepo) {
    suspend operator fun invoke(googleUser: GoogleUser): Result<UserInfo> {
        return repo.loginWithOAuthOnServer(googleUser)
    }
}