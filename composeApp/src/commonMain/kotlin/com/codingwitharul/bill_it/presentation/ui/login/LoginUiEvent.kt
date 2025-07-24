package com.codingwitharul.bill_it.presentation.ui.login

import com.codingwitharul.bill_it.common.model.GoogleUser

sealed class LoginUiEvent {
    object OnGoogleLoginClick : LoginUiEvent()
    object OnFacebookLoginClick : LoginUiEvent()
    data class OnOAuthTokenReceived(val data: GoogleUser?) : LoginUiEvent()
    object OnLoginSuccess : LoginUiEvent()
    data class OnLoginError(val error: String) : LoginUiEvent()
}