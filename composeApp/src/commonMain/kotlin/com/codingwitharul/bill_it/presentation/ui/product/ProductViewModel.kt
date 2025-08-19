package com.codingwitharul.bill_it.presentation.ui.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codingwitharul.bill_it.domain.model.Category
import com.codingwitharul.bill_it.domain.model.Product
import com.codingwitharul.bill_it.domain.usecase.category.GetCategoryUseCase
import com.codingwitharul.bill_it.domain.usecase.category.SaveCategoryUseCase
import com.codingwitharul.bill_it.domain.usecase.product.GetProductsUsecase
import com.codingwitharul.bill_it.domain.usecase.product.SaveProductsUsecase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ProductScreenEvent {
    object ProductAddedAndClose : ProductScreenEvent()
    data class ProductAddedFailed(val message: String) : ProductScreenEvent()
    // You can add other events here if needed, e.g., ShowSnackbar(message: String)
}

class ProductViewModel(
    private val addProductUseCase: SaveProductsUsecase,
    private val getProductUseCase: GetProductsUsecase,
    private val getCategoriesUseCase: GetCategoryUseCase,
    private val saveCategoryUseCase: SaveCategoryUseCase
): ViewModel() {

    private val _productFlow = MutableSharedFlow<ProductScreenEvent>()
    val productFlow = _productFlow.asSharedFlow()
    private val _productState = MutableStateFlow(ProductState())
    val productStat = _productState.asStateFlow()

    init {
        getCategories()
    }
    fun addProduct(product: Product) {
        viewModelScope.launch {
            addProductUseCase(product).onSuccess {
                _productFlow.emit(ProductScreenEvent.ProductAddedAndClose)
            }.onFailure {
                _productFlow.emit(ProductScreenEvent.ProductAddedFailed(it.message ?: "Unknown error"))
            }
        }
    }

    fun getCategories() {
        viewModelScope.launch {
            getCategoriesUseCase().onSuccess {
                _productState.value = _productState.value.copy(categories = it)
            }.onFailure {
                _productState.value = _productState.value.copy(error = it.message)
            }
        }
    }

    fun addCategory(category: Category) {
        viewModelScope.launch {
            saveCategoryUseCase(category).onSuccess {
                getCategories()
            }.onFailure {

            }
        }
    }
}

data class ProductState(
    val product: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)