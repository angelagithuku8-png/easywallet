package com.chelsea.transactions.viewmodel

import androidx.lifecycle.ViewModel
import com.chelsea.transactions.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel : ViewModel() {
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    fun login(email: String, password: String) {
        // Mock login
        _currentUser.value = User(
            id = "user_123",
            name = "John Doe",
            email = email,
            phoneNumber = "+1234567890",
            balance = 1000.0
        )
    }

    fun signUp(name: String, email: String, phone: String, password: String) {
        // Mock sign up
        _currentUser.value = User(
            id = "user_${System.currentTimeMillis()}",
            name = name,
            email = email,
            phoneNumber = phone,
            balance = 0.0
        )
    }

    fun logout() {
        _currentUser.value = null
    }

    fun updateBalance(newBalance: Double) {
        _currentUser.value = _currentUser.value?.copy(balance = newBalance)
    }
}
