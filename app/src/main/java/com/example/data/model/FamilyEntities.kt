package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "family_profiles")
data class FamilyProfileEntity(
    @PrimaryKey
    val userId: String,
    val familyName: String = "",
    val primaryGoal: String = "",
    val targetMonthlySavings: Double = 0.0,
    val emergencyFundMonths: Int = 6,
    val emergencyFundTarget: Double = 0.0,
    val currentEmergencyFund: Double = 0.0,
    val isCreated: Boolean = false
)

@Entity(
    tableName = "family_members",
    indices = [Index(value = ["userId"])]
)
data class FamilyMemberEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String = "",
    val name: String,
    val relationship: String,
    val ageGroup: String,
    val monthlyIncome: Double,
    val contribution: Double,
    val responsibility: String
)

@Entity(
    tableName = "family_expenses",
    indices = [Index(value = ["userId"])]
)
data class FamilyExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String = "",
    val amount: Double,
    val category: String,
    val date: Long = System.currentTimeMillis(),
    val paidBy: String,
    val familyMember: String,
    val paymentMethod: String,
    val isEssential: Boolean = true,
    val note: String = ""
)

@Entity(
    tableName = "family_budgets",
    indices = [Index(value = ["userId", "category"], unique = true)]
)
data class FamilyBudgetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String = "",
    val category: String,
    val monthlyLimit: Double
)

@Entity(
    tableName = "family_goals",
    indices = [Index(value = ["userId"])]
)
data class FamilyGoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String = "",
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val targetDate: String,
    val monthlyContribution: Double,
    val iconEmoji: String = "🎯"
) {
    val progressPercentage: Double
        get() = if (targetAmount > 0) ((currentAmount / targetAmount) * 100.0).coerceAtMost(100.0) else 0.0

    val remainingAmount: Double
        get() = (targetAmount - currentAmount).coerceAtLeast(0.0)
}
