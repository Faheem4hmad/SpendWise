package com.example.spendwise.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class BudgetRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private val budgetCollection = firestore.collection("budgets")

    private val currentUid: String?
        get() = auth.currentUser?.uid

    suspend fun setBudget(budget: Budget): RepoResult {
        val uid = currentUid ?: return RepoResult.Error("Please login again")

        return safeCall {
            val docId = "${uid}_${budget.monthYear}"
            val docRef = budgetCollection.document(docId)

            docRef.set(budget.copy(id = docId, userId = uid)).await()
        }
    }

    fun observeBudget(monthYear: String): Flow<Budget?> = callbackFlow {
        val uid = currentUid
        println("BUDGET_TEST: observeBudget started. UID: $uid")

        if (uid == null) {
            println("BUDGET_TEST: UID is null!")
            trySend(null)
            close()
            return@callbackFlow
        }

        val docId = "${uid}_${monthYear}"
        println("BUDGET_TEST: Listening to this ID in Firebase -> $docId")

        val listener = budgetCollection.document(docId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                println("BUDGET_TEST: Error in listener -> ${error.message}")
                close(error)
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                val budget = snapshot.toObject(Budget::class.java)
                println("BUDGET_TEST: Data found! Limit -> ${budget?.limit}")
                trySend(budget)
            } else {
                println("BUDGET_TEST: Budget document not found yet (or deleted)")
                trySend(null)
            }
        }

        awaitClose {
            println("BUDGET_TEST: Listener closed!")
            listener.remove()
        }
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