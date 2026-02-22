package com.offupi.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TxnStatus {
    CREATED,
    USSD_STARTED,
    PIN_REQUESTED,
    COMPLETED,
    FAILED,
    CANCELLED
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey
    val txnId: String,
    val upiId: String,
    val payeeName: String,
    val amount: Long,                // paise
    val status: TxnStatus = TxnStatus.CREATED,
    val ussdCode: String = "*99#",
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val failureReason: String? = null,
    val ussdMessage: String? = null,
    val completedReference: String? = null
)
