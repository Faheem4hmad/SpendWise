package com.example.spendwise.data

data class Expense(
    val title: String = "",
    val userId: String = "",
    val category: String = "",
    val id: String = "",
    val amount: Double = 0.0,
    val date: Long = System.currentTimeMillis()
)

data class Budget(
    val id: String = "",
    val userId: String = "",
    val monthYear: String = "",
    val limit: Double = 0.0
)