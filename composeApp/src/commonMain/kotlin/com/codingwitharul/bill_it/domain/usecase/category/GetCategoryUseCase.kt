package com.codingwitharul.bill_it.domain.usecase.category


import com.codingwitharul.bill_it.domain.model.Category
import com.codingwitharul.bill_it.domain.repo.CategoryRepo


class GetCategoryUseCase(private val repo: CategoryRepo) {
    suspend operator fun invoke(): Result<List<Category>> {
        return repo.getCategories()
    }
}