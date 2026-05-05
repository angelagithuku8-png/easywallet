package com.chelsea.transactions.model

import java.util.Date

enum class TransactionType {
    SEND, RECEIVE, DEPOSIT, WITHDRAW
}

enum class TransactionStatus {
    COMPLETED, PENDING, FAILED
}

data class Transaction(
    val id: String,
    val senderId: String,
    val receiverId: String,
    val senderName: String,
    val receiverName: String,
    val amount: Double,
    val type: TransactionType,
    val status: TransactionStatus = TransactionStatus.COMPLETED,
    val date: Date = Date(),
    val note: String = ""
)
