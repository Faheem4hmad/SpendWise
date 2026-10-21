package com.example.spendwise.ui.expense
data class ExpenseUiState(
    val title: String = "",
    val amount: String = "",
    val category: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)