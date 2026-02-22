package com.offupi.app.data.repository

import com.offupi.app.data.db.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class PaymentRepository(private val db: OffUPIDatabase) {

    private val walletDao = db.walletDao()
    private val txnDao = db.transactionDao()

    // ── Wallet ──────────────────────────────────────────────

    suspend fun initWallet() {
        if (walletDao.getWallet() == null) {
            walletDao.upsert(WalletEntity())
        }
    }

    suspend fun getWallet(): WalletEntity {
        return walletDao.getWallet() ?: WalletEntity().also { walletDao.upsert(it) }
    }

    suspend fun updateBalance(paise: Long) = walletDao.updateBalance(paise)

    suspend fun nextCounter(): Long {
        val wallet = getWallet()
        val next = wallet.lastCounter + 1
        walletDao.updateCounter(next)
        return next
    }

    // ── Transactions ────────────────────────────────────────

    suspend fun createTransaction(upiId: String, payeeName: String, amountPaise: Long): TransactionEntity {
        val txn = TransactionEntity(
            txnId = UUID.randomUUID().toString(),
            upiId = upiId,
            payeeName = payeeName,
            amount = amountPaise
        )
        txnDao.insert(txn)
        return txn
    }

    fun transactionsFlow(): Flow<List<TransactionEntity>> = txnDao.getAllFlow()

    suspend fun getTransaction(txnId: String) = txnDao.getById(txnId)

    suspend fun getAllTransactions() = txnDao.getAll()

    suspend fun markUssdStarted(txnId: String) {
        txnDao.updateStatus(txnId, TxnStatus.USSD_STARTED)
    }

    suspend fun markPinRequested(txnId: String) {
        txnDao.updateStatus(txnId, TxnStatus.PIN_REQUESTED)
    }

    suspend fun markCompleted(txnId: String, reference: String?, ussdMsg: String?) {
        txnDao.updateStatus(
            txnId = txnId,
            status = TxnStatus.COMPLETED,
            completedAt = System.currentTimeMillis(),
            ref = reference,
            msg = sanitizeUssdMessage(ussdMsg)
        )
    }

    suspend fun markFailed(txnId: String, reason: String?, ussdMsg: String?) {
        txnDao.updateStatus(
            txnId = txnId,
            status = TxnStatus.FAILED,
            completedAt = System.currentTimeMillis(),
            reason = reason,
            msg = sanitizeUssdMessage(ussdMsg)
        )
    }

    suspend fun markCancelled(txnId: String) {
        txnDao.updateStatus(
            txnId = txnId,
            status = TxnStatus.CANCELLED,
            completedAt = System.currentTimeMillis()
        )
    }

    suspend fun deleteAllData() {
        txnDao.deleteAll()
        walletDao.upsert(WalletEntity())
    }

    /** Strip PIN-like numeric sequences (4-6 digits) from USSD messages */
    private fun sanitizeUssdMessage(msg: String?): String? {
        return msg?.replace(Regex("\\b\\d{4,6}\\b"), "****")
    }
}
