package com.codingwitharul.bill_it.presentation

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codingwitharul.bill_it.domain.usecase.GetUserInfoUseCase
import com.codingwitharul.billit.db.UserInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SharedViewModel(val getUserInfo: GetUserInfoUseCase) : ViewModel() {

    private val _timerState = mutableStateOf<Long>(0L)
    val timerState: State<Long> = _timerState // For timer logic, not used in this example

    private val _userInfo = MutableStateFlow<UserInfo?>(null)
    val userInfo = _userInfo.asStateFlow()

    init {
        fetchUserInfo()
    }

    private fun fetchUserInfo() {
        viewModelScope.launch {
            getUserInfo().onSuccess {
                setUserInfo(it)
            }.onFailure {
                setUserInfo(null)
            }
        }
    }


    fun setUserInfo(userInfo: UserInfo?) {
        print("UserInfo $userInfo")
        _userInfo.value = userInfo
    }
}