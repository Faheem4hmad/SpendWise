package com.example.spendwise.ui.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.data.AuthRepository
import com.example.spendwise.data.Expense
import com.example.spendwise.data.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID


class ExpenseScreenViewModel(
    private val expenseRepo: ExpenseRepository = ExpenseRepository(),
    private val authRepo: AuthRepository = AuthRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()
    fun loadExpenseData(expenseId: String, onDataLoaded: (String, String, String, Long) -> Unit) {
        viewModelScope.launch {
            try {
                val expense = expenseRepo.getExpenseById(expenseId)
                if (expense != null) {
                    onDataLoaded(
                        expense.title, expense.amount.toString(), expense.category, expense.date
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    fun saveExpense(
        expenseId: String?, title: String, amountStr: String, category: String, date: Long
    ) {

        if (amountStr.isBlank()) {
            _uiState.update { it.copy(error = "Amount cannot be empty!") }
            return
        }

        val amount = amountStr.toDoubleOrNull()

        if (amount == null) {
            _uiState.update { it.copy(error = "Invalid number format!") }
            return
        }

        if (amount <= 0) {
            _uiState.update {
                it.copy(error = "Amount cannot be zero or negative!")
            }
            return
        }

        if (amount > 10000000.0) {
            _uiState.update {
                it.copy(error = "Maximum allowed amount is ₹1,00,00,000 (1 Crore)!")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null, isSuccess = false)
            }

            try {
                val userId = authRepo.currentUserId

                if (userId == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false, error = "User not logged in."
                        )
                    }
                    return@launch
                }

                val finalExpenseId = expenseId ?: UUID.randomUUID().toString()

                val expense = Expense(
                    id = finalExpenseId,
                    userId = userId,
                    title = title.trim(),
                    amount = amount,
                    category = category,
                    date = date
                )

                val result = if (expenseId == null) {
                    expenseRepo.addExpense(expense)
                } else {
                    expenseRepo.updateExpense(expense)
                }

                when (result) {
                    is com.example.spendwise.data.RepoResult.Success -> {
                        _uiState.update {
                            it.copy(isLoading = false, isSuccess = true)
                        }
                    }

                    is com.example.spendwise.data.RepoResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false, error = result.message
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false, error = e.localizedMessage ?: "Something went wrong."
                    )
                }
            }
        }
    }

    fun deleteExpense(expenseId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                expenseRepo.deleteExpense(expenseId)
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.localizedMessage) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}