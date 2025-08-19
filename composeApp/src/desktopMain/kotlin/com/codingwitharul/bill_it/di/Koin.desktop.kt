package com.codingwitharul.bill_it.di

import com.codingwitharul.bill_it.common.DriverFactory
import com.codingwitharul.bill_it.common.HardwareInfo
import com.codingwitharul.bill_it.common.auth.GoogleAuthProvider
import com.codingwitharul.bill_it.common.auth.GoogleOAuthDesktop
import com.config.shared.Config
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<DriverFactory> { DriverFactory() }
//    ktor
    single<HardwareInfo> { HardwareInfo()  }
    single<GoogleOAuthDesktop> {
        GoogleOAuthDesktop(
            clientId = Config.GOOGLE_CLIENT,
            clientSecret = Config.GOOGLE_SECRET,
            apiClientHelper = get()
        )
    }

    factoryOf(::GoogleAuthProvider) bind GoogleAuthProvider::class
}