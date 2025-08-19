package com.codingwitharul.bill_it.domain.usecase.product

import com.codingwitharul.bill_it.domain.model.Product
import com.codingwitharul.bill_it.domain.repo.ProductRepo

class SaveProductsUsecase(
    val productRepo: ProductRepo
) {

    suspend operator fun invoke(product: Product): Result<String> {
        return try {
            val resp = productRepo.addProduct(product)
            resp.onSuccess {
                productRepo.fetchData()
            }
            resp
        } catch (e: Exception) {
            // Handle error cases
            Result.failure(e)
        }
    }
}
