package com.offupi.app.engine.ussd

/**
 * Parses USSD response strings to determine success, failure, or prompt type.
 * Uses prioritized regex patterns matching NPCI *99# responses.
 */
object ResponseParser {

    // ── Success patterns ────────────────────────────────────
    private val SUCCESS_PATTERNS = listOf(
        Regex("(?i)\\b(transaction|txn)\\s*(successful|success|completed)\\b"),
        Regex("(?i)\\btransfer\\s*(successful|success|completed)\\b"),
        Regex("(?i)\\bmoney\\s*(sent|transferred)\\s*(successfully)?\\b"),
        Regex("(?i)\\bpayment\\s*(successful|success|done)\\b")
    )

    // Reference ID extraction
    private val REF_PATTERNS = listOf(
        Regex("(?i)ref(?:erence)?[:\\s]*([A-Z0-9-]+)"),
        Regex("(?i)txn\\s*(?:id)?[:\\s]*([A-Z0-9-]+)"),
        Regex("(?i)utr[:\\s]*([A-Z0-9]+)")
    )

    // ── Failure patterns ────────────────────────────────────
    private val FAILURE_PATTERNS = listOf(
        Regex("(?i)\\b(failed|failure|unsuccessful)\\b"),
        Regex("(?i)\\binsufficient\\s*(balance|fund)\\b"),
        Regex("(?i)\\binvalid\\s*pin\\b"),
        Regex("(?i)\\brequest\\s*cancelled\\b"),
        Regex("(?i)\\bsession\\s*(timed?\\s*out|expired)\\b"),
        Regex("(?i)\\btimeout\\b"),
        Regex("(?i)\\bdeclined\\b"),
        Regex("(?i)\\bblocked\\b"),
        Regex("(?i)\\binvalid\\s*(vpa|upi\\s*id|beneficiary)\\b")
    )

    // ── Prompt patterns ─────────────────────────────────────
    private val PROMPT_PATTERNS = listOf(
        PromptType.ENTER_VPA to Regex("(?i)(enter|type).*(vpa|upi\\s*id|beneficiary)"),
        PromptType.ENTER_AMOUNT to Regex("(?i)(enter|type).*(amount|rupee|rs)"),
        PromptType.CONFIRM to Regex("(?i)(confirm|yes.*no)"),
        PromptType.PIN_ENTRY to Regex("(?i)(enter|type).*(pin|mpin|upi\\s*pin)"),
        PromptType.MENU_MAIN to Regex("(?i)(welcome|send\\s*money|check\\s*balance)"),
        PromptType.MENU_SEND_MONEY to Regex("(?i)(mobile|upi\\s*id|bank\\s*account)"),
        PromptType.MORE_OPTIONS to Regex("(?i)(more|press.*#|next\\s*page)")
    )

    fun parse(response: String): USSDResult {
        val trimmed = response.trim()

        // Check success first (highest priority)
        for (pattern in SUCCESS_PATTERNS) {
            if (pattern.containsMatchIn(trimmed)) {
                val ref = extractReference(trimmed)
                return USSDResult.Success(reference = ref, rawMessage = trimmed)
            }
        }

        // Check failure
        for (pattern in FAILURE_PATTERNS) {
            if (pattern.containsMatchIn(trimmed)) {
                val reason = mapFailureReason(trimmed)
                return USSDResult.Failure(reason = reason, rawMessage = trimmed)
            }
        }

        // Check prompts
        for ((promptType, pattern) in PROMPT_PATTERNS) {
            if (pattern.containsMatchIn(trimmed)) {
                return USSDResult.Prompt(promptType = promptType, rawMessage = trimmed)
            }
        }

        return USSDResult.Unknown(rawMessage = trimmed)
    }

    private fun extractReference(msg: String): String? {
        for (pattern in REF_PATTERNS) {
            val match = pattern.find(msg)
            if (match != null && match.groupValues.size > 1) {
                return match.groupValues[1]
            }
        }
        return null
    }

    private fun mapFailureReason(msg: String): String {
        val lower = msg.lowercase()
        return when {
            "insufficient" in lower -> "Insufficient funds"
            "invalid pin" in lower -> "Incorrect UPI PIN"
            "cancelled" in lower -> "Transaction cancelled"
            "timeout" in lower || "timed out" in lower -> "Session timed out"
            "blocked" in lower -> "Account blocked"
            "invalid vpa" in lower || "invalid upi" in lower -> "Invalid UPI ID"
            "declined" in lower -> "Transaction declined"
            else -> "Payment failed"
        }
    }

    /** Remove PIN-like sequences before storing */
    fun sanitize(msg: String?): String? {
        return msg?.replace(Regex("\\b\\d{4,6}\\b"), "****")
    }
}
