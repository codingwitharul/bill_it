package com.codingwitharul.bill_it.domain.usecase.category

import com.codingwitharul.bill_it.domain.model.Category
import com.codingwitharul.bill_it.domain.repo.CategoryRepo

class SaveCategoryUseCase(val repo: CategoryRepo) {
    suspend operator fun invoke(category: Category): Result<Unit> {
        return repo.insertCategory(category)
    }

}