package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    indices = [Index(value = ["userId"])]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String = "",
    val amount: Double,
    val type: String, // "EXPENSE" or "INCOME"
    val category: String, // Category name
    val date: Long = System.currentTimeMillis(),
    val description: String,
    val paymentMethod: String, // "UPI", "CASH", "CARD", "BANK_TRANSFER", "OTHER"
    val isEssential: Boolean = true,
    val note: String = ""
)
