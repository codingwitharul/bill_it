package com.codingwitharul.bill_it.presentation.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codingwitharul.bill_it.domain.model.Bill
import com.codingwitharul.bill_it.domain.model.DashboardInfo
//import com.codingwitharul.bill_it.domain.model.User
//import com.codingwitharul.bill_it.domain.use_case.GetBillHistoryUseCase
//import com.codingwitharul.bill_it.domain.use_case.GetDashboardInfoUseCase
//import com.codingwitharul.bill_it.domain.use_case.GetUserProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class HomeViewModel(
   /* private val getBillHistoryUseCase: GetBillHistoryUseCase,
    private val getDashboardInfoUseCase: GetDashboardInfoUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase*/
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            try {
//                val bills = getBillHistoryUseCase()
//                val dashboardInfo = getDashboardInfoUseCase()
//                val userProfile = getUserProfileUseCase()
//                _uiState.value = HomeUiState.Success(bills, dashboardInfo, userProfile)
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message ?: "An unknown error occurred")
            }
        }
    }

    fun refreshData() {
        loadData()
    }
}

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val bills: List<Bill>, val dashboardInfo: DashboardInfo) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}


