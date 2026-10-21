package com.example.spendwise.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

sealed interface RepoResult {
    data object Success : RepoResult
    data class Error(val message: String) : RepoResult
}

class ExpenseRepository(
    firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private val expenseCollection = firestore.collection("expenses")

    private val currentUid: String?
        get() = auth.currentUser?.uid

    suspend fun getExpenseById(expenseId: String): Expense? {
        val snapshot = expenseCollection.document(expenseId).get().await()
        return snapshot.toObject(Expense::class.java)
    }

    suspend fun addExpense(expense: Expense): RepoResult {
        val uid = currentUid ?: return RepoResult.Error("Please login again")

        return safeCall {
            val docRef = expenseCollection.document()
            docRef.set(expense.copy(id = docRef.id, userId = uid)).await()
        }
    }

    suspend fun updateExpense(expense: Expense): RepoResult {
        val uid = currentUid ?: return RepoResult.Error("Please login again")

        return safeCall {
            expenseCollection.document(expense.id).set(expense.copy(userId = uid)).await()
        }
    }

    suspend fun deleteExpense(id: String): RepoResult {
        if (currentUid == null) return RepoResult.Error("Please login again")

        return safeCall {
            expenseCollection.document(id).delete().await()
        }
    }

    fun observeExpenses(): Flow<List<Expense>> = callbackFlow {
        val uid = currentUid
        if (uid == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = expenseCollection.whereEqualTo("userId", uid)
            .orderBy("date", Query.Direction.DESCENDING).addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(Expense::class.java) ?: emptyList())
            }

        awaitClose { listener.remove() }
    }

    private suspend fun safeCall(block: suspend () -> Unit): RepoResult {
        return try {
            withTimeoutOrNull(2500L) {
                block()
            }
            RepoResult.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            RepoResult.Error(e.toFriendlyMessage())
        }
    }

    private fun Exception.toFriendlyMessage(): String {
        if (this is FirebaseFirestoreException) {
            return when (code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED -> "You do not have permission"
                FirebaseFirestoreException.Code.UNAVAILABLE -> "No internet connection"
                else -> "Something went wrong. Please try again"
            }
        }
        return "Something went wrong. Please try again"
    }
}