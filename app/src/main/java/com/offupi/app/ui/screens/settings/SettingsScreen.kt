package com.offupi.app.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offupi.app.data.repository.PaymentRepository
import com.offupi.app.security.AppPinManager
import com.offupi.app.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    pinManager: AppPinManager,
    repository: PaymentRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = { Text("Settings", color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Security section
            Text("Security", fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))

            SettingsItem(
                icon = Icons.Default.Lock,
                title = "App PIN",
                subtitle = "Change your 4-digit PIN"
            ) {
                Toast.makeText(context, "PIN change: coming soon", Toast.LENGTH_SHORT).show()
            }

            SettingsItem(
                icon = Icons.Default.Fingerprint,
                title = "Biometric Unlock",
                subtitle = "Use fingerprint to authenticate"
            ) {
                Toast.makeText(context, "Biometric: coming soon", Toast.LENGTH_SHORT).show()
            }

            Spacer(Modifier.height(8.dp))

            // Payment section
            Text("Payments", fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))

            SettingsItem(
                icon = Icons.Default.SimCard,
                title = "SIM Selection",
                subtitle = "Choose which SIM for USSD"
            ) {
                Toast.makeText(context, "SIM selection: coming soon", Toast.LENGTH_SHORT).show()
            }

            SettingsItem(
                icon = Icons.Default.Info,
                title = "Transaction Limit",
                subtitle = "Per transaction: ₹50,000"
            ) {}

            Spacer(Modifier.height(8.dp))

            // Privacy section
            Text("Privacy & Data", fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))

            SettingsItem(
                icon = Icons.Default.Security,
                title = "Privacy",
                subtitle = "No PIN stored • No SMS read • No cloud sync"
            ) {}

            SettingsItem(
                icon = Icons.Default.DeleteForever,
                title = "Delete All Data",
                subtitle = "Remove all transactions and reset app",
                destructive = true
            ) {
                showDeleteDialog = true
            }

            Spacer(Modifier.weight(1f))

            Text(
                "OffUPI v1.0.0\nOffline UPI Payment Initiator\nPayments via *99# (USSD)",
                fontSize = 12.sp,
                color = TextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.padding(8.dp)
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                containerColor = CardBackground,
                title = { Text("Delete all data?", color = TextPrimary) },
                text = { Text("This will remove all transactions and reset the wallet. This cannot be undone.", color = TextSecondary) },
                confirmButton = {
                    Button(
                        onClick = {
                            scope.launch {
                                repository.deleteAllData()
                                pinManager.resetAll()
                            }
                            showDeleteDialog = false
                            Toast.makeText(context, "All data deleted", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FailureRed)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    destructive: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = CardBackground
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (destructive) FailureRed else TextSecondary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (destructive) FailureRed else TextPrimary
                )
                Text(subtitle, fontSize = 12.sp, color = TextSecondary)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary.copy(alpha = 0.5f))
        }
    }
}
