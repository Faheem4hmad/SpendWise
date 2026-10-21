package com.example.spendwise.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.data.AuthRepository
import com.example.spendwise.data.Budget
import com.example.spendwise.data.BudgetRepository
import com.example.spendwise.data.Expense
import com.example.spendwise.data.ExpenseRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.YearMonth
import java.util.Date
import java.util.Locale

class HomeViewModel(
    private val authRepo: AuthRepository = AuthRepository(),
    private val expenseRepo: ExpenseRepository = ExpenseRepository(),
    private val budgetRepo: BudgetRepository = BudgetRepository()
) : ViewModel() {

    private val _HomeUiState = MutableStateFlow(HomeUiState())
    val HomeUiState: StateFlow<HomeUiState> = _HomeUiState.asStateFlow()

    // Undo ke liye variable add kiya
    private var recentlyDeletedExpense: Expense? = null

    val categories = listOf("All", "Food", "Travel", "Bills", "Shopping", "Others")
    val currentMonthStr = YearMonth.now().toString()

    init {
        viewModelScope.launch {
            combine(
                expenseRepo.observeExpenses(), budgetRepo.observeBudget(currentMonthStr)
            ) { expenses, budget ->
                val currentMonthTotal = expenses.filter { expense ->
                    val expenseMonth =
                        SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date(expense.date))
                    expenseMonth == currentMonthStr
                }.sumOf { it.amount }

                Pair(expenses, Pair(budget, currentMonthTotal))
            }.catch { e ->
                _HomeUiState.update { it.copy(error = "Firebase Error: ${e.message}") }
            }.collect { (expenses, budgetData) ->
                val budget = budgetData.first
                val currentMonthTotal = budgetData.second

                val catTotals = expenses.groupBy { it.category }
                    .mapValues { entry -> entry.value.sumOf { it.amount } }

                val monthTotals = expenses.groupBy { expense ->
                    SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date(expense.date))
                }.mapValues { entry -> entry.value.sumOf { it.amount } }

                _HomeUiState.update { state ->
                    val filtered =
                        if (state.selectedCategory == "All") expenses else expenses.filter { it.category == state.selectedCategory }
                    val sorted =
                        if (state.isSortByLatest) filtered.sortedByDescending { it.date } else filtered.sortedBy { it.date }
                    state.copy(
                        allExpenses = expenses,
                        filteredExpenses = sorted,
                        budget = budget,
                        currentMonthSpent = currentMonthTotal,
                        categoryTotals = catTotals,
                        monthlyTotals = monthTotals,
                        isLoading = false,
                        error = null
                    )
                }
            }
        }
    }

    fun setBudget(limitAmount: Double) {
        viewModelScope.launch {
            try {
                val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

                val newBudget = Budget(
                    id = "",
                    userId = currentUserId,
                    monthYear = currentMonthStr,
                    limit = limitAmount
                )

                budgetRepo.setBudget(newBudget)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setCategoryFilter(category: String) {
        _HomeUiState.update { state ->
            val filtered =
                if (category == "All") state.allExpenses else state.allExpenses.filter { it.category == category }
            val sorted =
                if (state.isSortByLatest) filtered.sortedByDescending { it.date } else filtered.sortedBy { it.date }
            state.copy(
                selectedCategory = category, filteredExpenses = sorted
            )
        }
    }

    fun toggleSortOrder() {
        _HomeUiState.update { state ->
            val newSortOrder = !state.isSortByLatest
            val sorted =
                if (newSortOrder) state.filteredExpenses.sortedByDescending { it.date } else state.filteredExpenses.sortedBy { it.date }
            state.copy(
                isSortByLatest = newSortOrder, filteredExpenses = sorted
            )
        }
    }

    fun logout() {
        authRepo.logout()
    }

    fun deleteExpense(expenseId: String) {
        viewModelScope.launch {
            try {
                // Delete hone se pehle item ko backup kar liya
                recentlyDeletedExpense = _HomeUiState.value.allExpenses.find { it.id == expenseId }
                expenseRepo.deleteExpense(expenseId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Function ko class ke andar theek jagah rakh diya
    fun undoDelete() {
        viewModelScope.launch {
            recentlyDeletedExpense?.let { expense ->
                try {
                    expenseRepo.addExpense(expense)
                    recentlyDeletedExpense = null
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}