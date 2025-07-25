package com.codingwitharul.bill_it.di

import com.codingwitharul.bill_it.common.DriverFactory
import com.codingwitharul.bill_it.common.HardwareInfo
import com.codingwitharul.bill_it.common.auth.GoogleAuthProvider
import com.codingwitharul.bill_it.common.auth.GoogleOAuth
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.math.sin


val clientId = "546291634220-b7rj0o28m7iosd30gcelek74cqloa2he.apps.googleusercontent.com"
val clientSecret = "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" // Keep this secure!
// TODO Move credential to build

actual val platformModule: Module = module {
    single<DriverFactory> { DriverFactory() }
//    ktor
    single<HardwareInfo> { HardwareInfo()  }
    single<GoogleOAuth> { GoogleOAuth(clientId = clientId, clientSecret = clientSecret, apiClientHelper = get()) }

    factoryOf(::GoogleAuthProvider) bind GoogleAuthProvider::class
}