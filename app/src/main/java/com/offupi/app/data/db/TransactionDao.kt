package com.offupi.app.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(txn: TransactionEntity)

    @Update
    suspend fun update(txn: TransactionEntity)

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun getAllFlow(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    suspend fun getAll(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE txnId = :txnId")
    suspend fun getById(txnId: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE status = :status ORDER BY createdAt DESC")
    suspend fun getByStatus(status: TxnStatus): List<TransactionEntity>

    @Query("UPDATE transactions SET status = :status, completedAt = :completedAt, failureReason = :reason, ussdMessage = :msg, completedReference = :ref WHERE txnId = :txnId")
    suspend fun updateStatus(
        txnId: String,
        status: TxnStatus,
        completedAt: Long? = null,
        reason: String? = null,
        msg: String? = null,
        ref: String? = null
    )

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun count(): Int
}
