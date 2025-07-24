package com.codingwitharul.bill_it

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform