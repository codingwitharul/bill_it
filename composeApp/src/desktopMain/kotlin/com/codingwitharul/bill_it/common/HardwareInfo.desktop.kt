package com.codingwitharul.bill_it.common

actual class HardwareInfo {
    actual fun getHardwareInfo(): HardwareInfoData {
        return HardwareInfoData(123, 123)
    }
}