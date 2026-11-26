package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val relationship: String, // "Father", "Mother", "Son", "Daughter", "Grandparent", "Other"
    val ageGroup: String, // "Adult", "Senior", "Teen", "Child"
    val monthlyIncome: Double,
    val contribution: Double,
    val responsibility: String // "Housing & EMI", "Groceries & Healthcare", "Education", etc.
)

@Entity(tableName = "family_expenses")
data class FamilyExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val category: String, // "Housing / Rent", "Groceries", "Electricity", "Water", "Education", "Healthcare", "Transportation", "Communication", "Insurance", "EMI / Loans", "Shopping", "Entertainment", "Family Events", "Other"
    val date: Long = System.currentTimeMillis(),
    val paidBy: String, // e.g. "Father (Rajesh)", "Mother (Pooja)"
    val familyMember: String,
    val paymentMethod: String, // "UPI", "Cash", "Card", "Bank Transfer"
    val isEssential: Boolean = true,
    val note: String = ""
)

@Entity(tableName = "family_budgets")
data class FamilyBudgetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val category: String,
    val monthlyLimit: Double
)

@Entity(tableName = "family_goals")
data class FamilyGoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val targetDate: String,
    val monthlyContribution: Double,
    val iconEmoji: String = "🎓"
) {
    val progressPercentage: Double
        get() = if (targetAmount > 0) ((currentAmount / targetAmount) * 100.0).coerceAtMost(100.0) else 0.0

    val remainingAmount: Double
        get() = (targetAmount - currentAmount).coerceAtLeast(0.0)
}
