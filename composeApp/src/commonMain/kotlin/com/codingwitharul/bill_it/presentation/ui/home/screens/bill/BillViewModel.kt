package com.codingwitharul.bill_it.presentation.ui.home.screens.bill

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codingwitharul.bill_it.domain.model.Category
import com.codingwitharul.bill_it.domain.model.Product
import com.codingwitharul.bill_it.domain.usecase.category.SaveCategoryUseCase
import com.codingwitharul.bill_it.domain.usecase.product.GetProductsUsecase
import com.codingwitharul.bill_it.domain.usecase.product.SaveProductsUsecase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BillViewModel(
    val getProductsUseCase: GetProductsUsecase
) : ViewModel() {


    private val _billState = MutableStateFlow(BillState())
    val billState = _billState.asStateFlow()

    var loading: Boolean
        set(value) {
            _billState.value =_billState.value.copy(isLoading = value)
        }
        get() = _billState.value.isLoading

    init {
        sendEvent(BillEvent.LoadData)
    }

    fun sendEvent(event: BillEvent) {
        when (event) {
            is BillEvent.LoadData -> loadData()
            else -> {}
        }
    }

    fun loadData() {
        viewModelScope.launch {
            loading = true
            getProductsUseCase().onSuccess { data ->
                if (data != null) {
                    _billState.value = billState.value.copy(products = data.productList, categories = data.categoryList)
                } else {
                    _billState.value = billState.value.copy(isError = true, errorMessage = "Something went wrong")
                }
                loading = false
            }.onFailure {
                loading = false
                _billState.value = billState.value.copy(isError = true, errorMessage = "Something went wrong")
            }
        }
    }
}

data class BillState(
    val products: List<Product>? = null,
    val categories: List<Category>? = null,
    val isError: Boolean = false,
    val errorMessage: String = "",
    val isLoading: Boolean = false
)

sealed class BillEvent {
    object LoadData: BillEvent()
    data class AddProduct(val product: Product): BillEvent()
    data class RemoveProduct(val product: Product): BillEvent()
    data class UpdateProduct(val product: Product): BillEvent()
    data class AddCategory(val category: Category): BillEvent()
    data class RemoveCategory(val category: Category): BillEvent()
    data class UpdateCategory(val category: Category): BillEvent()
}