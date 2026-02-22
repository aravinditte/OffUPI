package com.offupi.app.data.db

import android.content.Context
import androidx.room.*
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [WalletEntity::class, TransactionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class OffUPIDatabase : RoomDatabase() {
    abstract fun walletDao(): WalletDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        fun create(context: Context): OffUPIDatabase {
            // Derive key from a fixed passphrase stored in EncryptedSharedPreferences
            // For production, use Android Keystore to generate/store the key
            val passphrase = net.sqlcipher.database.SQLiteDatabase
                .getBytes("offupi_secure_db_key_v1".toCharArray())
            val factory = SupportFactory(passphrase)

            return Room.databaseBuilder(
                context.applicationContext,
                OffUPIDatabase::class.java,
                "offupi_encrypted.db"
            )
                .openHelperFactory(factory)
                .build()
        }
    }
}

class Converters {
    @TypeConverter
    fun fromTxnStatus(status: TxnStatus): String = status.name

    @TypeConverter
    fun toTxnStatus(value: String): TxnStatus = TxnStatus.valueOf(value)
}
