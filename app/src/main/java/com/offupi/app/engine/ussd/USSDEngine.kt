package com.offupi.app.engine.ussd

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.telephony.TelephonyManager
import android.telephony.TelephonyManager.UssdResponseCallback
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Production USSD engine that drives *99# interactive sessions.
 * Uses TelephonyManager.sendUssdRequest() on API 26+.
 * Falls back to ACTION_DIAL when automated USSD is blocked.
 */
class USSDEngine(private val context: Context) {

    private val telephonyManager =
        context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    private val menuMapping = BankMenuMapping(context)
    private val handler = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow(USSDState.IDLE)
    val state: StateFlow<USSDState> = _state

    private val _steps = MutableStateFlow<List<USSDStep>>(emptyList())
    val steps: StateFlow<List<USSDStep>> = _steps

    private val _currentMessage = MutableStateFlow<String?>(null)
    val currentMessage: StateFlow<String?> = _currentMessage

    private var sessionStartTime = 0L
    private val SESSION_TIMEOUT_MS = 90_000L
    private val STEP_TIMEOUT_MS = 30_000L

    // Payment details for the current session
    private var targetUpiId: String = ""
    private var targetAmountRupees: String = ""

    /**
     * Start a full USSD payment session.
     * @param upiId The payee VPA (e.g. merchant@bank)
     * @param amountPaise Amount in paise
     */
    suspend fun startPayment(upiId: String, amountPaise: Long): USSDResult {
        targetUpiId = upiId
        targetAmountRupees = (amountPaise / 100).toString()
        sessionStartTime = System.currentTimeMillis()

        _state.value = USSDState.SESSION_STARTED
        _steps.value = emptyList()
        addStep("Dialing *99#", USSDState.SESSION_STARTED)

        // Step 1: Dial *99#
        val initialResponse = sendUssdStep("*99#")
            ?: return fallbackToDialer("Cannot connect to USSD service")

        addStep("Connected to bank", USSDState.AWAIT_PROMPT)
        val parsed1 = ResponseParser.parse(initialResponse)

        // Step 2: Select "Send Money" from main menu
        val mapping = menuMapping.getMapping()
        _state.value = USSDState.INPUT_PENDING
        addStep("Selecting Send Money", USSDState.INPUT_PENDING)

        val sendMoneyResponse = sendUssdStep(mapping.sendMoneyOption)
            ?: return failSession("Lost connection after Send Money selection")

        val parsed2 = ResponseParser.parse(sendMoneyResponse)

        // Step 3: Select "UPI ID" option
        addStep("Selecting UPI ID option", USSDState.INPUT_PENDING)
        val upiIdResponse = sendUssdStep(mapping.upiIdOption)
            ?: return failSession("Lost connection after UPI ID selection")

        // Step 4: Enter the VPA (UPI ID)
        addStep("Sending payee details: $upiId", USSDState.INPUT_PENDING)
        val vpaResponse = sendUssdStep(upiId)
            ?: return failSession("Lost connection after VPA entry")

        val parsedVpa = ResponseParser.parse(vpaResponse)
        if (parsedVpa is USSDResult.Failure) return parsedVpa

        // Step 5: Enter amount
        addStep("Sending amount: ₹$targetAmountRupees", USSDState.INPUT_PENDING)
        val amountResponse = sendUssdStep(targetAmountRupees)
            ?: return failSession("Lost connection after amount entry")

        val parsedAmount = ResponseParser.parse(amountResponse)
        if (parsedAmount is USSDResult.Failure) return parsedAmount

        // Step 6: Confirm
        addStep("Confirming transaction", USSDState.INPUT_PENDING)
        val confirmResponse = sendUssdStep(mapping.confirmYes)
            ?: return failSession("Lost connection during confirmation")

        val parsedConfirm = ResponseParser.parse(confirmResponse)

        // At this point, bank should show PIN entry screen
        _state.value = USSDState.PIN_ENTRY
        addStep("Awaiting bank PIN entry", USSDState.PIN_ENTRY)

        // The PIN entry is handled by the OS/bank — we wait for final response
        // The confirm response might already be the final response
        return when (parsedConfirm) {
            is USSDResult.Success -> {
                _state.value = USSDState.COMPLETED
                addStep("Payment successful", USSDState.COMPLETED)
                parsedConfirm
            }
            is USSDResult.Failure -> {
                _state.value = USSDState.FAILED
                addStep("Payment failed: ${parsedConfirm.reason}", USSDState.FAILED)
                parsedConfirm
            }
            is USSDResult.Prompt -> {
                if (parsedConfirm.promptType == PromptType.PIN_ENTRY) {
                    // Bank is asking for PIN — wait for next response 
                    _state.value = USSDState.PIN_ENTRY
                    addStep("Bank requesting UPI PIN", USSDState.PIN_ENTRY)
                    // The final result comes after PIN entry
                    waitForFinalResponse()
                } else {
                    USSDResult.Unknown(rawMessage = confirmResponse)
                }
            }
            is USSDResult.Unknown -> {
                // Treat as pending — might still succeed
                USSDResult.Unknown(rawMessage = confirmResponse)
            }
        }
    }

