package com.chelsea.transactions.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chelsea.transactions.api.MpesaRepository
import com.chelsea.transactions.model.Transaction
import com.chelsea.transactions.model.TransactionStatus
import com.chelsea.transactions.model.TransactionType
import com.chelsea.transactions.model.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*

class TransactionViewModel : ViewModel() {
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    // Safaricom M-PESA Sandbox Credentials provided by user
    private val mpesaRepository = MpesaRepository(
        consumerKey = "FHwOIH4hA7rHPD3cMEg1AGz3gRcRy3tOUl7FAqGtv5E6EXGP",
        consumerSecret = "fkF9G4u1C05LAerys3A6YFvFw4wG52Uny738iGQHRZLvaClw6fzLAi4upfo6km1m"
    )

    private fun formatPhoneNumber(phone: String): String {
        var clean = phone.filter { it.isDigit() }
        return when {
            clean.startsWith("0") -> "254" + clean.substring(1)
            clean.startsWith("254") -> clean
            clean.length == 9 -> "254$clean"
            else -> clean
        }
    }

    fun syncMpesaBalance(onResult: (Double) -> Unit) {
        viewModelScope.launch {
            _isProcessing.value = true
            // In a real app, this would call M-PESA Account Balance API
            delay(1500) 
            val mockMpesaBalance = (5000..50000).random().toDouble()
            onResult(mockMpesaBalance)
            _isProcessing.value = false
        }
    }

    fun splitBill(totalAmount: Double, numPeople: Int, note: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _isProcessing.value = true
            delay(1000)
            val share = totalAmount / numPeople
            // Logic to send requests to other users would go here
            onResult(true, "Split bill request for KES ${String.format("%.2f", share)} sent to ${numPeople - 1} friends!")
            _isProcessing.value = false
        }
    }

    fun depositFromMpesa(user: User, amount: Double, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _isProcessing.value = true
            val formattedPhone = formatPhoneNumber(user.phoneNumber)
            
            val response = mpesaRepository.initiateStkPush(
                phoneNumber = formattedPhone,
                amount = amount.toInt(),
                accountReference = "Deposit"
            )

            if (response != null && response.responseCode == "0") {
                val newTransaction = Transaction(
                    id = response.checkoutRequestId,
                    senderId = "M-PESA",
                    receiverId = user.id,
                    senderName = "M-PESA",
                    receiverName = user.name,
                    amount = amount,
                    type = TransactionType.RECEIVE,
                    status = TransactionStatus.PENDING,
                    date = Date(),
                    note = "Deposit from M-PESA"
                )
                _transactions.value = listOf(newTransaction) + _transactions.value
                onResult(true, "STK Push sent to $formattedPhone. Please enter your PIN to complete deposit.")
            } else {
                onResult(false, response?.customerMessage ?: "Failed to initiate M-PESA deposit")
            }
            _isProcessing.value = false
        }
    }

    fun makePayment(
        user: User,
        businessNumber: String,
        accountNumber: String?,
        amount: Double,
        isBuyGoods: Boolean,
        mpesaPhoneNumber: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            _isProcessing.value = true
            val formattedPhone = formatPhoneNumber(mpesaPhoneNumber)
            val ref = if (isBuyGoods) "Till $businessNumber" else "Paybill $businessNumber ($accountNumber)"
            
            val response = mpesaRepository.initiateStkPush(
                phoneNumber = formattedPhone,
                amount = amount.toInt(),
                accountReference = businessNumber
            )

            if (response != null && response.responseCode == "0") {
                val newTransaction = Transaction(
                    id = response.checkoutRequestId,
                    senderId = user.id,
                    receiverId = businessNumber,
                    senderName = user.name,
                    receiverName = ref,
                    amount = amount,
                    type = TransactionType.SEND,
                    status = TransactionStatus.PENDING,
                    date = Date(),
                    note = "M-PESA Payment to $ref"
                )
                _transactions.value = listOf(newTransaction) + _transactions.value
                onResult(true, "STK Push sent to $formattedPhone. Complete payment to $ref.")
            } else {
                onResult(false, response?.customerMessage ?: "Payment initiation failed")
            }
            _isProcessing.value = false
        }
    }

    fun sendMoney(
        sender: User, 
        recipientId: String, 
        amount: Double, 
        note: String, 
        useMpesaAsSource: Boolean = false, 
        mpesaPhoneNumber: String? = null,
        onResult: (Boolean, String) -> Unit
    ) {
        if (!useMpesaAsSource && sender.balance < amount) {
            onResult(false, "Insufficient balance")
            return
        }

        viewModelScope.launch {
            _isProcessing.value = true
            
            if (useMpesaAsSource) {
                val phoneToPrompt = mpesaPhoneNumber?.takeIf { it.isNotBlank() } ?: sender.phoneNumber
                val formattedPhone = formatPhoneNumber(phoneToPrompt)
                val response = mpesaRepository.initiateStkPush(
                    phoneNumber = formattedPhone,
                    amount = amount.toInt(),
                    accountReference = "Payment"
                )

                if (response != null && response.responseCode == "0") {
                    val newTransaction = Transaction(
                        id = response.checkoutRequestId,
                        senderId = sender.id,
                        receiverId = recipientId,
                        senderName = sender.name,
                        receiverName = "Recipient ($recipientId)",
                        amount = amount,
                        type = TransactionType.SEND,
                        status = TransactionStatus.PENDING,
                        date = Date(),
                        note = note
                    )
                    _transactions.value = listOf(newTransaction) + _transactions.value
                    onResult(true, "STK Push sent to $formattedPhone. Complete payment to send funds.")
                } else {
                    onResult(false, response?.customerMessage ?: "M-PESA transaction failed")
                }
            } else {
                // Regular wallet transfer
                val newTransaction = Transaction(
                    id = UUID.randomUUID().toString(),
                    senderId = sender.id,
                    receiverId = recipientId,
                    senderName = sender.name,
                    receiverName = "Recipient ($recipientId)",
                    amount = amount,
                    type = TransactionType.SEND,
                    status = TransactionStatus.COMPLETED,
                    date = Date(),
                    note = note
                )
                _transactions.value = listOf(newTransaction) + _transactions.value
                onResult(true, "Transfer successful")
            }
            _isProcessing.value = false
        }
    }
}
