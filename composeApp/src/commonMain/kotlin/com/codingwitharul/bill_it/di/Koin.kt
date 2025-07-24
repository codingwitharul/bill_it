package com.codingwitharul.bill_it.di

import com.codingwitharul.bill_it.common.DriverFactory
import com.codingwitharul.bill_it.data.db.DatabaseHelper
import com.codingwitharul.bill_it.data.networking.ApiClientHelper
import com.codingwitharul.bill_it.data.repo.AuthRepoImpl
import com.codingwitharul.bill_it.db.BillItDb
import com.codingwitharul.bill_it.domain.repo.AuthRepo
import com.codingwitharul.bill_it.domain.usecase.GetUserInfoUseCase
import com.codingwitharul.bill_it.presentation.MainViewModel
import com.codingwitharul.bill_it.presentation.ui.login.LoginViewModel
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

}

val domainModule = module {
    singleOf(::GetUserInfoUseCase)
}
val viewModelModule = module {
    viewModelOf(::SplashScreenViewModel)
    viewModelOf(::MainViewModel)
    viewModelOf(::LoginViewModel)
}

val networkModule = module {
    singleOf(::ApiClientHelper)
}

expect val platformModule: Module // Platform specific Dependencies

fun appModule() = listOf(networkModule, dataModule, domainModule, viewModelModule, platformModule)