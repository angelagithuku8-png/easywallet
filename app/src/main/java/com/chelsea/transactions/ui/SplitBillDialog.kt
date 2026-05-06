package com.chelsea.transactions.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun SplitBillDialog(
    onDismiss: () -> Unit,
    onConfirm: (Double, Int, String) -> Unit
) {
    var totalAmount by remember { mutableStateOf("") }
    var numPeople by remember { mutableStateOf("2") }
    var note by remember { mutableStateOf("") }

    val amountDouble = totalAmount.toDoubleOrNull() ?: 0.0
    val peopleInt = numPeople.toIntOrNull() ?: 1
    val shareAmount = if (peopleInt > 0) amountDouble / peopleInt else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("Split Bill 🍕", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Split an expense with your friends. Each person will pay an equal share.",
                    style = MaterialTheme.typography.bodySmall
                )
                
                OutlinedTextField(
                    value = totalAmount,
                    onValueChange = { totalAmount = it },
                    label = { Text("Total Amount (KES)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    prefix = { Text("KES ") }
                )

                OutlinedTextField(
                    value = numPeople,
                    onValueChange = { numPeople = it },
                    label = { Text("Number of People") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (e.g. Dinner, Rent)") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (shareAmount > 0) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Each person pays:", style = MaterialTheme.typography.labelMedium)
                            Text(
                                "KES ${String.format(Locale.getDefault(), "%,.2f", shareAmount)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (amountDouble > 0 && peopleInt > 0) {
                        onConfirm(amountDouble, peopleInt, note)
                    }
                }
            ) {
                Text("Send Requests")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
