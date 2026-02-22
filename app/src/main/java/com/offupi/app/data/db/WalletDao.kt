package com.offupi.app.data.db

import androidx.room.*

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallet WHERE walletId = 'default'")
    suspend fun getWallet(): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(wallet: WalletEntity)

    @Query("UPDATE wallet SET balance = :balance, lastUpdated = :now WHERE walletId = 'default'")
    suspend fun updateBalance(balance: Long, now: Long = System.currentTimeMillis())

    @Query("UPDATE wallet SET lastCounter = :counter, lastUpdated = :now WHERE walletId = 'default'")
    suspend fun updateCounter(counter: Long, now: Long = System.currentTimeMillis())
}
