package com.codingwitharul.bill_it.data.db

import com.codingwitharul.bill_it.data.networking.models.ProductResponse
import com.codingwitharul.bill_it.db.BillItDb
import com.codingwitharul.bill_it.domain.model.Category
import com.codingwitharul.bill_it.domain.model.Product
import com.codingwitharul.billit.db.UserInfo

class DatabaseHelper(val database: BillItDb) {

    private val userInfoQueries = database.userInfoQueries
    private val categoryQueries = database.categoryQueries
    private val productQueries = database.productQueries

    fun saveUserInfo(user: UserInfo) {
        userInfoQueries.transaction {
            userInfoQueries.insertUser(
                userId = user.userId,
                userName = user.userName,
                email = user.email,
                phoneNumber = user.phoneNumber,
                photoUri = user.photoUri,
                authToken = user.authToken,
                providerId = user.providerId,
                displayName = user.displayName,
                bio = user.bio,
                dateOfBirth = user.dateOfBirth,
                lastLoginAt = user.lastLoginAt,
                isLoggedIn = true
            )
        }
    }

    fun getActiveUserInfo():  UserInfo? {
        return userInfoQueries.getLoggedInUser().executeAsOneOrNull()
    }

    fun updateUserInfo(isUserOnBoarded: Boolean) {
        userInfoQueries.transaction {
            userInfoQueries.updateUserOnBoardStatus(isUserOnBoarded)
        }
    }

    fun addCategory(category: Category) {
        categoryQueries.transaction {
            categoryQueries.insertCategory(
                categoryName = category.name,
                description = category.description
            )
        }
    }

    suspend fun getCategoryList(): List<Category> {
        return categoryQueries.getAllCategories().executeAsList().map {
            it.toCategory()
        }
    }

    fun getProductList(category: Category? = null): List<Product> {
        return if (category == null) {
            productQueries.getAllProducts()
        } else {
            productQueries.getProductsByCategoryId(category.id)
        }.executeAsList().map {
            it.toProduct(category?.id ?: -1)
        }
    }

    fun saveCategoryList(categories: List<Category>) {
        categoryQueries.transaction {
            categoryQueries.cleanCategories()
            categories.forEach { category ->
                categoryQueries.insertCategoryWithId(
                    categoryId = category.id,
                    categoryName = category.name,
                    description = category.description
                )
            }
        }
    }

    fun saveCategory(category: Category) {
        categoryQueries.transaction {
            categoryQueries.insertCategory(
                categoryName = category.name,
                description = category.description
            )
        }
    }

    suspend fun saveProducts(products: List<Product>) {
        productQueries.transaction {
            productQueries.cleanProduct()
            products.forEach { product ->
                productQueries.insertProduct(
                    productName = product.name,
                    price = product.price,
                    stockQuantity = product.quantity,
                    imagePath = product.image,
                    productDescription = product.description,
                    fk_categoryId = product.category
                )
            }
        }
    }

    fun saveProduct(product: Product) {

    }
}

fun com.codingwitharul.billit.db.Category.toCategory(): Category {
    return Category(
        id = this.categoryId,
        name = categoryName,
        description = description
    )
}

fun com.codingwitharul.billit.db.Product.toProduct(category: Long): Product {
    return Product(
        id = this.productId,
        name = this.productName,
        price = this.price,
        quantity = this.stockQuantity,
        image = this.imagePath ?: "",
        description = this.productDescription,
        createdAt = "",
        category = category
    )
}