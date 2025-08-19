package com.codingwitharul.bill_it.data.networking.models

import com.codingwitharul.bill_it.domain.model.Category
import com.codingwitharul.bill_it.domain.model.Product
import kotlinx.serialization.Serializable

@Serializable
data class ProductResponse(
    val productList: List<Product>,
    val categoryList: List<Category>
)