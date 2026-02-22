package com.offupi.app.data.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class TransactionDao_Impl implements TransactionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TransactionEntity> __insertionAdapterOfTransactionEntity;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<TransactionEntity> __updateAdapterOfTransactionEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdateStatus;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public TransactionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTransactionEntity = new EntityInsertionAdapter<TransactionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `transactions` (`txnId`,`upiId`,`payeeName`,`amount`,`status`,`ussdCode`,`createdAt`,`completedAt`,`failureReason`,`ussdMessage`,`completedReference`) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TransactionEntity entity) {
        statement.bindString(1, entity.getTxnId());
        statement.bindString(2, entity.getUpiId());
        statement.bindString(3, entity.getPayeeName());
        statement.bindLong(4, entity.getAmount());
        final String _tmp = __converters.fromTxnStatus(entity.getStatus());
        statement.bindString(5, _tmp);
        statement.bindString(6, entity.getUssdCode());
        statement.bindLong(7, entity.getCreatedAt());
        if (entity.getCompletedAt() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getCompletedAt());
        }
        if (entity.getFailureReason() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getFailureReason());
        }
        if (entity.getUssdMessage() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getUssdMessage());
        }
        if (entity.getCompletedReference() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getCompletedReference());
        }
      }
    };
    this.__updateAdapterOfTransactionEntity = new EntityDeletionOrUpdateAdapter<TransactionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `transactions` SET `txnId` = ?,`upiId` = ?,`payeeName` = ?,`amount` = ?,`status` = ?,`ussdCode` = ?,`createdAt` = ?,`completedAt` = ?,`failureReason` = ?,`ussdMessage` = ?,`completedReference` = ? WHERE `txnId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TransactionEntity entity) {
        statement.bindString(1, entity.getTxnId());
        statement.bindString(2, entity.getUpiId());
        statement.bindString(3, entity.getPayeeName());
        statement.bindLong(4, entity.getAmount());
        final String _tmp = __converters.fromTxnStatus(entity.getStatus());
        statement.bindString(5, _tmp);
        statement.bindString(6, entity.getUssdCode());
        statement.bindLong(7, entity.getCreatedAt());
        if (entity.getCompletedAt() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getCompletedAt());
        }
        if (entity.getFailureReason() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getFailureReason());
        }
        if (entity.getUssdMessage() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getUssdMessage());
        }
        if (entity.getCompletedReference() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getCompletedReference());
        }
        statement.bindString(12, entity.getTxnId());
      }
    };
    this.__preparedStmtOfUpdateStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE transactions SET status = ?, completedAt = ?, failureReason = ?, ussdMessage = ?, completedReference = ? WHERE txnId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM transactions";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final TransactionEntity txn, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfTransactionEntity.insert(txn);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final TransactionEntity txn, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfTransactionEntity.handle(txn);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateStatus(final String txnId, final TxnStatus status, final Long completedAt,
      final String reason, final String msg, final String ref,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateStatus.acquire();
        int _argIndex = 1;
        final String _tmp = __converters.fromTxnStatus(status);
        _stmt.bindString(_argIndex, _tmp);
        _argIndex = 2;
        if (completedAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, completedAt);
        }
        _argIndex = 3;
        if (reason == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, reason);
        }
        _argIndex = 4;
        if (msg == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, msg);
        }
        _argIndex = 5;
        if (ref == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, ref);
        }
        _argIndex = 6;
        _stmt.bindString(_argIndex, txnId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TransactionEntity>> getAllFlow() {
    final String _sql = "SELECT * FROM transactions ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"transactions"}, new Callable<List<TransactionEntity>>() {
      @Override
      @NonNull
      public List<TransactionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfUpiId = CursorUtil.getColumnIndexOrThrow(_cursor, "upiId");
          final int _cursorIndexOfPayeeName = CursorUtil.getColumnIndexOrThrow(_cursor, "payeeName");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfUssdCode = CursorUtil.getColumnIndexOrThrow(_cursor, "ussdCode");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final int _cursorIndexOfFailureReason = CursorUtil.getColumnIndexOrThrow(_cursor, "failureReason");
          final int _cursorIndexOfUssdMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "ussdMessage");
          final int _cursorIndexOfCompletedReference = CursorUtil.getColumnIndexOrThrow(_cursor, "completedReference");
          final List<TransactionEntity> _result = new ArrayList<TransactionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TransactionEntity _item;
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpUpiId;
            _tmpUpiId = _cursor.getString(_cursorIndexOfUpiId);
            final String _tmpPayeeName;
            _tmpPayeeName = _cursor.getString(_cursorIndexOfPayeeName);
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final TxnStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toTxnStatus(_tmp);
            final String _tmpUssdCode;
            _tmpUssdCode = _cursor.getString(_cursorIndexOfUssdCode);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpCompletedAt;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmpCompletedAt = null;
            } else {
              _tmpCompletedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            final String _tmpFailureReason;
            if (_cursor.isNull(_cursorIndexOfFailureReason)) {
              _tmpFailureReason = null;
            } else {
              _tmpFailureReason = _cursor.getString(_cursorIndexOfFailureReason);
            }
            final String _tmpUssdMessage;
            if (_cursor.isNull(_cursorIndexOfUssdMessage)) {
              _tmpUssdMessage = null;
            } else {
              _tmpUssdMessage = _cursor.getString(_cursorIndexOfUssdMessage);
            }
            final String _tmpCompletedReference;
            if (_cursor.isNull(_cursorIndexOfCompletedReference)) {
              _tmpCompletedReference = null;
            } else {
              _tmpCompletedReference = _cursor.getString(_cursorIndexOfCompletedReference);
            }
            _item = new TransactionEntity(_tmpTxnId,_tmpUpiId,_tmpPayeeName,_tmpAmount,_tmpStatus,_tmpUssdCode,_tmpCreatedAt,_tmpCompletedAt,_tmpFailureReason,_tmpUssdMessage,_tmpCompletedReference);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAll(final Continuation<? super List<TransactionEntity>> $completion) {
    final String _sql = "SELECT * FROM transactions ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TransactionEntity>>() {
      @Override
      @NonNull
      public List<TransactionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfUpiId = CursorUtil.getColumnIndexOrThrow(_cursor, "upiId");
          final int _cursorIndexOfPayeeName = CursorUtil.getColumnIndexOrThrow(_cursor, "payeeName");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfUssdCode = CursorUtil.getColumnIndexOrThrow(_cursor, "ussdCode");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final int _cursorIndexOfFailureReason = CursorUtil.getColumnIndexOrThrow(_cursor, "failureReason");
          final int _cursorIndexOfUssdMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "ussdMessage");
          final int _cursorIndexOfCompletedReference = CursorUtil.getColumnIndexOrThrow(_cursor, "completedReference");
          final List<TransactionEntity> _result = new ArrayList<TransactionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TransactionEntity _item;
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpUpiId;
            _tmpUpiId = _cursor.getString(_cursorIndexOfUpiId);
            final String _tmpPayeeName;
            _tmpPayeeName = _cursor.getString(_cursorIndexOfPayeeName);
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final TxnStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toTxnStatus(_tmp);
            final String _tmpUssdCode;
            _tmpUssdCode = _cursor.getString(_cursorIndexOfUssdCode);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpCompletedAt;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmpCompletedAt = null;
            } else {
              _tmpCompletedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            final String _tmpFailureReason;
            if (_cursor.isNull(_cursorIndexOfFailureReason)) {
              _tmpFailureReason = null;
            } else {
              _tmpFailureReason = _cursor.getString(_cursorIndexOfFailureReason);
            }
            final String _tmpUssdMessage;
            if (_cursor.isNull(_cursorIndexOfUssdMessage)) {
              _tmpUssdMessage = null;
            } else {
              _tmpUssdMessage = _cursor.getString(_cursorIndexOfUssdMessage);
            }
            final String _tmpCompletedReference;
            if (_cursor.isNull(_cursorIndexOfCompletedReference)) {
              _tmpCompletedReference = null;
            } else {
              _tmpCompletedReference = _cursor.getString(_cursorIndexOfCompletedReference);
            }
            _item = new TransactionEntity(_tmpTxnId,_tmpUpiId,_tmpPayeeName,_tmpAmount,_tmpStatus,_tmpUssdCode,_tmpCreatedAt,_tmpCompletedAt,_tmpFailureReason,_tmpUssdMessage,_tmpCompletedReference);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getById(final String txnId,
      final Continuation<? super TransactionEntity> $completion) {
    final String _sql = "SELECT * FROM transactions WHERE txnId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, txnId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<TransactionEntity>() {
      @Override
      @Nullable
      public TransactionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfUpiId = CursorUtil.getColumnIndexOrThrow(_cursor, "upiId");
          final int _cursorIndexOfPayeeName = CursorUtil.getColumnIndexOrThrow(_cursor, "payeeName");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfUssdCode = CursorUtil.getColumnIndexOrThrow(_cursor, "ussdCode");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final int _cursorIndexOfFailureReason = CursorUtil.getColumnIndexOrThrow(_cursor, "failureReason");
          final int _cursorIndexOfUssdMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "ussdMessage");
          final int _cursorIndexOfCompletedReference = CursorUtil.getColumnIndexOrThrow(_cursor, "completedReference");
          final TransactionEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpUpiId;
            _tmpUpiId = _cursor.getString(_cursorIndexOfUpiId);
            final String _tmpPayeeName;
            _tmpPayeeName = _cursor.getString(_cursorIndexOfPayeeName);
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final TxnStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toTxnStatus(_tmp);
            final String _tmpUssdCode;
            _tmpUssdCode = _cursor.getString(_cursorIndexOfUssdCode);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpCompletedAt;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmpCompletedAt = null;
            } else {
              _tmpCompletedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            final String _tmpFailureReason;
            if (_cursor.isNull(_cursorIndexOfFailureReason)) {
              _tmpFailureReason = null;
            } else {
              _tmpFailureReason = _cursor.getString(_cursorIndexOfFailureReason);
            }
            final String _tmpUssdMessage;
            if (_cursor.isNull(_cursorIndexOfUssdMessage)) {
              _tmpUssdMessage = null;
            } else {
              _tmpUssdMessage = _cursor.getString(_cursorIndexOfUssdMessage);
            }
            final String _tmpCompletedReference;
            if (_cursor.isNull(_cursorIndexOfCompletedReference)) {
              _tmpCompletedReference = null;
            } else {
              _tmpCompletedReference = _cursor.getString(_cursorIndexOfCompletedReference);
            }
            _result = new TransactionEntity(_tmpTxnId,_tmpUpiId,_tmpPayeeName,_tmpAmount,_tmpStatus,_tmpUssdCode,_tmpCreatedAt,_tmpCompletedAt,_tmpFailureReason,_tmpUssdMessage,_tmpCompletedReference);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getByStatus(final TxnStatus status,
      final Continuation<? super List<TransactionEntity>> $completion) {
    final String _sql = "SELECT * FROM transactions WHERE status = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromTxnStatus(status);
    _statement.bindString(_argIndex, _tmp);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TransactionEntity>>() {
      @Override
      @NonNull
      public List<TransactionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTxnId = CursorUtil.getColumnIndexOrThrow(_cursor, "txnId");
          final int _cursorIndexOfUpiId = CursorUtil.getColumnIndexOrThrow(_cursor, "upiId");
          final int _cursorIndexOfPayeeName = CursorUtil.getColumnIndexOrThrow(_cursor, "payeeName");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfUssdCode = CursorUtil.getColumnIndexOrThrow(_cursor, "ussdCode");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final int _cursorIndexOfFailureReason = CursorUtil.getColumnIndexOrThrow(_cursor, "failureReason");
          final int _cursorIndexOfUssdMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "ussdMessage");
          final int _cursorIndexOfCompletedReference = CursorUtil.getColumnIndexOrThrow(_cursor, "completedReference");
          final List<TransactionEntity> _result = new ArrayList<TransactionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TransactionEntity _item;
            final String _tmpTxnId;
            _tmpTxnId = _cursor.getString(_cursorIndexOfTxnId);
            final String _tmpUpiId;
            _tmpUpiId = _cursor.getString(_cursorIndexOfUpiId);
            final String _tmpPayeeName;
            _tmpPayeeName = _cursor.getString(_cursorIndexOfPayeeName);
            final long _tmpAmount;
            _tmpAmount = _cursor.getLong(_cursorIndexOfAmount);
            final TxnStatus _tmpStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toTxnStatus(_tmp_1);
            final String _tmpUssdCode;
            _tmpUssdCode = _cursor.getString(_cursorIndexOfUssdCode);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpCompletedAt;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmpCompletedAt = null;
            } else {
              _tmpCompletedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            final String _tmpFailureReason;
            if (_cursor.isNull(_cursorIndexOfFailureReason)) {
              _tmpFailureReason = null;
            } else {
              _tmpFailureReason = _cursor.getString(_cursorIndexOfFailureReason);
            }
            final String _tmpUssdMessage;
            if (_cursor.isNull(_cursorIndexOfUssdMessage)) {
              _tmpUssdMessage = null;
            } else {
              _tmpUssdMessage = _cursor.getString(_cursorIndexOfUssdMessage);
            }
            final String _tmpCompletedReference;
            if (_cursor.isNull(_cursorIndexOfCompletedReference)) {
              _tmpCompletedReference = null;
            } else {
              _tmpCompletedReference = _cursor.getString(_cursorIndexOfCompletedReference);
            }
            _item = new TransactionEntity(_tmpTxnId,_tmpUpiId,_tmpPayeeName,_tmpAmount,_tmpStatus,_tmpUssdCode,_tmpCreatedAt,_tmpCompletedAt,_tmpFailureReason,_tmpUssdMessage,_tmpCompletedReference);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object count(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM transactions";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
