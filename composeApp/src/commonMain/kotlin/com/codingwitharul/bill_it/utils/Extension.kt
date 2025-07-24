package com.codingwitharul.bill_it.utils

fun String.toThrowable(): Throwable {
    return Exception(this)
}