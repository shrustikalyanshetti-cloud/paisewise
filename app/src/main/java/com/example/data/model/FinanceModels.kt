package com.example.data.model

import java.text.NumberFormat
import java.util.Locale

enum class TransactionType(val label: String) {
    EXPENSE("Expense"),
    INCOME("Income")
}

enum class Category(val displayName: String, val iconEmoji: String, val defaultType: TransactionType) {
    FOOD("Food", "🍔", TransactionType.EXPENSE),
    TRANSPORT("Transport", "🚌", TransactionType.EXPENSE),
    EDUCATION("Education", "📚", TransactionType.EXPENSE),
    SHOPPING("Shopping", "🛍️", TransactionType.EXPENSE),
    BILLS("Bills", "💡", TransactionType.EXPENSE),
    HEALTHCARE("Healthcare", "🩺", TransactionType.EXPENSE),
    ENTERTAINMENT("Entertainment", "🎬", TransactionType.EXPENSE),
    SALARY("Salary", "💼", TransactionType.INCOME),
    POCKET_MONEY("Pocket Money", "🪙", TransactionType.INCOME),
    FREELANCE("Freelance", "💻", TransactionType.INCOME),
    OTHER("Other", "📦", TransactionType.EXPENSE);

    companion object {
        fun fromString(value: String): Category {
            return entries.find { it.name.equals(value, ignoreCase = true) || it.displayName.equals(value, ignoreCase = true) }
                ?: OTHER
        }
    }
}

enum class PaymentMethod(val displayName: String, val iconEmoji: String) {
    UPI("UPI", "⚡"),
    CASH("Cash", "💵"),
    CARD("Card", "💳"),
    BANK_TRANSFER("Bank Transfer", "🏦"),
    OTHER("Other", "📝");

    companion object {
        fun fromString(value: String): PaymentMethod {
            return entries.find { it.name.equals(value, ignoreCase = true) || it.displayName.equals(value, ignoreCase = true) }
                ?: UPI
        }
    }
}

enum class InsightType {
    POSITIVE,
    WARNING,
    TIP
}

enum class AlertSeverity {
    INFO,
    WARNING,
    CRITICAL
}

enum class ProfessionType(val title: String, val subtitle: String, val icon: String) {
    GENERAL("General / Student / Private Sector", "Standard budgeting & SIP planning", "💼"),
    GOVERNMENT_EMPLOYEE("Government Employee", "Pension, GPF, transfer allowance, steady salary", "🏛️"),
    TEACHER("Teacher / Educator", "Academic calendar savings, tuition income, vacation budgeting", "📚"),
    HEALTHCARE("Healthcare Worker", "Shift stipends, high medical buffer, hazard insurance", "🩺"),
    POLICE("Police Personnel", "Risk coverage, duty allowances, welfare schemes", "🛡️"),
    ADMINISTRATIVE("Administrative Professional", "Structured increments, provident fund, insurance", "📋"),
    PSU_EMPLOYEE("PSU Employee", "Performance pay, retirement gratuity, corporate medical benefits", "🏢")
}

data class UserProfile(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val monthlyIncome: Double = 0.0,
    val typicalExpenses: Double = 0.0,
    val currentSavings: Double = 0.0,
    val financialGoal: String = "",
    val usualSavings: Double = 0.0,
    val monthlyBudget: Double = 0.0,
    val emergencyFundTarget: Double = 0.0,
    val preferredCurrency: String = "INR (₹)",
    val profession: ProfessionType = ProfessionType.GENERAL,
    val hasFamilyProfile: Boolean = false,
    val isDemoUser: Boolean = false,
    val isOnboarded: Boolean = false
)

data class BudgetWithSpent(
    val category: Category,
    val limit: Double,
    val spent: Double
) {
    val usagePercentage: Double
        get() = if (limit > 0) (spent / limit) * 100.0 else 0.0

    val remaining: Double
        get() = (limit - spent).coerceAtLeast(0.0)

    val isExceeded: Boolean
        get() = spent > limit
}

data class FinancialHealthScore(
    val overallScore: Int,
    val label: String,
    val savingsScore: Int,
    val budgetScore: Int,
    val expenseScore: Int,
    val emergencyScore: Int,
    val advice: String,
    val hasEnoughData: Boolean = true
)

