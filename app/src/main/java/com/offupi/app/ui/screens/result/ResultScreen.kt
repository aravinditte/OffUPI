package com.offupi.app.ui.screens.result

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offupi.app.data.db.TransactionEntity
import com.offupi.app.data.db.TxnStatus
import com.offupi.app.data.repository.PaymentRepository
import com.offupi.app.engine.qr.UPIParser
import com.offupi.app.ui.theme.*

@Composable
fun ResultScreen(
    txnId: String,
    repository: PaymentRepository,
    onDone: () -> Unit,
    onRetry: (String, String, Long) -> Unit
) {
    var txn by remember { mutableStateOf<TransactionEntity?>(null) }

    LaunchedEffect(txnId) {
        txn = repository.getTransaction(txnId)
    }

    val transaction = txn ?: return

    val isSuccess = transaction.status == TxnStatus.COMPLETED
    val isFailed = transaction.status == TxnStatus.FAILED || transaction.status == TxnStatus.CANCELLED
    val isPending = !isSuccess && !isFailed

    val statusColor = when {
        isSuccess -> SuccessGreen
        isFailed -> FailureRed
        else -> PendingAmber
    }

    val statusIcon = when {
        isSuccess -> Icons.Default.CheckCircle
        isFailed -> Icons.Default.Cancel
        else -> Icons.Default.Schedule
    }

    val statusTitle = when {
        isSuccess -> "Payment Initiated"
        isFailed -> "Payment Failed"
        else -> "Payment Pending"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Status icon
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(statusColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(48.dp))
            }

            Spacer(Modifier.height(24.dp))

            Text(statusTitle, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

            Spacer(Modifier.height(24.dp))

            // Details card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CardBackground
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    DetailRow("Amount", UPIParser.formatAmount(transaction.amount))
                    Spacer(Modifier.height(12.dp))
                    DetailRow("To", "${transaction.payeeName}\n${transaction.upiId}")

                    if (transaction.completedReference != null) {
                        Spacer(Modifier.height(12.dp))
                        DetailRow("Reference", transaction.completedReference!!)
                    }

                    if (transaction.failureReason != null) {
                        Spacer(Modifier.height(12.dp))
                        DetailRow("Reason", transaction.failureReason!!)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Status note
            Text(
                when {
                    isSuccess -> "Bank will send confirmation SMS."
                    isFailed -> "No money was transferred."
                    else -> "Check after a few minutes or contact support."
                },
                fontSize = 13.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }

        // Bottom buttons
        Column(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)
        ) {
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) {
                Text("Done", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }

            if (isFailed) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { onRetry(transaction.upiId, transaction.payeeName, transaction.amount) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Try Again", color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp, color = TextSecondary)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary, textAlign = TextAlign.End)
    }
}
