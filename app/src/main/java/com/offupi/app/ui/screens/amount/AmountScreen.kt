package com.offupi.app.ui.screens.amount

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.offupi.app.security.AppPinManager
import com.offupi.app.ui.screens.setup.PinDots
import com.offupi.app.ui.screens.setup.PinNumpad
import com.offupi.app.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmountScreen(
    upiId: String,
    payeeName: String,
    prefilledAmountPaise: Long,
    pinManager: AppPinManager,
    repository: PaymentRepository,
    onProceed: (String) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var amountStr by remember { mutableStateOf(if (prefilledAmountPaise > 0) (prefilledAmountPaise / 100).toString() else "") }
    var showPinVerify by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    val amountVal = amountStr.toLongOrNull() ?: 0L
    val isValid = amountVal in 1..50000

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = { Text("Pay", color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        }
    ) { padding ->
        if (!showPinVerify) {
            // Amount entry
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Payee info
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(44.dp).background(AccentBlue.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(payeeName, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                            Text(upiId, fontSize = 13.sp, color = TextSecondary)
                        }
                    }
                }

                Spacer(Modifier.height(40.dp))

                // Amount display
                Text("₹", fontSize = 24.sp, color = TextSecondary, fontWeight = FontWeight.Light)
                Text(
                    if (amountStr.isEmpty()) "0" else amountStr,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (amountStr.isEmpty()) TextSecondary.copy(alpha = 0.3f) else TextPrimary
                )

                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error!!, fontSize = 13.sp, color = FailureRed)
                }

                Spacer(Modifier.height(32.dp))

                // Numpad
                AmountNumpad(
                    onDigit = { if (amountStr.length < 6) amountStr += it },
                    onDelete = { if (amountStr.isNotEmpty()) amountStr = amountStr.dropLast(1) }
                )

                Spacer(Modifier.weight(1f))

                // Pay Now button
                Button(
                    onClick = {
                        if (!isValid) {
                            error = "Amount must be between ₹1 and ₹50,000"
                        } else {
                            showPinVerify = true
                        }
                    },
                    enabled = isValid && !isProcessing,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentBlue,
                        disabledContainerColor = CardBackground
                    )
                ) {
                    Text("Pay Now", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            // PIN verification
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Enter App PIN", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Text("Verify to pay ₹$amountStr to $payeeName", fontSize = 14.sp, color = TextSecondary, textAlign = TextAlign.Center)

                    if (pinError != null) {
                        Spacer(Modifier.height(12.dp))
                        Text(pinError!!, fontSize = 14.sp, color = FailureRed)
                    }

                    Spacer(Modifier.height(40.dp))
                    PinDots(length = pin.length)
                    Spacer(Modifier.height(40.dp))

                    PinNumpad(
                        onDigit = { if (pin.length < 4) pin += it },
                        onDelete = { if (pin.isNotEmpty()) pin = pin.dropLast(1) }
                    )
                }

                Button(
                    onClick = {
                        when (val result = pinManager.verifyPin(pin)) {
                            is AppPinManager.VerifyResult.Success -> {
                                isProcessing = true
                                scope.launch {
                                    val txn = repository.createTransaction(
                                        upiId = upiId,
                                        payeeName = payeeName,
                                        amountPaise = amountVal * 100
                                    )
                                    onProceed(txn.txnId)
                                }
                            }
                            is AppPinManager.VerifyResult.Failed -> {
                                pinError = "Incorrect PIN. ${result.attemptsRemaining} attempts remaining."
                                pin = ""
                            }
                            is AppPinManager.VerifyResult.LockedOut -> {
                                pinError = "Too many attempts. Try again in ${result.remainingMs / 1000}s."
                                pin = ""
                            }
                        }
                    },
                    enabled = pin.length == 4 && !isProcessing,
                    modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, disabledContainerColor = CardBackground)
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = TextPrimary, strokeWidth = 2.dp)
                    } else {
                        Text("Confirm Payment", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AmountNumpad(onDigit: (String) -> Unit, onDelete: () -> Unit) {
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "⌫")
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (row in keys) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (key in row) {
                    if (key.isEmpty()) {
                        Spacer(Modifier.size(64.dp))
                    } else {
                        FilledTonalButton(
                            onClick = { if (key == "⌫") onDelete() else onDigit(key) },
                            modifier = Modifier.size(64.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = CardBackground, contentColor = TextPrimary
                            )
                        ) {
                            Text(key, fontSize = 22.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}