data class SmartInsight(
    val id: String,
    val title: String,
    val message: String,
    val type: InsightType,
    val metricValue: String = ""
)

data class SpendingAlert(
    val id: String,
    val title: String,
    val message: String,
    val severity: AlertSeverity
)

data class BudgetGuideline(
    val needs: Double,
    val wants: Double,
    val savings: Double
)

data class MonthlyReport(
    val totalIncome: Double,
    val totalExpenses: Double,
    val balance: Double,
    val totalSavings: Double,
    val savingsRate: Double,
    val highestCategory: String,
    val highestCategoryAmount: Double,
    val healthScore: Int,
    val healthLabel: String,
    val insights: List<String>,
    val budgetAdherenceRate: Double
)

data class QuizQuestion(
    val id: Int,
    val topic: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class EducationalArticle(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconEmoji: String,
    val keyTakeaways: List<String>,
    val content: String,
    val isFraudCard: Boolean = false,
    val scamWhatHappens: String = "",
    val scamWarningSigns: String = "",
    val scamHowToStaySafe: String = ""
)

// === FAMILY FINANCE MODELS ===

data class FamilyProfile(
    val familyName: String = "",
    val memberCount: Int = 0,
    val primaryGoal: String = "",
    val targetMonthlySavings: Double = 0.0,
    val emergencyFundMonths: Int = 6,
    val emergencyFundTarget: Double = 0.0,
    val currentEmergencyFund: Double = 0.0,
    val isCreated: Boolean = false
)

data class FamilyBudgetWithSpent(
    val category: String,
    val limit: Double,
    val spent: Double
) {
    val usagePercentage: Double
        get() = if (limit > 0) (spent / limit) * 100.0 else 0.0

    val remaining: Double
        get() = (limit - spent).coerceAtLeast(0.0)

    val isExceeded: Boolean
        get() = spent > limit
}

data class FamilyHealthScore(
    val overallScore: Int,
    val label: String,
    val budgetScore: Int,
    val savingsStrength: Int,
    val emergencyPreparedness: Int,
    val debtPressureScore: Int,
    val goalProgressScore: Int,
    val advice: String,
    val positiveAreas: List<String>,
    val improvementAreas: List<String>,
    val hasEnoughData: Boolean = true
)

// === INTELLIGENCE: FUTURE SIMULATOR & WHAT-IF LAB ===

data class FutureProjectionPoint(
    val year: Int,
    val age: Int,
    val projectedSavings: Double,
    val projectedAnnualExpenses: Double,
    val projectedAnnualIncome: Double,
    val projectedNetWorth: Double
)

data class FutureProjectionSummary(
    val horizonYears: Int,
    val endSavings: Double,
    val totalInvested: Double,
    val totalInterestEarned: Double,
    val emergencyCoverageMonths: Double,
    val resilienceScore: Int,
    val goalAchieved: Boolean,
    val pathPoints: List<FutureProjectionPoint>,
    val hasEnoughData: Boolean = true
)

enum class WhatIfScenarioType(val title: String, val subtitle: String, val iconEmoji: String) {
    INCREASE_SAVINGS(
        "Save ₹2,000 More Monthly",
        "Direct an extra ₹2,000 into monthly SIP/recurring savings",
        "🪙"
    ),
    REDUCE_EXPENSES(
        "Cut Discretionary Expenses by ₹3,000",
        "Trim dining out, impulse shopping & unused subscriptions",
        "✂️"
    ),
    TAKE_LOAN(
        "Take a ₹10 Lakh Loan",
        "Add an estimated ₹9,650/month EMI for 15 years",
        "💳"
    ),
    BOOST_EMERGENCY(
        "Prioritize 6-Month Emergency Cushion",
        "Channel 80% of current savings into guaranteed emergency reserves",
        "🛡️"
    )
}

data class WhatIfComparison(
    val scenario: WhatIfScenarioType,
    val currentPath5YrSavings: Double,
    val alternativePath5YrSavings: Double,
    val difference5Yr: Double,
    val currentPath10YrSavings: Double,
    val alternativePath10YrSavings: Double,
    val difference10Yr: Double,
    val resilienceImpact: String,
    val explanation: String
)

// === INTELLIGENCE: FINANCIAL BLIND SPOT DETECTOR ===

data class BlindSpot(
    val id: String,
    val title: String,
    val severity: AlertSeverity,
    val categoryIcon: String,
    val whatWeNoticed: String,
    val whyItMatters: String,
    val suggestedAction: String
)

// === INTELLIGENCE: EMERGENCY STRESS TEST & DOMINO EFFECT ===

enum class StressScenario(
    val title: String,
    val description: String,
    val incomeReductionMonths: Int,
    val lumpSumExpense: Double,
    val monthlyExpenseHike: Double,
    val iconEmoji: String
) {
    SALARY_DELAY_1M(
        "Salary Delayed for 1 Month",
        "Primary income is delayed by 30 days due to admin/employer cycle.",
        incomeReductionMonths = 1,
        lumpSumExpense = 0.0,
        monthlyExpenseHike = 0.0,
        iconEmoji = "⏳"
    ),
    SALARY_DELAY_3M(
        "Salary Delayed for 3 Months",
        "Prolonged income disruption or employment transition for 90 days.",
        incomeReductionMonths = 3,
        lumpSumExpense = 0.0,
        monthlyExpenseHike = 0.0,
        iconEmoji = "⚠️"
    ),
    MEDICAL_EMERGENCY_25K(
        "Sudden ₹25,000 Medical Expense",
        "Unplanned hospitalization, dental emergency, or diagnostic procedures.",
        incomeReductionMonths = 0,
        lumpSumExpense = 25000.0,
        monthlyExpenseHike = 0.0,
        iconEmoji = "🩺"
    ),
    MAJOR_EXPENSE_50K(
        "Major Unplanned Expense (₹50,000)",
        "Home/vehicle critical repairs, family travel, or system replacement.",
        incomeReductionMonths = 0,
        lumpSumExpense = 50000.0,
        monthlyExpenseHike = 0.0,
        iconEmoji = "🚨"
    ),
    RENT_HIKE(
        "Rent / Utility Increase (+₹3,000/mo)",
        "Fixed essential household living costs increase permanently.",
        incomeReductionMonths = 0,
        lumpSumExpense = 0.0,
        monthlyExpenseHike = 3000.0,
        iconEmoji = "🏠"
    )
}

enum class ResilienceStatus(val label: String, val badgeColorHex: Long) {
    STABLE("Stable", 0xFF059669),
    WATCH("Watch", 0xFFD97706),
    VULNERABLE("Vulnerable", 0xFFEA580C),
    CRITICAL("Critical", 0xFFDC2626)
}

data class StressTestResult(
    val scenario: StressScenario,
    val essentialMonthlyExpense: Double,
    val initialSavings: Double,
    val remainingSavingsAfterShock: Double,
    val monthsCoveredAfterShock: Double,
    val resilienceStatus: ResilienceStatus,
    val shortfall: Double,
    val explanation: String,
    val recommendedSteps: List<String>,
    val hasEnoughData: Boolean = true
)

data class DominoNode(
    val stepNumber: Int,
    val title: String,
    val description: String,
    val impactTag: String,
    val isNegative: Boolean
)

data class DominoScenario(
    val triggerName: String,
    val triggerDescription: String,
    val triggerEmoji: String,
    val steps: List<DominoNode>
)

// === INVISIBLE MONEY DETECTOR ===

data class InvisibleMoneyItem(
    val description: String,
    val monthlyEstimate: Double,
    val yearlyEstimate: Double,
    val countPerMonth: Int,
    val emoji: String,
    val potential5YrInvestmentValue: Double
)

data class InvisibleMoneyReport(
    val totalMonthlyInvisible: Double,
    val totalYearlyInvisible: Double,
    val potential5YrWealth: Double,
    val items: List<InvisibleMoneyItem>
)

// === CHALLENGES & PRACTICAL SIMULATIONS ===

data class MoneyChallengeOption(
    val id: String,
    val title: String,
    val emoji: String,
    val summary: String,
    val advantages: String,
    val limitations: String,
    val whenItMakesSense: String,
    val longTermImpact: String
)

data class FamilyMoneyChallenge(
    val id: String,
    val scenarioTitle: String,
    val contextDescription: String,
    val amountToDecide: Double,
    val options: List<MoneyChallengeOption>
)

object CurrencyFormatter {
    fun formatINR(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        format.maximumFractionDigits = 0
        return format.format(amount).replace("INR", "₹").trim()
    }
}
