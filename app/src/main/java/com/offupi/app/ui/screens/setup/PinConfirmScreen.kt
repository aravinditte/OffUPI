package com.offupi.app.ui.screens.setup

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offupi.app.data.repository.PaymentRepository
import com.offupi.app.security.AppPinManager
import com.offupi.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun PinConfirmScreen(
    originalPin: String,
    pinManager: AppPinManager,
    repository: PaymentRepository,
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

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
            Text(
                "Confirm your PIN",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Enter the same PIN again",
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            if (error != null) {
                Spacer(Modifier.height(12.dp))
                Text(error!!, fontSize = 14.sp, color = FailureRed)
            }

            Spacer(Modifier.height(48.dp))
            PinDots(length = pin.length)
            Spacer(Modifier.height(48.dp))

            PinNumpad(
                onDigit = { if (pin.length < 4) pin += it },
                onDelete = { if (pin.isNotEmpty()) pin = pin.dropLast(1) }
            )
        }

        Button(
            onClick = {
                if (pin == originalPin) {
                    pinManager.setPin(pin)
                    scope.launch {
                        repository.initWallet()
                    }
                    Toast.makeText(context, "PIN set successfully", Toast.LENGTH_SHORT).show()
                    onComplete()
                } else {
                    error = "PINs don't match. Try again."
                    pin = ""
                }
            },
            enabled = pin.length == 4,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentBlue,
                disabledContainerColor = CardBackground
            )
        ) {
            Text("Confirm", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
