package com.sidmansolution.probashirhisab.data

import androidx.room.Entity
import androidx.room.PrimaryKey

const val TYPE_INCOME = "income"
const val TYPE_EXPENSE = "expense"
const val TYPE_REMITTANCE = "remittance"

@Entity(tableName = "txns")
data class Txn(
    @PrimaryKey val id: Long,
    val type: String,
    val amount: Double,
    val label: String,
    val sub: String? = null,
    val note: String? = null,
    val date: String // ISO yyyy-MM-dd
) {
    fun typeLabel(): String = when (type) {
        TYPE_INCOME -> "আয়"
        TYPE_EXPENSE -> "খরচ"
        else -> "রেমিট্যান্স"
    }

    fun sign(): String = if (type == TYPE_INCOME) "+" else "−"
}

@Entity(tableName = "user")
data class UserRow(
    @PrimaryKey val id: Int = 0,
    val name: String,
    val country: String,
    val currency: String
)
