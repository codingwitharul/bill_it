package com.codingwitharul.bill_it.data.repo

import com.codingwitharul.bill_it.data.db.DatabaseHelper
import com.codingwitharul.bill_it.data.networking.ApiClientHelper
import com.codingwitharul.bill_it.data.networking.EndPoints
import com.codingwitharul.bill_it.data.networking.apiEndPoint
import com.codingwitharul.bill_it.data.networking.models.ApiResponse
import com.codingwitharul.bill_it.data.networking.models.ErrorType
import com.codingwitharul.bill_it.data.networking.models.ProductResponse
import com.codingwitharul.bill_it.data.networking.models.getErrorData
import com.codingwitharul.bill_it.data.networking.safeRequest
import com.codingwitharul.bill_it.domain.model.Category
import com.codingwitharul.bill_it.domain.model.Product
import com.codingwitharul.bill_it.domain.repo.ProductRepo
import com.codingwitharul.bill_it.utils.toThrowable
import io.ktor.client.request.setBody
import io.ktor.http.HttpMethod

class ProductRepoImpl(val db: DatabaseHelper, val apiClientHelper: ApiClientHelper): ProductRepo {

    override suspend fun loadLocalData(): ProductResponse? {
        val categories = db.getCategoryList()
        val products = db.getProductList()
        return if (categories.isEmpty() && products.isEmpty()) null else ProductResponse(
            products,
            categories
        )
    }

    override suspend fun fetchData(): Result<ProductResponse> {
        val resp = apiClientHelper.client.safeRequest<ProductResponse, String> {
            apiEndPoint(EndPoints.AppData)
            method = HttpMethod.Get
        }
        return when(resp) {
            is ApiResponse.Error -> {
                Result.failure("Error: ${resp.getErrorData(ErrorType.LOGIN)}".toThrowable())
            }
            is ApiResponse.Success<ProductResponse> -> {
                val data = resp.body
                db.saveCategoryList(data.categoryList)
                db.saveProducts(data.productList)
                Result.success(resp.body)
            }
        }
    }

    override suspend fun addCategory(category: Category) {
        db.saveCategory(category)
    }

    override suspend fun getProductList(category: Category): List<Product> {
        return db.getProductList(category)
    }

    override suspend fun addProduct(product: Product): Result<String> {
        val resp = apiClientHelper.client.safeRequest<String, Product> {
            apiEndPoint(EndPoints.Product)
            method = HttpMethod.Post
            setBody(product)
        }
        return when(resp) {
            ApiResponse.Error.NetworkError -> {
                Result.failure("Network Error".toThrowable())
            }
            is ApiResponse.Success<String> -> {
                Result.success(resp.body)
            }
            is ApiResponse.Error -> {
                Result.failure(resp.getErrorData().message.toThrowable())
            }
        }
    }

    override suspend fun updateProduct(product: Product) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteProduct(id: Int) {
        TODO("Not yet implemented")
    }
}