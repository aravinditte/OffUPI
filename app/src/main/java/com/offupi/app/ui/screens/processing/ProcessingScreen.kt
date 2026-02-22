package com.offupi.app.ui.screens.processing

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
import com.offupi.app.data.repository.PaymentRepository
import com.offupi.app.engine.ussd.*
import com.offupi.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ProcessingScreen(
    txnId: String,
    repository: PaymentRepository,
    ussdEngine: USSDEngine,
    onComplete: (String) -> Unit,
    onFallbackDialer: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val steps by ussdEngine.steps.collectAsState()
    val engineState by ussdEngine.state.collectAsState()
    var showFallbackDialog by remember { mutableStateOf(false) }

    // Start USSD session
    LaunchedEffect(txnId) {
        val txn = repository.getTransaction(txnId) ?: return@LaunchedEffect
        repository.markUssdStarted(txnId)

        val result = ussdEngine.startPayment(txn.upiId, txn.amount)

        when (result) {
            is USSDResult.Success -> {
                repository.markCompleted(txnId, result.reference, result.rawMessage)
                onComplete(txnId)
            }
            is USSDResult.Failure -> {
                if (engineState == USSDState.FALLBACK_TO_DIALER) {
                    showFallbackDialog = true
                } else {
                    repository.markFailed(txnId, result.reason, result.rawMessage)
                    onComplete(txnId)
                }
            }
            is USSDResult.Prompt -> {
                // Should not reach here in final state
                repository.markFailed(txnId, "Unexpected USSD state", result.rawMessage)
                onComplete(txnId)
            }
            is USSDResult.Unknown -> {
                repository.markFailed(txnId, "Could not determine result", result.rawMessage)
                onComplete(txnId)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))

            Text(
                "Processing Payment",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(Modifier.height(32.dp))

            // Spinner
            CircularProgressIndicator(
                modifier = Modifier.size(56.dp),
                color = AccentBlue,
                strokeWidth = 4.dp
            )

            Spacer(Modifier.height(40.dp))

            // Step indicators
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (step in steps) {
                    StepItem(step)
                }
            }

            Spacer(Modifier.weight(1f))

            Text(
                "Do not close the app.\nYour bank will ask for your UPI PIN — enter it on the secure bank screen.",
                fontSize = 13.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }

        // Fallback dialog
        if (showFallbackDialog) {
            AlertDialog(
                onDismissRequest = { showFallbackDialog = false },
                containerColor = CardBackground,
                title = { Text("USSD not available", color = TextPrimary) },
                text = {
                    Text(
                        "Automated USSD is not available on this device. We'll open the phone dialer so you can complete the transfer.\n\nSelect Send Money → UPI ID and enter the details.",
                        color = TextSecondary,
                        lineHeight = 22.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showFallbackDialog = false
                            scope.launch { repository.markCancelled(txnId) }
                            onFallbackDialer()
                            onComplete(txnId)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                    ) {
                        Text("Open Dialer")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showFallbackDialog = false
                        scope.launch { repository.markCancelled(txnId) }
                        onComplete(txnId)
                    }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun StepItem(step: USSDStep) {
    val color = when (step.state) {
        USSDState.COMPLETED -> SuccessGreen
        USSDState.FAILED, USSDState.FALLBACK_TO_DIALER -> FailureRed
        else -> AccentBlue
    }

    val icon = when (step.state) {
        USSDState.COMPLETED -> Icons.Default.CheckCircle
        USSDState.FAILED -> Icons.Default.Cancel
        USSDState.FALLBACK_TO_DIALER -> Icons.Default.PhoneForwarded
        else -> Icons.Default.RadioButtonChecked
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CardBackground
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(step.description, fontSize = 14.sp, color = TextPrimary)
        }
    }
}
