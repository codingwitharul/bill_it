package com.codingwitharul.bill_it.common

actual class HardwareInfo {
    actual fun getHardwareInfo(): HardwareInfoData {
        return HardwareInfoData(12, 12)
    }
}