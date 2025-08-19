package com.codingwitharul.bill_it.domain.repo

import com.codingwitharul.bill_it.data.networking.models.ProductResponse
import com.codingwitharul.bill_it.domain.model.Category
import com.codingwitharul.bill_it.domain.model.Product

interface ProductRepo {
    suspend fun fetchData(): Result<ProductResponse>
    suspend fun loadLocalData(): ProductResponse?

    suspend fun addCategory(category: Category)

    suspend fun getProductList(category: Category): List<Product>
    suspend fun addProduct(product: Product): Result<String>
    suspend fun updateProduct(product: Product)
    suspend fun deleteProduct(id: Int)
}