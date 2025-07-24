package com.codingwitharul.bill_it.common.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
internal data class GoogleTokenResponse(
    @SerialName("access_token")
    val accessToken: String,
    @SerialName("expires_in")
    val expiresIn: Int,
    @SerialName("refresh_token")
    val refreshToken: String? = null,
    @SerialName("scope")
    val scope: String,
    @SerialName("token_type")
    val tokenType: String,
    @SerialName("id_token")
    val idToken: String? = null
)

@Serializable
internal data class GoogleUserProfile(
    @SerialName("id")
    val id: String,

    @SerialName("email")
    val email: String,

    @SerialName("verified_email")
    val verifiedEmail: Boolean,

    @SerialName("name")
    val name: String,

    @SerialName("given_name")
    val givenName: String,

    @SerialName("family_name")
    val familyName: String,

    @SerialName("picture")
    val pictureUrl: String // Renamed to pictureUrl for clarity, as it's a URL
)