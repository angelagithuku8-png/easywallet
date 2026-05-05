package com.chelsea.transactions.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val phoneNumber: String,
    val balance: Double = 0.0
)
