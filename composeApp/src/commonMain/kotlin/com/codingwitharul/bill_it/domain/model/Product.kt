package com.codingwitharul.bill_it.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: Long? = null,
    val name: String,
    val price: Double,
    val quantity: Long,
    val image: String,
    val category: Long,
    val createdAt:String,
    val description: String?
)

@Serializable
data class Category(
    val id: Long,
    val name: String,
    val description: String?
)

val defaultCategory
    get() = Category(-1, "All", "All products")