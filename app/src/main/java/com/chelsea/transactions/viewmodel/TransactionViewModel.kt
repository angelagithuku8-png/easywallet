package com.chelsea.transactions.viewmodel

import androidx.lifecycle.ViewModel
import com.chelsea.transactions.model.Transaction
import com.chelsea.transactions.model.TransactionStatus
import com.chelsea.transactions.model.TransactionType
import com.chelsea.transactions.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.*

class TransactionViewModel : ViewModel() {
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    init {
        // Load mock history
        _transactions.value = listOf(
            Transaction(
                id = "1",
                senderId = "other_1",
                receiverId = "user_123",
                senderName = "Salary Corp",
                receiverName = "John Doe",
                amount = 3000.0,
                type = TransactionType.RECEIVE,
                date = Date(System.currentTimeMillis() - 86400000)
            ),
            Transaction(
                id = "2",
                senderId = "user_123",
                receiverId = "other_2",
                senderName = "John Doe",
                receiverName = "Electric Co",
                amount = 120.0,
                type = TransactionType.SEND,
                date = Date(System.currentTimeMillis() - 43200000)
            )
        )
    }

    fun sendMoney(sender: User, recipientId: String, amount: Double, note: String): Boolean {
        if (sender.balance < amount) return false

        val newTransaction = Transaction(
            id = UUID.randomUUID().toString(),
            senderId = sender.id,
            receiverId = recipientId,
            senderName = sender.name,
            receiverName = "Recipient ($recipientId)", // Mock name
            amount = amount,
            type = TransactionType.SEND,
            status = TransactionStatus.COMPLETED,
            date = Date(),
            note = note
        )

        _transactions.value = listOf(newTransaction) + _transactions.value
        return true
    }
}
