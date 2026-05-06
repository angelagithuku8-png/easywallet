package com.chelsea.transactions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val isProcessing by transactionViewModel.isProcessing.collectAsState()
    
    var showSendMoneyDialog by remember { mutableStateOf(false) }
    var showDepositDialog by remember { mutableStateOf(false) }
    var showPayDialog by remember { mutableStateOf(false) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Sync balance on first load
    LaunchedEffect(Unit) {
        if (currentUser?.balance == 0.0 || currentUser?.balance == 1000.0) {
            transactionViewModel.syncMpesaBalance { newBalance ->
                authViewModel.updateBalance(newBalance)
            }
        }
    }

    currentUser?.let { user ->
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "Hello, ${user.name} ✨",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "M-PESA Integrated Wallet",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { 
                            transactionViewModel.syncMpesaBalance { newBalance ->
                                authViewModel.updateBalance(newBalance)
                                scope.launch { snackbarHostState.showSnackbar("Balance synced with M-PESA") }
                            }
                        }) {
                            Icon(Icons.Default.Sync, contentDescription = "Sync Balance", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = onLogout) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = Color.Gray)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Lively Balance Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(32.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                )
                                .padding(24.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            "M-PESA Balance",
                                            color = Color.White.copy(alpha = 0.8f),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Text(
                                            "KES ${String.format(Locale.getDefault(), "%,.2f", user.balance)}",
                                            color = Color.White,
                                            style = MaterialTheme.typography.headlineLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.sp
                                        )
                                    }
                                    
                                    Surface(
                                        modifier = Modifier.size(48.dp),
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.2f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Quick Actions Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        QuickActionItem("Deposit", Icons.Default.AccountBalanceWallet) { showDepositDialog = true }
                        QuickActionItem("Send", Icons.AutoMirrored.Filled.Send) { showSendMoneyDialog = true }
                        QuickActionItem("Paybill", Icons.Default.Payment) { showPayDialog = true }
                    }

                    Text(
                        "Quick Summary",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    TransactionSummary(transactions = transactions, currentUserId = user.id)

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        "Transactions History",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    TransactionList(
                        transactions = transactions,
                        currentUserId = user.id,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isProcessing) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = Color.Black.copy(alpha = 0.2f)
                        ) {}
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            if (showSendMoneyDialog) {
                SendMoneyDialog(
                    onDismiss = { showSendMoneyDialog = false },
                    onConfirm = { recipient, amount, note, useMpesa, mpesaPhone ->
                        transactionViewModel.sendMoney(
                            user, 
                            recipient, 
                            amount, 
                            note, 
                            useMpesa,
                            mpesaPhone
                        ) { success, message ->
                            if (success) {
                                authViewModel.updateBalance(user.balance - amount)
                                scope.launch { snackbarHostState.showSnackbar(message) }
                            } else {
                                scope.launch { snackbarHostState.showSnackbar("Oops! $message") }
                            }
                        }
                        showSendMoneyDialog = false
                    }
                )
            }

            if (showDepositDialog) {
                DepositDialog(
                    onDismiss = { showDepositDialog = false },
                    onConfirm = { amount ->
                        transactionViewModel.depositFromMpesa(user, amount) { success, message ->
                            if (success) {
                                authViewModel.updateBalance(user.balance + amount)
                            }
                            scope.launch { snackbarHostState.showSnackbar(message) }
                        }
                        showDepositDialog = false
                    }
                )
            }

            if (showPayDialog) {
                PayDialog(
                    onDismiss = { showPayDialog = false },
                    onConfirm = { biz, acc, amount, isBuyGoods, phone ->
                        transactionViewModel.makePayment(
                            user, biz, acc, amount, isBuyGoods, phone
                        ) { success, message ->
                            if (success) {
                                authViewModel.updateBalance(user.balance - amount)
                            }
                            scope.launch { snackbarHostState.showSnackbar(message) }
                        }
                        showPayDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun QuickActionItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(8.dp)
    ) {
        FilledIconButton(
            onClick = onClick,
            modifier = Modifier.size(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(icon, contentDescription = label)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
    }
}
