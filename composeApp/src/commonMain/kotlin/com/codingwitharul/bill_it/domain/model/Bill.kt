package com.codingwitharul.bill_it.domain.model

data class Bill(
    val id: String,
    val products: List<Product>,
    val totalAmount: Double,
    val createdAt: String,
    val paidAt: String?,
)