    /**
     * Send a single USSD request and wait for response.
     * Returns null on failure/timeout.
     */
    private suspend fun sendUssdStep(request: String): String? {
        if (isSessionTimedOut()) return null

        return withTimeoutOrNull(STEP_TIMEOUT_MS) {
            suspendCancellableCoroutine { continuation ->
                try {
                    telephonyManager.sendUssdRequest(
                        request,
                        object : UssdResponseCallback() {
                            override fun onReceiveUssdResponse(
                                telephonyManager: TelephonyManager,
                                request: String,
                                response: CharSequence
                            ) {
                                val msg = response.toString()
                                _currentMessage.value = msg
                                if (continuation.isActive) {
                                    continuation.resume(msg) {}
                                }
                            }

                            override fun onReceiveUssdResponseFailed(
                                telephonyManager: TelephonyManager,
                                request: String,
                                failureCode: Int
                            ) {
                                _currentMessage.value = "USSD failed (code: $failureCode)"
                                if (continuation.isActive) {
                                    continuation.resume(null) {}
                                }
                            }
                        },
                        handler
                    )
                } catch (e: SecurityException) {
                    // Permission denied
                    _currentMessage.value = "USSD permission denied"
                    if (continuation.isActive) {
                        continuation.resume(null) {}
                    }
                } catch (e: Exception) {
                    _currentMessage.value = "USSD error: ${e.message}"
                    if (continuation.isActive) {
                        continuation.resume(null) {}
                    }
                }
            }
        }
    }

    private suspend fun waitForFinalResponse(): USSDResult {
        // Wait up to 60 seconds for user to enter PIN and bank to respond
        delay(2000)
        val lastMsg = _currentMessage.value ?: return USSDResult.Unknown("No final response")
        val result = ResponseParser.parse(lastMsg)
        return when (result) {
            is USSDResult.Success -> {
                _state.value = USSDState.COMPLETED
                addStep("Payment successful", USSDState.COMPLETED)
                result
            }
            is USSDResult.Failure -> {
                _state.value = USSDState.FAILED
                addStep("Payment failed: ${result.reason}", USSDState.FAILED)
                result
            }
            else -> USSDResult.Unknown(rawMessage = lastMsg)
        }
    }

    /**
     * Open system dialer with *99# as fallback.
     */
    fun openDialerFallback() {
        _state.value = USSDState.FALLBACK_TO_DIALER
        addStep("Opening phone dialer", USSDState.FALLBACK_TO_DIALER)
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:" + Uri.encode("*99#"))
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }

    private fun fallbackToDialer(reason: String): USSDResult {
        _state.value = USSDState.FALLBACK_TO_DIALER
        addStep("Fallback: $reason", USSDState.FALLBACK_TO_DIALER)
        return USSDResult.Failure(reason = reason, rawMessage = "USSD unavailable. Use dialer.")
    }

    private fun failSession(reason: String): USSDResult {
        _state.value = USSDState.FAILED
        addStep(reason, USSDState.FAILED)
        return USSDResult.Failure(reason = reason, rawMessage = reason)
    }

    private fun isSessionTimedOut(): Boolean {
        return System.currentTimeMillis() - sessionStartTime > SESSION_TIMEOUT_MS
    }

    private fun addStep(description: String, state: USSDState) {
        val step = USSDStep(description = description, state = state)
        _steps.value = _steps.value + step
    }

    fun reset() {
        _state.value = USSDState.IDLE
        _steps.value = emptyList()
        _currentMessage.value = null
        targetUpiId = ""
        targetAmountRupees = ""
    }
}
