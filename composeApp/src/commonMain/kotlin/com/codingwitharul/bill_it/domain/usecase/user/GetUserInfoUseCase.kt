package com.codingwitharul.bill_it.domain.usecase.user

import com.codingwitharul.bill_it.domain.repo.AuthRepo
import com.codingwitharul.billit.db.UserInfo

class GetUserInfoUseCase(private val repo: AuthRepo) {
    suspend operator fun invoke(): Result<UserInfo> {
        return repo.getSavedUserInfo()
    }
}