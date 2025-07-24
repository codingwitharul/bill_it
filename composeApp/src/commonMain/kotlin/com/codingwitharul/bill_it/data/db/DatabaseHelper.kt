package com.codingwitharul.bill_it.data.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.codingwitharul.bill_it.db.BillItDb
import com.codingwitharul.billit.db.UserInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DatabaseHelper(val database: BillItDb) {

    private val userInfoQueries = database.userInfoQueries

    fun saveUserInfo(user: UserInfo) {
        userInfoQueries.transaction {
            userInfoQueries.insertUser(
                userId = user.userId,
                userName = user.userName,
                email = user.email,
                phoneNumber = user.phoneNumber,
                photoUri = user.photoUri,
                authToken = user.authToken,
                providerId = user.providerId,
                displayName = user.displayName,
                bio = user.bio,
                dateOfBirth = user.dateOfBirth,
                lastLoginAt = user.lastLoginAt,
                isLoggedIn = true
            )
        }
    }

    fun getActiveUserInfo():  UserInfo? {
        return userInfoQueries.getLoggedInUser().executeAsOneOrNull()
    }

    fun updateUserInfo(isUserOnBoarded: Boolean) {
        userInfoQueries.transaction {
            userInfoQueries.updateUserOnBoardStatus(isUserOnBoarded)
        }
    }
}