package com.codingwitharul.bill_it.presentation

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codingwitharul.bill_it.domain.usecase.auth.LogoutUseCase
import com.codingwitharul.bill_it.domain.usecase.user.GetUserInfoUseCase
import com.codingwitharul.bill_it.domain.usecase.user.UpdateUserInfoUseCase
import com.codingwitharul.billit.db.UserInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AppEvent {
    object OnLogout : AppEvent()
    data class ShowToast(val message: String) : AppEvent()
    data class ShowDialog(val message: String) : AppEvent()
}

class SharedViewModel(
    val getUserInfo: GetUserInfoUseCase,
    val updateUserInfoUseCase: UpdateUserInfoUseCase,
    val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _event = MutableStateFlow<AppEvent?>(null)
    val event = _event.asStateFlow()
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

    fun logout() {
        viewModelScope.launch {
            userInfo.value?.let {
                logoutUseCase(it).onSuccess {
                    _userInfo.value = null
                    _event.emit(AppEvent.OnLogout)
                }.onFailure {
                    _event.emit(AppEvent.ShowToast("Logout failed"))
                }
            }
        }
    }

    fun updateOnBoardStatus() {
        viewModelScope.launch {
            userInfo.value?.let {
                val newState = it.copy(isUserOnBoarded = true)
                updateUserInfoUseCase(newState)
                _userInfo.value = newState
            }
        }
    }


    fun setUserInfo(userInfo: UserInfo?) {
        print("UserInfo $userInfo")
        _userInfo.value = userInfo
    }
}