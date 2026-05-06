package com.chelsea.transactions.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun PayDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String?, Double, Boolean, String) -> Unit
) {
    var businessNumber by remember { mutableStateOf("") }
    var accountNumber by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var isBuyGoods by remember { mutableStateOf(false) }
    var mpesaPhone by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Make Payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = !isBuyGoods, onClick = { isBuyGoods = false })
                    Text("Paybill")
                    Spacer(Modifier.width(16.dp))
                    RadioButton(selected = isBuyGoods, onClick = { isBuyGoods = true })
                    Text("Buy Goods")
                }

                OutlinedTextField(
                    value = businessNumber,
                    onValueChange = { businessNumber = it },
                    label = { Text(if (isBuyGoods) "Till Number" else "Paybill Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!isBuyGoods) {
                    OutlinedTextField(
                        value = accountNumber,
                        onValueChange = { accountNumber = it },
                        label = { Text("Account Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (KES)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Divider(modifier = Modifier.padding(vertical = 8.dp))
                
                Text("Confirm M-PESA Number for PIN prompt:", style = MaterialTheme.typography.labelSmall)
                OutlinedTextField(
                    value = mpesaPhone,
                    onValueChange = { mpesaPhone = it },
                    label = { Text("M-PESA Phone Number") },
                    placeholder = { Text("e.g. 0712345678") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountDouble = amount.toDoubleOrNull() ?: 0.0
                    if (businessNumber.isNotBlank() && amountDouble > 0 && mpesaPhone.isNotBlank()) {
                        onConfirm(businessNumber, if (isBuyGoods) null else accountNumber, amountDouble, isBuyGoods, mpesaPhone)
                    }
                }
            ) {
                Text("Pay via M-PESA")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
