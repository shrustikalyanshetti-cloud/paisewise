package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val userId: String, // normalized lowercase email or "__demo_user__"
    val name: String,
    val email: String,
    val passwordHash: String,
    val monthlyIncome: Double = 0.0,
    val typicalExpenses: Double = 0.0,
    val currentSavings: Double = 0.0,
    val financialGoal: String = "",
    val usualSavings: Double = 0.0,
    val monthlyBudget: Double = 0.0,
    val emergencyFundTarget: Double = 0.0,
    val preferredCurrency: String = "INR (₹)",
    val profession: String = ProfessionType.GENERAL.name,
    val hasFamilyProfile: Boolean = false,
    val isDemoUser: Boolean = false,
    val isOnboarded: Boolean = false
)
