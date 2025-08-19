package com.codingwitharul.bill_it.common.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GoogleUser(
    val token: String,
    val uid: String,
    val name: String?,
    @SerialName("picture")
    val profilePictureUrl: String?,
    val email: String? = null,
    val phoneNumber: String? = null,
    val familyName: String? = null,
    val givenName: String? = null
)