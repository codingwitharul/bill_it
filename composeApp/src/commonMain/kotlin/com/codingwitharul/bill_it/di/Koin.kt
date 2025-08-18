package com.codingwitharul.bill_it.di

import com.codingwitharul.bill_it.common.DriverFactory
import com.codingwitharul.bill_it.data.db.DatabaseHelper
import com.codingwitharul.bill_it.data.networking.ApiClientHelper
import com.codingwitharul.bill_it.data.repo.AuthRepoImpl
import com.codingwitharul.bill_it.data.repo.CategoryRepoImpl
import com.codingwitharul.bill_it.data.repo.ProductRepoImpl
import com.codingwitharul.bill_it.db.BillItDb
import com.codingwitharul.bill_it.domain.repo.AuthRepo
import com.codingwitharul.bill_it.domain.repo.CategoryRepo
import com.codingwitharul.bill_it.domain.repo.ProductRepo
import com.codingwitharul.bill_it.domain.usecase.auth.LoginUseCase
import com.codingwitharul.bill_it.domain.usecase.auth.LogoutUseCase
import com.codingwitharul.bill_it.domain.usecase.category.GetCategoryUseCase
import com.codingwitharul.bill_it.domain.usecase.category.SaveCategoryUseCase
import com.codingwitharul.bill_it.domain.usecase.product.GetProductsUsecase
import com.codingwitharul.bill_it.domain.usecase.product.SaveProductsUsecase
import com.codingwitharul.bill_it.domain.usecase.user.GetUserInfoUseCase
import com.codingwitharul.bill_it.domain.usecase.user.UpdateUserInfoUseCase
import com.codingwitharul.bill_it.presentation.SharedViewModel
import com.codingwitharul.bill_it.presentation.ui.home.screens.bill.BillViewModel
import com.codingwitharul.bill_it.presentation.ui.login.LoginViewModel
import com.codingwitharul.bill_it.presentation.ui.product.ProductViewModel
import com.codingwitharul.bill_it.presentation.ui.splash.SplashScreenViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val dataModule = module {
    single<DatabaseHelper> {
        DatabaseHelper(BillItDb(get<DriverFactory>().createDriver()))
    }

    single<AuthRepo> {
        AuthRepoImpl(get(), get())
    }
    single<ProductRepo> { ProductRepoImpl(get(), get()) }
    single<CategoryRepo> { CategoryRepoImpl(get(), get()) }

}

val domainModule = module {
    singleOf(::GetUserInfoUseCase)
    singleOf(::UpdateUserInfoUseCase)
    singleOf(::GetProductsUsecase)
    singleOf(::SaveProductsUsecase)
    singleOf(::GetCategoryUseCase)
    singleOf(::SaveCategoryUseCase)
    singleOf(::LogoutUseCase)
    singleOf(::LoginUseCase)
}
val viewModelModule = module {
    viewModelOf(::SplashScreenViewModel)
    viewModelOf(::SharedViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::BillViewModel)
    viewModelOf(::ProductViewModel)
}

val networkModule = module {
    singleOf(::ApiClientHelper)
}

expect val platformModule: Module // Platform specific Dependencies

fun appModule() = listOf(networkModule, dataModule, domainModule, viewModelModule, platformModule)