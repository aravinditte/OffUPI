package com.offupi.app.engine.ussd

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import androidx.core.content.ContextCompat

/**
 * SIM selector using SubscriptionManager.
 * Lists available SIMs for dual-SIM devices.
 * Falls back gracefully if permission denied.
 */
class SimSelector(private val context: Context) {

    data class SimInfo(
        val subscriptionId: Int,
        val displayName: String,
        val carrierName: String,
        val slotIndex: Int
    )

    fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun getAvailableSims(): List<SimInfo> {
        if (!hasPermission()) return emptyList()

        return try {
            val subManager = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE)
                as SubscriptionManager
            @Suppress("MissingPermission")
            val subs: List<SubscriptionInfo> = subManager.activeSubscriptionInfoList ?: emptyList()
            subs.map { sub ->
                SimInfo(
                    subscriptionId = sub.subscriptionId,
                    displayName = sub.displayName?.toString() ?: "SIM ${sub.simSlotIndex + 1}",
                    carrierName = sub.carrierName?.toString() ?: "Unknown",
                    slotIndex = sub.simSlotIndex
                )
            }
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    fun getDefaultSimIndex(): Int = 0
}
