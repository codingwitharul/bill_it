package com.codingwitharul.bill_it.common

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.codingwitharul.bill_it.db.BillItDb


expect class DriverFactory {
    fun createDriver(): SqlDriver
}

fun createDatabase(driverFactory: DriverFactory): BillItDb {
    val driver = driverFactory.createDriver()
    val database = BillItDb(driver)

    return database
}


const val BMSDbName = "bill_it.db"