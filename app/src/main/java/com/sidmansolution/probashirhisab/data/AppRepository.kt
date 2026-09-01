package com.sidmansolution.probashirhisab.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for transactions + user profile.
 * Flows re-emit on every change so Compose recomposes automatically.
 */
class AppRepository(context: Context) {
    private val db = AppDatabase.get(context)
    private val txnDao = db.txnDao()
    private val userDao = db.userDao()

    val txns: Flow<List<Txn>> = txnDao.observeAll()
    val user: Flow<UserRow?> = userDao.observe()

    suspend fun addTxn(txn: Txn) = txnDao.insert(txn)
    suspend fun updateTxn(txn: Txn) = txnDao.update(txn)
    suspend fun deleteTxn(id: Long) = txnDao.delete(id)
    suspend fun clearTxns() = txnDao.clearAll()

    suspend fun saveUser(name: String, country: String, currency: String) =
        userDao.upsert(UserRow(name = name, country = country, currency = currency))
}
