package com.codingwitharul.bill_it.presentation.ui.login

import com.codingwitharul.billit.db.UserInfo

// UI State
data class LoginUiState(
    val loading: Boolean = false,
    val error: String = "",
    val isLoggedIn: Boolean = false,
    val userInfo: UserInfo? = null
)