package com.codingwitharul.bill_it.data

import com.codingwitharul.bill_it.common.model.GoogleUser
import com.codingwitharul.billit.db.UserInfo
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
fun GoogleUser.toUserInfo(): UserInfo {
    val data = this

    val now = Clock.System.now().epochSeconds
    return UserInfo(
        userId = data.uid,
        userName = data.name,
        email = data.email,
        phoneNumber = data.phoneNumber,
        photoUri = data.profilePictureUrl,
        authToken = data.token,
        providerId = "google",
        displayName = data.name,
        bio = null,
        dateOfBirth = null,
        lastLoginAt = now,
        createdAt = now,
        updatedAt = now,
        isLoggedIn = true,
        isUserOnBoarded = false
    )
}