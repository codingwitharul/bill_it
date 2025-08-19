package com.codingwitharul.bill_it.presentation.ui.login

import com.codingwitharul.bill_it.common.auth.GoogleAuthenticator
import com.codingwitharul.bill_it.common.model.GoogleUser

sealed class LoginUiEvent {
    data class OnGoogleLoginClick(val authenticator: GoogleAuthenticator) : LoginUiEvent()
    object OnFacebookLoginClick : LoginUiEvent()
    data class OnOAuthTokenReceived(val data: GoogleUser?) : LoginUiEvent()
    object OnLoginSuccess : LoginUiEvent()
    data class OnLoginError(val error: String) : LoginUiEvent()
}