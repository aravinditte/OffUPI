package com.offupi.app.engine.ussd

/**
 * USSD engine state machine states.
 */
enum class USSDState {
    IDLE,
    SESSION_STARTED,
    AWAIT_PROMPT,
    INPUT_PENDING,
    PIN_ENTRY,
    COMPLETED,
    FAILED,
    FALLBACK_TO_DIALER
}

/**
 * Result of parsing a USSD response.
 */
sealed class USSDResult {
    data class Success(val reference: String?, val rawMessage: String) : USSDResult()
    data class Failure(val reason: String, val rawMessage: String) : USSDResult()
    data class Prompt(val promptType: PromptType, val rawMessage: String) : USSDResult()
    data class Unknown(val rawMessage: String) : USSDResult()
}

enum class PromptType {
    MENU_MAIN,
    MENU_SEND_MONEY,
    ENTER_VPA,
    ENTER_AMOUNT,
    CONFIRM,
    PIN_ENTRY,
    MORE_OPTIONS
}

/**
 * A step in the USSD interactive flow.
 */
data class USSDStep(
    val description: String,
    val state: USSDState,
    val response: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
