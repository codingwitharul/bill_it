package com.codingwitharul.bill_it

import android.app.Application
import com.google.firebase.FirebaseApp
import multiplatform.network.cmptoast.AppContext
import kotlin.apply

class MyApp: Application() {

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        AppContext.apply { set(applicationContext) }

    }
}