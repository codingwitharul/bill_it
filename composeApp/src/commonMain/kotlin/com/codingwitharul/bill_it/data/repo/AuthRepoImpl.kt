package com.codingwitharul.bill_it.data.repo

import com.codingwitharul.bill_it.common.model.GoogleUser
import com.codingwitharul.bill_it.data.db.DatabaseHelper
import com.codingwitharul.bill_it.data.networking.ApiClientHelper
import com.codingwitharul.bill_it.data.networking.EndPoints
import com.codingwitharul.bill_it.data.networking.apiEndPoint
import com.codingwitharul.bill_it.data.networking.models.ApiResponse
import com.codingwitharul.bill_it.data.networking.models.ErrorType
import com.codingwitharul.bill_it.data.networking.models.getErrorData
import com.codingwitharul.bill_it.data.networking.safeRequest
import com.codingwitharul.bill_it.data.toUserInfo
import com.codingwitharul.bill_it.domain.repo.AuthRepo
import com.codingwitharul.bill_it.utils.toThrowable
import com.codingwitharul.billit.db.UserInfo
import io.ktor.client.request.setBody
import io.ktor.http.HttpMethod

class AuthRepoImpl(val db: DatabaseHelper, val apiClientHelper: ApiClientHelper) : AuthRepo {

    override suspend fun loginWithOAuthOnServer(user: GoogleUser): Result<UserInfo> {
        val resp = apiClientHelper.client.safeRequest<GoogleUser, GoogleUser> {
            apiEndPoint(EndPoints.Auth)
            method = HttpMethod.Post
            setBody(user)
        }
        return when(resp) {
            is ApiResponse.Error -> {
                Result.failure("Error: ${resp.getErrorData(ErrorType.LOGIN)}".toThrowable())
            }
            is ApiResponse.Success<GoogleUser> -> {
                val userInfo = resp.body.toUserInfo()
                db.saveUserInfo(userInfo)
                Result.success(userInfo)
            }
        }
    }

    override suspend fun logout(userInfo: UserInfo): Result<Unit> {
        db.deleteUserInfo(userInfo)
        return Result.success(Unit)
    }

    override suspend fun getSavedUserInfo(): Result<UserInfo> {
        val user = db.getActiveUserInfo()
        if (user == null) {
            return Result.failure("No user found".toThrowable())
        } else {
            return Result.success(user)
        }
    }

    override suspend fun updateUserInfo(userInfo: UserInfo): Result<Unit> {
        db.updateUserInfo(userInfo)
        return Result.success(Unit)
    }


    override suspend fun sendVerificationCode(phone: String): Result<String> {
        // TODO: Implement with Firebase SDK in platform-specific code
        return Result.failure(NotImplementedError("Platform-specific implementation required"))
    }

    override suspend fun verifyCode(verificationId: String, code: String): Result<Unit> {
        // TODO: Implement with Firebase SDK in platform-specific code
        return Result.failure(NotImplementedError("Platform-specific implementation required"))
    }

}
