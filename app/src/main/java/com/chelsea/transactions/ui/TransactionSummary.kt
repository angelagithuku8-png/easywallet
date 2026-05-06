package com.chelsea.transactions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chelsea.transactions.model.Transaction
import com.chelsea.transactions.model.TransactionType
import java.util.Locale

@Composable
fun TransactionSummary(transactions: List<Transaction>, currentUserId: String) {
    val totalReceived = transactions
        .filter { it.receiverId == currentUserId }
        .sumOf { it.amount }
    
    val totalSent = transactions
        .filter { it.senderId == currentUserId }
        .sumOf { it.amount }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SummaryCard(
            label = "Received",
            amount = totalReceived,
            color = Color(0xFF4CAF50),
            containerColor = Color(0xFFE8F5E9),
            modifier = Modifier.weight(1f)
        )
        SummaryCard(
            label = "Sent",
            amount = totalSent,
            color = Color(0xFFE91E63),
            containerColor = Color(0xFFFCE4EC),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun SummaryCard(
    label: String,
    amount: Double,
    color: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = color.copy(alpha = 0.7f),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "KES ${String.format(Locale.getDefault(), "%,.0f", amount)}",
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
