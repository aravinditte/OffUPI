package com.offupi.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallet")
data class WalletEntity(
    @PrimaryKey
    val walletId: String = "default",
    val balance: Long = 0L,          // paise
    val lastCounter: Long = 0L,
    val lastUpdated: Long = System.currentTimeMillis()
)
