package com.chelsea.transactions.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.chelsea.transactions.viewmodel.AuthViewModel
import com.chelsea.transactions.viewmodel.TransactionViewModel
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    transactionViewModel: TransactionViewModel,
    onLogout: () -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val transactions by transactionViewModel.transactions.collectAsState()
    var showSendMoneyDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    currentUser?.let { user ->
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("My Wallet") },
                    actions = {
                        IconButton(onClick = onLogout) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                        }
                    }
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { showSendMoneyDialog = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Send Money") }
                )
            }
        ) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding)) {
                // User Balance & Deposit Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Available Balance", style = MaterialTheme.typography.labelMedium)
                            Text(
                                "$${String.format(Locale.getDefault(), "%.2f", user.balance)}",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text("ID: ${user.id}", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                // Simple mock deposit
                                authViewModel.updateBalance(user.balance + 500.0)
                                scope.launch { snackbarHostState.showSnackbar("Deposited $500.00") }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add Funds")
                        }
                    }
                }

                // Activity Summary
                TransactionSummary(transactions = transactions, currentUserId = user.id)

                // History List
                TransactionList(
                    transactions = transactions,
                    currentUserId = user.id,
                    modifier = Modifier.weight(1f)
                )
            }

            if (showSendMoneyDialog) {
                SendMoneyDialog(
                    onDismiss = { showSendMoneyDialog = false },
                    onConfirm = { recipient, amount, note ->
                        val success = transactionViewModel.sendMoney(user, recipient, amount, note)
                        if (success) {
                            authViewModel.updateBalance(user.balance - amount)
                            scope.launch {
                                snackbarHostState.showSnackbar("Sent $${String.format("%.2f", amount)} to $recipient")
                            }
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar("Error: Insufficient balance.")
                            }
                        }
                        showSendMoneyDialog = false
                    }
                )
            }
        }
    }
}
