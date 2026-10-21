package com.example.spendwise.ui.home

data class HomeUiState(
    val allExpenses: List<com.example.spendwise.data.Expense> = emptyList(),
    val filteredExpenses: List<com.example.spendwise.data.Expense> = emptyList(),
    val selectedCategory: String = "All",
    val isSortByLatest: Boolean = true,
    val budget: com.example.spendwise.data.Budget? = null,
    val currentMonthSpent: Double = 0.0,

    val isLoading: Boolean = true,
    val error: String? = null,
    val categoryTotals: Map<String, Double> = emptyMap(),
    val monthlyTotals: Map<String, Double> = emptyMap(),

    )