package com.example.spendwise.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    val currentUserId: String?
        get() = auth.currentUser?.uid

    val isLoggedIn: Boolean
        get() = auth.currentUser != null

    suspend fun signUp(email: String, password: String): AuthResponse {
        return try {
            auth.createUserWithEmailAndPassword(email.trim(), password).await()
            AuthResponse.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AuthResponse.Error(e.toFriendlyMessage())
        }
    }

    suspend fun login(email: String, password: String): AuthResponse {
        return try {
            auth.signInWithEmailAndPassword(email.trim(), password).await()
            AuthResponse.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AuthResponse.Error(e.toFriendlyMessage())
        }
    }

    fun logout() {
        auth.signOut()
    }

    fun Exception.toFriendlyMessage(): String = when (this) {
        is FirebaseAuthWeakPasswordException -> "Password is too weak"
        is FirebaseAuthUserCollisionException -> "An account with this email already exists"
        is FirebaseAuthInvalidUserException -> "No account found with this email"
        is FirebaseAuthInvalidCredentialsException -> "Invalid email or password"
        is FirebaseNetworkException -> "No internet connection"
        else -> "Something went wrong. Please try again"
    }
}