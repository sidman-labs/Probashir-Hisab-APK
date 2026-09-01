package com.sidmansolution.probashirhisab.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TxnDao {
    @Query("SELECT * FROM txns ORDER BY id DESC")
    fun observeAll(): Flow<List<Txn>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(txn: Txn)

    @Update
    suspend fun update(txn: Txn)

    @Query("DELETE FROM txns WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM txns")
    suspend fun clearAll()
}

@Dao
interface UserDao {
    @Query("SELECT * FROM user WHERE id = 0")
    fun observe(): Flow<UserRow?>

    @Query("SELECT * FROM user WHERE id = 0")
    suspend fun get(): UserRow?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserRow)
}
