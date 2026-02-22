package com.offupi.app.engine.qr

/**
 * Parsed UPI payment info from a QR code.
 */
data class UPIPaymentInfo(
    val upiId: String,         // pa — e.g. merchant@bank
    val payeeName: String?,    // pn — e.g. ABC Store  
    val amount: Long?,         // am — in paise (parsed from rupees)
    val rawUri: String         // original QR content
)

/**
 * Parses and validates UPI payment URIs.
 * 
 * Supported format: upi://pay?pa=...&pn=...&am=...
 */
object UPIParser {

    private val UPI_ID_REGEX = Regex("^[a-zA-Z0-9._-]+@[a-zA-Z0-9]+$")

    sealed class ParseResult {
        data class Success(val info: UPIPaymentInfo) : ParseResult()
        data class Invalid(val reason: String) : ParseResult()
    }

    fun parse(qrContent: String): ParseResult {
        val trimmed = qrContent.trim()

        // Must start with upi://pay
        if (!trimmed.lowercase().startsWith("upi://pay")) {
            return ParseResult.Invalid("Not a UPI payment QR")
        }

        // Extract query parameters
        val queryStart = trimmed.indexOf('?')
        if (queryStart == -1) {
            return ParseResult.Invalid("No parameters in UPI URI")
        }

        val params = parseQueryParams(trimmed.substring(queryStart + 1))

        // pa (payee address) is required
        val pa = params["pa"]
        if (pa.isNullOrBlank()) {
            return ParseResult.Invalid("Missing payee UPI ID (pa)")
        }

        // Validate UPI ID format
        if (!UPI_ID_REGEX.matches(pa)) {
            return ParseResult.Invalid("Invalid UPI ID format: $pa")
        }

        // pn (payee name) — optional but preferred
        val pn = params["pn"]?.let { java.net.URLDecoder.decode(it, "UTF-8") }

        // am (amount in rupees) — optional
        val amountPaise = params["am"]?.let { amStr ->
            try {
                val rupees = amStr.toDouble()
                if (rupees <= 0) null
                else (rupees * 100).toLong()
            } catch (_: NumberFormatException) {
                null
            }
        }

        return ParseResult.Success(
            UPIPaymentInfo(
                upiId = pa,
                payeeName = pn ?: pa.substringBefore('@'),
                amount = amountPaise,
                rawUri = trimmed
            )
        )
    }

    private fun parseQueryParams(query: String): Map<String, String> {
        return query.split('&')
            .mapNotNull { param ->
                val parts = param.split('=', limit = 2)
                if (parts.size == 2) parts[0].lowercase() to parts[1]
                else null
            }
            .toMap()
    }

    /** Format paise to display rupees */
    fun formatAmount(paise: Long): String {
        val rupees = paise / 100
        val p = paise % 100
        return if (p == 0L) "₹$rupees" else "₹$rupees.${p.toString().padStart(2, '0')}"
    }
}
