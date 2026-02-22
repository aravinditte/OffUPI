package com.offupi.app.ui

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.offupi.app.OffUPIApp
import com.offupi.app.data.repository.PaymentRepository
import com.offupi.app.engine.ussd.USSDEngine
import com.offupi.app.security.AppPinManager
import com.offupi.app.ui.screens.amount.AmountScreen
import com.offupi.app.ui.screens.history.HistoryScreen
import com.offupi.app.ui.screens.home.HomeScreen
import com.offupi.app.ui.screens.processing.ProcessingScreen
import com.offupi.app.ui.screens.result.ResultScreen
import com.offupi.app.ui.screens.scan.ScanScreen
import com.offupi.app.ui.screens.settings.SettingsScreen
import com.offupi.app.ui.screens.setup.PermissionsScreen
import com.offupi.app.ui.screens.setup.PinConfirmScreen
import com.offupi.app.ui.screens.setup.PinSetupScreen
import com.offupi.app.ui.screens.setup.WelcomeScreen

@Composable
fun OffUPIRoot() {
    val context = LocalContext.current
    val app = context.applicationContext as OffUPIApp
    val navController = rememberNavController()

    val pinManager = remember { AppPinManager(context) }
    val repository = remember { PaymentRepository(app.database) }
    val ussdEngine = remember { USSDEngine(context) }

    val startRoute = if (pinManager.isSetupComplete) "home" else "setup/welcome"

    NavHost(navController = navController, startDestination = startRoute) {

        // ── Setup Flow ──────────────────────────────────────
        composable("setup/welcome") {
            WelcomeScreen(
                onGetStarted = { navController.navigate("setup/permissions") }
            )
        }

        composable("setup/permissions") {
            PermissionsScreen(
                onAllGranted = { navController.navigate("setup/pin") }
            )
        }

        composable("setup/pin") {
            PinSetupScreen(
                onPinSet = { pin ->
                    navController.navigate("setup/confirm/$pin")
                }
            )
        }

        composable(
            "setup/confirm/{pin}",
            arguments = listOf(navArgument("pin") { type = NavType.StringType })
        ) { backStackEntry ->
            val pin = backStackEntry.arguments?.getString("pin") ?: ""
            PinConfirmScreen(
                originalPin = pin,
                pinManager = pinManager,
                repository = repository,
                onComplete = {
                    navController.navigate("home") {
                        popUpTo("setup/welcome") { inclusive = true }
                    }
                }
            )
        }

        // ── Main Screens ────────────────────────────────────
        composable("home") {
            HomeScreen(
                repository = repository,
                onScanPay = { navController.navigate("scan") },
                onHistory = { navController.navigate("history") },
                onSettings = { navController.navigate("settings") }
            )
        }

        composable("scan") {
            ScanScreen(
                onQRParsed = { upiId, name, amount ->
                    val amountArg = amount?.toString() ?: "0"
                    navController.navigate("amount/$upiId/$name/$amountArg")
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            "amount/{upiId}/{name}/{amount}",
            arguments = listOf(
                navArgument("upiId") { type = NavType.StringType },
                navArgument("name") { type = NavType.StringType },
                navArgument("amount") { type = NavType.LongType; defaultValue = 0L }
            )
        ) { backStackEntry ->
            val upiId = backStackEntry.arguments?.getString("upiId") ?: ""
            val name = backStackEntry.arguments?.getString("name") ?: ""
            val amount = backStackEntry.arguments?.getLong("amount") ?: 0L
            AmountScreen(
                upiId = upiId,
                payeeName = name,
                prefilledAmountPaise = amount,
                pinManager = pinManager,
                repository = repository,
                onProceed = { txnId ->
                    navController.navigate("processing/$txnId") {
                        popUpTo("home")
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            "processing/{txnId}",
            arguments = listOf(navArgument("txnId") { type = NavType.StringType })
        ) { backStackEntry ->
            val txnId = backStackEntry.arguments?.getString("txnId") ?: ""
            ProcessingScreen(
                txnId = txnId,
                repository = repository,
                ussdEngine = ussdEngine,
                onComplete = { resultTxnId ->
                    navController.navigate("result/$resultTxnId") {
                        popUpTo("home")
                    }
                },
                onFallbackDialer = {
                    ussdEngine.openDialerFallback()
                }
            )
        }

        composable(
            "result/{txnId}",
            arguments = listOf(navArgument("txnId") { type = NavType.StringType })
        ) { backStackEntry ->
            val txnId = backStackEntry.arguments?.getString("txnId") ?: ""
            ResultScreen(
                txnId = txnId,
                repository = repository,
                onDone = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onRetry = { upiId, name, amount ->
                    navController.navigate("amount/$upiId/$name/$amount") {
                        popUpTo("home")
                    }
                }
            )
        }

        composable("history") {
            HistoryScreen(
                repository = repository,
                onBack = { navController.popBackStack() },
                onTxnClick = { /* detail view — future */ }
            )
        }

        composable("settings") {
            SettingsScreen(
                pinManager = pinManager,
                repository = repository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
