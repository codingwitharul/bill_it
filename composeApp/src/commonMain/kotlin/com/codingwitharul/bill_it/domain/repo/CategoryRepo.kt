package com.codingwitharul.bill_it.domain.repo

import com.codingwitharul.bill_it.domain.model.Category

interface CategoryRepo {
    suspend fun getCategories(): Result<List<Category>>
    suspend fun insertCategory(category: Category): Result<Unit>
    suspend fun deleteCategory(category: Category)
}