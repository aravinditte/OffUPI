package com.offupi.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offupi.app.data.db.TransactionEntity
import com.offupi.app.data.db.TxnStatus
import com.offupi.app.data.repository.PaymentRepository
import com.offupi.app.engine.qr.UPIParser
import com.offupi.app.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: PaymentRepository,
    onScanPay: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val transactions by repository.transactionsFlow().collectAsState(initial = emptyList())
    var walletBalance by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        val wallet = repository.getWallet()
        walletBalance = wallet.balance
    }

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    Text("OffUPI", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                },
                actions = {
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Background,
                    titleContentColor = TextPrimary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Wallet Card ─────────────────────────────────
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = CardBackground
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Local Wallet", fontSize = 13.sp, color = TextSecondary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            UPIParser.formatAmount(walletBalance),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Informational balance. Bank transfers go through your bank.",
                            fontSize = 11.sp,
                            color = TextSecondary.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            // ── Scan & Pay Button ───────────────────────────
            item {
                Button(
                    onClick = onScanPay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Scan & Pay", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // ── Recent Payments Header ──────────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent Payments",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    if (transactions.isNotEmpty()) {
                        TextButton(onClick = onHistory) {
                            Text("See All", color = AccentBlue, fontSize = 14.sp)
                        }
                    }
                }
            }

            // ── Transaction List ────────────────────────────
            if (transactions.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = CardBackground
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Receipt, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("No payments yet", fontSize = 15.sp, color = TextSecondary)
                            Text("Scan a QR code to make your first payment", fontSize = 13.sp, color = TextSecondary.copy(alpha = 0.6f))
                        }
                    }
                }
            } else {
                items(transactions.take(10)) { txn ->
                    TransactionItem(txn = txn)
                }
            }

            // ── Footer ──────────────────────────────────────
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Payments use *99# (bank USSD). No PIN is stored.",
                    fontSize = 11.sp,
                    color = TextSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun TransactionItem(txn: TransactionEntity) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = CardBackground
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(statusColor(txn.status).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = statusIcon(txn.status),
                    contentDescription = null,
                    tint = statusColor(txn.status),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(txn.payeeName, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                Text(
                    formatDate(txn.createdAt),
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            // Amount + status
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    UPIParser.formatAmount(txn.amount),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    txn.status.name,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = statusColor(txn.status)
                )
            }
        }
    }
}

private fun statusColor(status: TxnStatus) = when (status) {
    TxnStatus.COMPLETED -> SuccessGreen
    TxnStatus.FAILED, TxnStatus.CANCELLED -> FailureRed
    else -> PendingAmber
}

private fun statusIcon(status: TxnStatus) = when (status) {
    TxnStatus.COMPLETED -> Icons.Default.CheckCircle
    TxnStatus.FAILED -> Icons.Default.Cancel
    TxnStatus.CANCELLED -> Icons.Default.Close
    else -> Icons.Default.Schedule
}

private fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return sdf.format(Date(millis))
}
