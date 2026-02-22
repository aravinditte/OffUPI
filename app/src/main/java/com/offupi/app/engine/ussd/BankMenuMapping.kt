package com.offupi.app.engine.ussd

import android.content.Context
import org.json.JSONObject

/**
 * Per-bank USSD menu mapping table.
 * Maps bank/carrier-specific menu indices and wording.
 * Loaded from res/raw/bank_menu_mapping.json.
 */
class BankMenuMapping(context: Context) {

    data class MenuMapping(
        val sendMoneyOption: String = "1",
        val upiIdOption: String = "2",
        val confirmYes: String = "1",
        val confirmNo: String = "2"
    )

    private val mappings = mutableMapOf<String, MenuMapping>()
    private val defaultMapping = MenuMapping()

    init {
        try {
            val json = context.resources.openRawResource(
                context.resources.getIdentifier("bank_menu_mapping", "raw", context.packageName)
            ).bufferedReader().readText()

            val root = JSONObject(json)
            val banks = root.optJSONArray("banks")
            if (banks != null) {
                for (i in 0 until banks.length()) {
                    val bank = banks.getJSONObject(i)
                    val id = bank.getString("id")
                    mappings[id] = MenuMapping(
                        sendMoneyOption = bank.optString("send_money_option", "1"),
                        upiIdOption = bank.optString("upi_id_option", "2"),
                        confirmYes = bank.optString("confirm_yes", "1"),
                        confirmNo = bank.optString("confirm_no", "2")
                    )
                }
            }
        } catch (_: Exception) {
            // Use defaults if mapping file not found
        }
    }

    fun getMapping(bankId: String? = null): MenuMapping {
        return bankId?.let { mappings[it] } ?: defaultMapping
    }
}
