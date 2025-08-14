package com.codingwitharul.bill_it.domain.usecase.auth

import com.codingwitharul.bill_it.domain.repo.AuthRepo
import com.codingwitharul.billit.db.UserInfo

class LogoutUseCase(private val repo: AuthRepo) {
    suspend operator fun invoke(googleUser: UserInfo): Result<Unit> {
        return repo.logout(googleUser)
    }
}