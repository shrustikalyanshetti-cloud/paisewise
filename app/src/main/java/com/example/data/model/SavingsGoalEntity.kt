package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "savings_goals",
    indices = [Index(value = ["userId"])]
)
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String = "",
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val targetDate: String, // e.g. "June 2027"
    val category: String = "Goal",
    val iconEmoji: String = "🎯"
) {
    val progressPercentage: Double
        get() = if (targetAmount > 0) ((currentAmount / targetAmount) * 100.0).coerceAtMost(100.0) else 0.0

    val remainingAmount: Double
        get() = (targetAmount - currentAmount).coerceAtLeast(0.0)
}
