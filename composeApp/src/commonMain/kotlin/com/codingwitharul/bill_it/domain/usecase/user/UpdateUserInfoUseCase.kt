package com.codingwitharul.bill_it.domain.usecase.user

import com.codingwitharul.bill_it.domain.repo.AuthRepo
import com.codingwitharul.billit.db.UserInfo

class UpdateUserInfoUseCase(private val repo: AuthRepo) {
    suspend operator fun invoke(userInfo: UserInfo): Result<Unit> {
        return repo.updateUserInfo(userInfo)
    }
}