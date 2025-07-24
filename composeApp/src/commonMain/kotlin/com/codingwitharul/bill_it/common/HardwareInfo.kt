package com.codingwitharul.bill_it.common

data class HardwareInfoData(val width: Int, val height: Int)

expect class HardwareInfo {
    fun getHardwareInfo(): HardwareInfoData
}