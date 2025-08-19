package com.codingwitharul.bill_it.domain.usecase.product

import androidx.compose.runtime.mutableStateOf
import com.codingwitharul.bill_it.data.networking.models.ProductResponse
import com.codingwitharul.bill_it.domain.repo.ProductRepo
import com.codingwitharul.bill_it.utils.toThrowable
import io.github.aakira.napier.Napier
import kotlinx.datetime.LocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class GetProductsUsecase(
    val productRepo: ProductRepo
) {
    private val cache = mutableStateOf<ProductResponse?>(null)
    private val lastUpdateTime: LocalDateTime? = null
    private var cacheExpiryTime: Long = 3600000 // 1 hour in milliseconds

    @OptIn(ExperimentalTime::class)
    suspend operator fun invoke(categoryId: Long? = null, searchQuery: String? = null): Result<ProductResponse?> {
        return try {
            // Check if local data is available
            val localProducts = productRepo.loadLocalData()
            val now = Clock.System.now()
            if (cache.value != null && cache.value?.productList?.isNotEmpty() == true && lastUpdateTime != null &&
                now.epochSeconds.minus(lastUpdateTime.second) < cacheExpiryTime
            ) {
                Napier.i("Send from cache")
                return Result.success(cache.value)
            }
            if (localProducts != null && localProducts.productList.isNotEmpty()) {
                Result.success(localProducts)
            } else {
                val serverProducts = productRepo.fetchData()
                if (serverProducts.isSuccess) {
                    val data = serverProducts.getOrNull()
                    if (data != null) {
                        cache.value = data
                    }
                    Result.success(cache.value)
                } else {
                    if (cache.value?.productList?.isNotEmpty() == true)
                        Result.success(cache.value)
                    else
                        Result.failure("Server Data not found".toThrowable())
                }
            }
        } catch (e: Exception) {
            // Handle error cases
            Result.failure(e)
        }
    }
}
