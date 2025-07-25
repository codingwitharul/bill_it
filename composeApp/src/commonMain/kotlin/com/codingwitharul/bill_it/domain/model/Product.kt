package com.codingwitharul.bill_it.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: String,
    val name: String,
    val price: Double,
    val quantity: Int,
    val createdAt: String,
    val updatedAt: String,
    val image: String,
    val category: Category
)

@Serializable
data class Category(
    val id: String,
    val name: String,
    val createdAt: String,
    val updatedAt: String
)