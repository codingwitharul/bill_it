package com.codingwitharul.bill_it.presentation.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codingwitharul.bill_it.common.auth.GoogleAuthenticator
import com.codingwitharul.bill_it.domain.usecase.auth.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(private val loginUseCase: LoginUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()
    fun onEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.OnGoogleLoginClick -> {
                loginWithGoogle(event.authenticator)
            }
            is LoginUiEvent.OnFacebookLoginClick -> {
                loginWithFacebook()
            }
            is LoginUiEvent.OnOAuthTokenReceived -> {
                _uiState.value = _uiState.value.copy(loading = true, error = "")
                viewModelScope.launch {
                    if (event.data != null) {
                        val result = loginUseCase(event.data)
                        result.onSuccess {
                            _uiState.value = _uiState.value.copy(loading = false, isLoggedIn = true, userInfo = result.getOrNull())
                        }.onFailure {
                            _uiState.value = _uiState.value.copy(loading = false, error = result.exceptionOrNull()?.message ?: "Server login failed")
                        }
                    } else {
                        _uiState.value = _uiState.value.copy(loading = false, error = "Google login failed")
                    }
                }
            }
            is LoginUiEvent.OnLoginSuccess -> {
                _uiState.value = _uiState.value.copy(loading = false, isLoggedIn = true, error = "")
            }
            is LoginUiEvent.OnLoginError -> {
                _uiState.value = _uiState.value.copy(loading = false, error = event.error)
            }
        }
    }

    private fun loginWithGoogle(authenticator: GoogleAuthenticator) {
        _uiState.value = _uiState.value.copy(loading = true, error = "")
        viewModelScope.launch {
            val result = authenticator.login()
            result.onSuccess {
                onEvent(LoginUiEvent.OnOAuthTokenReceived(result.getOrNull()))
            }.onFailure {
                onEvent(
                    LoginUiEvent.OnLoginError(
                        result.exceptionOrNull()?.message ?: "Google login failed"
                    )
                )
                _uiState.value = _uiState.value.copy(loading = false)
            }
        }
    }

    private fun loginWithFacebook() {
        _uiState.value = _uiState.value.copy(loading = true, error = "")
        viewModelScope.launch {
            // On success, get accessToken and call:
            // onEvent(LoginUiEvent.OnOAuthTokenReceived("facebook", accessToken))
            _uiState.value = _uiState.value.copy(loading = false)
        }
    }
} 