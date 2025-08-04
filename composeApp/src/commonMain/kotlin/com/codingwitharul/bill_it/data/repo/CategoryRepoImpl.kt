package com.codingwitharul.bill_it.data.repo

import androidx.compose.ui.geometry.Rect
import com.codingwitharul.bill_it.data.db.DatabaseHelper
import com.codingwitharul.bill_it.data.networking.ApiClientHelper
import com.codingwitharul.bill_it.domain.model.Category
import com.codingwitharul.bill_it.domain.repo.CategoryRepo

class CategoryRepoImpl(val db: DatabaseHelper, val apiClientHelper: ApiClientHelper): CategoryRepo {
    override suspend fun getCategories(): Result<List<Category>> {
        return Result.success(db.getCategoryList())
    }

    override suspend fun insertCategory(category: Category): Result<Unit> {
        db.addCategory(category)
        return Result.success(Unit)
    }

    override suspend fun deleteCategory(category: Category) {

    }
}