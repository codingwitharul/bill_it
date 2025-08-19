package com.codingwitharul.bill_it.domain.model

data class DashboardInfo(
    val previousSales: Double,
    val sales: Double,
    val billCount: Int,
    val chartInfo: List<ChartInfo>,
    val transaction: List<Bill>
)

data class ChartInfo(
    val label: String,
    val value: Double
)
// Sales, Count, Chart info, Transaction