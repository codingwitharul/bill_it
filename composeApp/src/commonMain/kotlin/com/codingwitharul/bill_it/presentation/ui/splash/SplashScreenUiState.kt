package com.codingwitharul.bill_it.presentation.ui.splash

import com.codingwitharul.billit.db.UserInfo

data class SplashScreenUiState(
    val userInfo: UserInfo?,
    val loading: Boolean = true
)