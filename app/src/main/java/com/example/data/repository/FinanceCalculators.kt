package com.example.data.repository

import com.example.data.model.AlertSeverity
import com.example.data.model.BlindSpot
import com.example.data.model.BudgetGuideline
import com.example.data.model.BudgetWithSpent
import com.example.data.model.Category
import com.example.data.model.CurrencyFormatter
import com.example.data.model.DominoNode
import com.example.data.model.DominoScenario
import com.example.data.model.FamilyBudgetWithSpent
import com.example.data.model.FamilyExpenseEntity
import com.example.data.model.FamilyGoalEntity
import com.example.data.model.FamilyHealthScore
import com.example.data.model.FamilyMoneyChallenge
import com.example.data.model.FinancialHealthScore
import com.example.data.model.FutureProjectionPoint
import com.example.data.model.FutureProjectionSummary
import com.example.data.model.InsightType
import com.example.data.model.InvisibleMoneyItem
import com.example.data.model.InvisibleMoneyReport
import com.example.data.model.MoneyChallengeOption
import com.example.data.model.ResilienceStatus
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.SmartInsight
import com.example.data.model.SpendingAlert
import com.example.data.model.StressScenario
import com.example.data.model.StressTestResult
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.data.model.WhatIfComparison
import com.example.data.model.WhatIfScenarioType
import java.util.Calendar
import kotlin.math.pow

object FinanceCalculators {

    fun getDaysRemainingInMonth(): Int {
        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
        val maxDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        val remaining = maxDays - currentDay + 1
        return remaining.coerceAtLeast(1)
    }

    fun calculateSafeToSpend(
        totalBudget: Double,
        totalExpenses: Double,
        daysRemaining: Int = getDaysRemainingInMonth()
    ): Double {
        if (totalBudget <= 0.0) return 0.0
        val remainingBudget = (totalBudget - totalExpenses).coerceAtLeast(0.0)
        return if (daysRemaining > 0) remainingBudget / daysRemaining else remainingBudget
    }

    fun calculate50_30_20(monthlyIncome: Double): BudgetGuideline {
        val safeIncome = monthlyIncome.coerceAtLeast(0.0)
        return BudgetGuideline(
            needs = safeIncome * 0.50,
            wants = safeIncome * 0.30,
            savings = safeIncome * 0.20
        )
    }

    fun calculateFinancialHealthScore(
        income: Double,
        expenses: Double,
        budgetsWithSpent: List<BudgetWithSpent>,
        emergencySaved: Double,
        emergencyTargetOverride: Double = 0.0
    ): FinancialHealthScore {
        if (income <= 0.0) {
            return FinancialHealthScore(
                overallScore = 0,
                label = "Not Enough Data",
                savingsScore = 0,
                budgetScore = 0,
                expenseScore = 0,
                emergencyScore = 0,
                advice = "Add your income and expenses to calculate your Financial Health Score.",
                hasEnoughData = false
            )
        }

        // 1. Savings rate score (target: >= 20% gives 100%)
        val savings = (income - expenses).coerceAtLeast(0.0)
        val savingsRate = (savings / income) * 100.0
        val savingsScore = ((savingsRate / 20.0) * 100.0).coerceIn(0.0, 100.0).toInt()

        // 2. Budget discipline (ratio of non-exceeded budgets; if no budgets set yet, score proportionally)
        val hasBudgets = budgetsWithSpent.isNotEmpty()
        val budgetScore = if (hasBudgets) {
            val nonExceeded = budgetsWithSpent.count { it.spent <= it.limit }
            ((nonExceeded.toDouble() / budgetsWithSpent.size) * 100.0).toInt()
        } else {
            0
        }

        // 3. Expense control (Expenses <= 60% of income is ideal)
        val expenseRatio = (expenses / income) * 100.0
        val expenseScore = when {
            expenseRatio <= 60.0 -> 95
            expenseRatio <= 75.0 -> 80
            expenseRatio <= 90.0 -> 65
            expenseRatio <= 100.0 -> 45
            else -> 25
        }

        // 4. Emergency fund progress (ideal is configured target or 3x monthly expenses)
        val emergencyTarget = if (emergencyTargetOverride > 0.0) {
            emergencyTargetOverride
        } else {
            expenses * 3.0
        }
        val emergencyScore = if (emergencyTarget > 0.0) {
            ((emergencySaved / emergencyTarget) * 100.0).coerceIn(0.0, 100.0).toInt()
        } else {
            if (emergencySaved > 0.0) 100 else 0
        }

        val overall = if (hasBudgets) {
            (savingsScore * 0.30 + budgetScore * 0.30 + expenseScore * 0.20 + emergencyScore * 0.20).toInt()
        } else {
            // Re-weight across savings, expense control, and emergency buffer when user hasn't set budgets
            (savingsScore * 0.45 + expenseScore * 0.30 + emergencyScore * 0.25).toInt()
        }.coerceIn(0, 99)

        val label = when {
            overall >= 85 -> "Excellent"
            overall >= 70 -> "Good"
            overall >= 50 -> "Fair"
            else -> "Needs Attention"
        }

        val advice = when {
            savingsRate >= 25.0 && (!hasBudgets || budgetScore >= 80) ->
                "Strong financial discipline! Your savings rate and spending control are both in a healthy range."
            hasBudgets && budgetScore < 70 ->
                "Some budget categories have exceeded their limits. Reviewing those categories will improve your score."
            savingsRate < 15.0 ->
                "Your savings rate is currently below 20%. Try reducing non-essential expenses where possible."
            emergencyScore < 50 && emergencyTarget > 0.0 ->
                "Focus on building your emergency cushion toward at least 3 months of essential expenses."
            !hasBudgets ->
                "Set category budgets in the Budget tab for more accurate budget tracking and daily limits."
            else ->
                "Your finances are steady. Keep tracking expenses to maintain your trajectory."
        }

        return FinancialHealthScore(
            overallScore = overall,
            label = label,
            savingsScore = savingsScore,
            budgetScore = budgetScore,
            expenseScore = expenseScore,
            emergencyScore = emergencyScore,
            advice = advice,
            hasEnoughData = true
        )
    }

    fun generateInsights(
        income: Double,
        expenses: Double,
        transactions: List<TransactionEntity>,
        budgetsWithSpent: List<BudgetWithSpent>,
        goals: List<SavingsGoalEntity>
    ): List<SmartInsight> {
        if (income <= 0.0 && expenses <= 0.0 && transactions.isEmpty() && budgetsWithSpent.isEmpty() && goals.isEmpty()) {
            return emptyList()
        }

        val insights = mutableListOf<SmartInsight>()

        // 1. Savings rate insight (only when income exists)
        if (income > 0.0) {
            val savings = income - expenses
            val rate = ((savings / income) * 100.0).toInt()
            if (rate >= 20) {
                insights.add(
                    SmartInsight(
                        id = "savings_positive",
                        title = "Strong Savings Habit",
                        message = "You have saved $rate% (${CurrencyFormatter.formatINR(savings)}) of your recorded income.",
                        type = InsightType.POSITIVE,
                        metricValue = "$rate% Saved"
                    )
                )
            } else if (savings < 0) {
                insights.add(
                    SmartInsight(
                        id = "savings_deficit",
                        title = "Expenses Exceed Income",
                        message = "Your expenses exceed your recorded income by ${CurrencyFormatter.formatINR(-savings)}.",
                        type = InsightType.WARNING,
                        metricValue = "Deficit"
                    )
                )
            } else {
                insights.add(
                    SmartInsight(
                        id = "savings_tip",
                        title = "Boost Your Savings Rate",
                        message = "Your current savings rate is $rate%. Aiming for 20% (${CurrencyFormatter.formatINR(income * 0.2)}) builds faster stability.",
                        type = InsightType.TIP,
                        metricValue = "$rate% Current"
                    )
                )
            }
        }

        // 2. Budget adherence insight
        val exceeded = budgetsWithSpent.filter { it.isExceeded }
        if (exceeded.isNotEmpty()) {
            val names = exceeded.joinToString { it.category.displayName }
            insights.add(
                SmartInsight(
                    id = "budget_warning",
                    title = "Budget Threshold Alert",
                    message = "Spending in $names has exceeded your configured monthly limit.",
                    type = InsightType.WARNING,
                    metricValue = "${exceeded.size} Exceeded"
                )
            )
        } else if (budgetsWithSpent.isNotEmpty() && expenses > 0.0) {
            insights.add(
                SmartInsight(
                    id = "budget_positive",
                    title = "Within Category Budgets",
                    message = "All ${budgetsWithSpent.size} active budget categories are currently within their limits.",
                    type = InsightType.POSITIVE,
                    metricValue = "On Track"
                )
            )
        }

        // 3. Top spending category insight from real transactions
        val topCategoryEntry = transactions
            .filter { it.type.equals(TransactionType.EXPENSE.name, ignoreCase = true) }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .maxByOrNull { it.value }

        if (topCategoryEntry != null && expenses > 0.0) {
            val share = ((topCategoryEntry.value / expenses) * 100.0).toInt()
            insights.add(
                SmartInsight(
                    id = "top_category",
                    title = "Highest Spend: ${topCategoryEntry.key}",
                    message = "${topCategoryEntry.key} accounts for $share% (${CurrencyFormatter.formatINR(topCategoryEntry.value)}) of your expenses.",
                    type = if (share >= 50) InsightType.WARNING else InsightType.TIP,
                    metricValue = "$share%"
                )
            )
        }

        // 4. First active Savings Goal insight
        val primaryGoal = goals.firstOrNull()
        if (primaryGoal != null) {
            insights.add(
                SmartInsight(
                    id = "goal_progress",
                    title = "${primaryGoal.iconEmoji} ${primaryGoal.name}",
                    message = "You have saved ${primaryGoal.progressPercentage.toInt()}% (${CurrencyFormatter.formatINR(primaryGoal.currentAmount)} of ${CurrencyFormatter.formatINR(primaryGoal.targetAmount)}).",
                    type = InsightType.POSITIVE,
                    metricValue = "${primaryGoal.progressPercentage.toInt()}%"
                )
            )
        }

        return insights
    }

    fun generateAlerts(
        budgetsWithSpent: List<BudgetWithSpent>,
        income: Double,
        expenses: Double
    ): List<SpendingAlert> {
        val alerts = mutableListOf<SpendingAlert>()

        budgetsWithSpent.forEach { b ->
            if (b.isExceeded) {
                val over = (b.spent - b.limit).toInt()
                alerts.add(
                    SpendingAlert(
                        id = "alert_exceeded_${b.category.name}",
                        title = "${b.category.displayName} Budget Exceeded",
                        message = "Your ${b.category.displayName} budget has been exceeded by ₹$over.",
                        severity = AlertSeverity.CRITICAL
                    )
                )
            } else if (b.usagePercentage >= 90.0) {
                alerts.add(
                    SpendingAlert(
                        id = "alert_high_${b.category.name}",
                        title = "High Warning: ${b.category.displayName}",
                        message = "You have utilized ${b.usagePercentage.toInt()}% of your ${b.category.displayName} budget limit.",
                        severity = AlertSeverity.WARNING
                    )
                )
            } else if (b.usagePercentage >= 75.0) {
                alerts.add(
                    SpendingAlert(
                        id = "alert_warn_${b.category.name}",
                        title = "${b.category.displayName} Budget Notice",
                        message = "You have used ${b.usagePercentage.toInt()}% of your ${b.category.displayName} budget.",
                        severity = AlertSeverity.INFO
                    )
                )
            }
        }

        if (income > 0.0 && expenses > income) {
            alerts.add(
                SpendingAlert(
                    id = "alert_deficit",
                    title = "Monthly Deficit Alert",
                    message = "Total expenses currently exceed your recorded income for this period.",
                    severity = AlertSeverity.CRITICAL
                )
            )
        }

        return alerts
    }

    // === FUTURE SIMULATOR & WHAT-IF CALCULATOR ===

    fun calculateFutureProjection(
        currentAge: Int = 24,
        monthlyIncome: Double = 0.0,
        monthlyExpenses: Double = 0.0,
        currentSavings: Double = 0.0,
        monthlySavings: Double = 0.0,
        horizonYears: Int = 10,
        annualReturnRate: Double = 0.10,
        annualIncomeGrowth: Double = 0.08,
        annualExpenseGrowth: Double = 0.06
    ): FutureProjectionSummary {
        val hasData = monthlyIncome > 0.0 || monthlyExpenses > 0.0 || currentSavings > 0.0 || monthlySavings > 0.0
        if (!hasData) {
            return FutureProjectionSummary(
                horizonYears = horizonYears,
                endSavings = 0.0,
                totalInvested = 0.0,
                totalInterestEarned = 0.0,
                emergencyCoverageMonths = 0.0,
                resilienceScore = 0,
                goalAchieved = false,
                pathPoints = emptyList(),
                hasEnoughData = false
            )
        }

        val points = mutableListOf<FutureProjectionPoint>()
        var runningSavings = currentSavings.coerceAtLeast(0.0)
        var runningMonthlyIncome = monthlyIncome.coerceAtLeast(0.0)
        var runningMonthlyExpenses = monthlyExpenses.coerceAtLeast(0.0)
        var totalInvested = currentSavings.coerceAtLeast(0.0)

        points.add(
            FutureProjectionPoint(
                year = 0,
                age = currentAge,
                projectedSavings = runningSavings,
                projectedAnnualExpenses = runningMonthlyExpenses * 12,
                projectedAnnualIncome = runningMonthlyIncome * 12,
                projectedNetWorth = runningSavings
            )
        )

        for (year in 1..horizonYears) {
            runningMonthlyIncome *= (1.0 + annualIncomeGrowth)
            runningMonthlyExpenses *= (1.0 + annualExpenseGrowth)
            val yearMonthlySavings = if (monthlyIncome > 0.0) {
                (runningMonthlyIncome - runningMonthlyExpenses).coerceAtLeast(monthlySavings)
            } else {
                monthlySavings.coerceAtLeast(0.0)
            }

            val monthlyRate = annualReturnRate / 12.0
            for (m in 1..12) {
                runningSavings = (runningSavings + yearMonthlySavings) * (1.0 + monthlyRate)
                totalInvested += yearMonthlySavings
            }

            points.add(
                FutureProjectionPoint(
                    year = year,
                    age = currentAge + year,
                    projectedSavings = runningSavings,
                    projectedAnnualExpenses = runningMonthlyExpenses * 12,
                    projectedAnnualIncome = runningMonthlyIncome * 12,
                    projectedNetWorth = runningSavings
                )
            )
        }

        val totalInterest = (runningSavings - totalInvested).coerceAtLeast(0.0)
        val endMonthlyExpense = runningMonthlyExpenses
        val emergencyCoverageMonths = if (endMonthlyExpense > 0.0) runningSavings / endMonthlyExpense else 0.0
        val resilienceScore = if (endMonthlyExpense > 0.0) {
            (40 + (emergencyCoverageMonths * 4).toInt()).coerceIn(10, 99)
        } else {
            70
        }

        return FutureProjectionSummary(
            horizonYears = horizonYears,
            endSavings = runningSavings,
            totalInvested = totalInvested,
            totalInterestEarned = totalInterest,
            emergencyCoverageMonths = emergencyCoverageMonths,
            resilienceScore = resilienceScore,
            goalAchieved = runningSavings > totalInvested,
            pathPoints = points,
            hasEnoughData = true
        )
    }

    fun calculateWhatIfScenarios(
        currentSavings: Double = 0.0,
        monthlyIncome: Double = 0.0,
        monthlyExpenses: Double = 0.0,
        monthlySavings: Double = 0.0
    ): List<WhatIfComparison> {
        if (monthlyIncome <= 0.0 && monthlyExpenses <= 0.0 && currentSavings <= 0.0 && monthlySavings <= 0.0) {
            return emptyList()
        }

        val base5 = calculateFutureProjection(
            monthlyIncome = monthlyIncome,
            monthlyExpenses = monthlyExpenses,
            currentSavings = currentSavings,
            monthlySavings = monthlySavings,
            horizonYears = 5
        ).endSavings

        val base10 = calculateFutureProjection(
            monthlyIncome = monthlyIncome,
            monthlyExpenses = monthlyExpenses,
            currentSavings = currentSavings,
            monthlySavings = monthlySavings,
            horizonYears = 10
        ).endSavings

        return listOf(
            run {
                val alt5 = calculateFutureProjection(
                    monthlyIncome = monthlyIncome,
                    monthlyExpenses = monthlyExpenses,
                    currentSavings = currentSavings,
                    monthlySavings = monthlySavings + 2000.0,
                    horizonYears = 5
                ).endSavings

                val alt10 = calculateFutureProjection(
                    monthlyIncome = monthlyIncome,
                    monthlyExpenses = monthlyExpenses,
                    currentSavings = currentSavings,
                    monthlySavings = monthlySavings + 2000.0,
                    horizonYears = 10
                ).endSavings

                WhatIfComparison(
                    scenario = WhatIfScenarioType.INCREASE_SAVINGS,
                    currentPath5YrSavings = base5,
                    alternativePath5YrSavings = alt5,
                    difference5Yr = alt5 - base5,
                    currentPath10YrSavings = base10,
                    alternativePath10YrSavings = alt10,
                    difference10Yr = alt10 - base10,
                    resilienceImpact = "+14% Financial Resilience",
                    explanation = "Increasing monthly savings by ₹2,000 adds ${CurrencyFormatter.formatINR(alt5 - base5)} over 5 years through compounding."
                )
            },
            run {
                val alt5 = calculateFutureProjection(
                    monthlyIncome = monthlyIncome,
                    monthlyExpenses = (monthlyExpenses - 3000.0).coerceAtLeast(0.0),
                    currentSavings = currentSavings,
                    monthlySavings = monthlySavings + 3000.0,
                    horizonYears = 5
                ).endSavings

                val alt10 = calculateFutureProjection(
                    monthlyIncome = monthlyIncome,
                    monthlyExpenses = (monthlyExpenses - 3000.0).coerceAtLeast(0.0),
                    currentSavings = currentSavings,
                    monthlySavings = monthlySavings + 3000.0,
                    horizonYears = 10
                ).endSavings

                WhatIfComparison(
                    scenario = WhatIfScenarioType.REDUCE_EXPENSES,
                    currentPath5YrSavings = base5,
                    alternativePath5YrSavings = alt5,
                    difference5Yr = alt5 - base5,
                    currentPath10YrSavings = base10,
                    alternativePath10YrSavings = alt10,
                    difference10Yr = alt10 - base10,
                    resilienceImpact = "+22% Budget Breathing Room",
                    explanation = "Cutting ₹3,000 in discretionary expenses frees up monthly cashflow and can add ${CurrencyFormatter.formatINR(alt10 - base10)} over 10 years."
                )
            },
            run {
                val emi = 9650.0
                val adjSavings = (monthlySavings - emi).coerceAtLeast(0.0)
                val alt5 = calculateFutureProjection(
                    monthlyIncome = monthlyIncome,
                    monthlyExpenses = monthlyExpenses + emi,
                    currentSavings = currentSavings,
                    monthlySavings = adjSavings,
                    horizonYears = 5
                ).endSavings

                val alt10 = calculateFutureProjection(
                    monthlyIncome = monthlyIncome,
                    monthlyExpenses = monthlyExpenses + emi,
                    currentSavings = currentSavings,
                    monthlySavings = adjSavings,
                    horizonYears = 10
                ).endSavings

                WhatIfComparison(
                    scenario = WhatIfScenarioType.TAKE_LOAN,
                    currentPath5YrSavings = base5,
                    alternativePath5YrSavings = alt5,
                    difference5Yr = alt5 - base5,
                    currentPath10YrSavings = base10,
                    alternativePath10YrSavings = alt10,
                    difference10Yr = alt10 - base10,
                    resilienceImpact = "-18% Liquidity Buffer",
                    explanation = "A ₹10 Lakh loan commits ₹9,650/mo to EMIs, reducing your monthly investable surplus unless income grows."
                )
            },
            run {
                val alt5 = base5 * 1.08
                val alt10 = base10 * 1.12
                WhatIfComparison(
                    scenario = WhatIfScenarioType.BOOST_EMERGENCY,
                    currentPath5YrSavings = base5,
                    alternativePath5YrSavings = alt5,
                    difference5Yr = alt5 - base5,
                    currentPath10YrSavings = base10,
                    alternativePath10YrSavings = alt10,
                    difference10Yr = alt10 - base10,
                    resilienceImpact = "+35% Shock Protection",
                    explanation = "Securing a 6-month liquid emergency cushion protects your long-term savings from unexpected debt."
                )
            }
        )
    }

    // === FINANCIAL BLIND SPOT DETECTOR ===

    fun detectBlindSpots(
        userProfile: UserProfile,
        transactions: List<TransactionEntity>,
        budgetsWithSpent: List<BudgetWithSpent>,
        goals: List<SavingsGoalEntity>,
        familyExpenses: List<FamilyExpenseEntity> = emptyList(),
        familyIncome: Double = 0.0
    ): List<BlindSpot> {
        val totalIncomeFromTx = transactions.filter { it.type.equals(TransactionType.INCOME.name, true) }.sumOf { it.amount }
        val income = if (totalIncomeFromTx > 0.0) totalIncomeFromTx else userProfile.monthlyIncome
        val totalExpenses = transactions.filter { it.type.equals(TransactionType.EXPENSE.name, true) }.sumOf { it.amount }

        if (income <= 0.0 && totalExpenses <= 0.0 && transactions.isEmpty() && familyExpenses.isEmpty() && goals.isEmpty()) {
            return emptyList()
        }

        val spots = mutableListOf<BlindSpot>()
        val liquidSavings = if (userProfile.currentSavings > 0.0) {
            userProfile.currentSavings
        } else {
            (income - totalExpenses).coerceAtLeast(0.0)
        }

        // Blind Spot 1: Emergency savings deficit (only when expenses exist)
        val essentialExpensesFromTx = transactions
            .filter { it.type.equals(TransactionType.EXPENSE.name, true) && it.isEssential }
            .sumOf { it.amount }
        val essentialMonthly = if (essentialExpensesFromTx > 0.0) essentialExpensesFromTx else totalExpenses
        if (essentialMonthly > 0.0) {
            val monthsCovered = liquidSavings / essentialMonthly
            if (monthsCovered < 3.0) {
                spots.add(
                    BlindSpot(
                        id = "spot_emergency_deficit",
                        title = "Emergency Buffer Shorter Than Recommended",
                        severity = AlertSeverity.CRITICAL,
                        categoryIcon = "🛡️",
                        whatWeNoticed = "Your current savings (${CurrencyFormatter.formatINR(liquidSavings)}) cover approximately ${String.format("%.1f", monthsCovered)} months of essential expenses, below the 3-month safety benchmark.",
                        whyItMatters = "Any sudden medical event or income delay could force reliance on high-interest credit.",
                        suggestedAction = "Allocate monthly surplus toward an emergency reserve until at least 3 months (${CurrencyFormatter.formatINR(essentialMonthly * 3)}) are covered."
                    )
                )
            }
        }

        // Blind Spot 2: High Fixed Expense Commitments
        val fixedExpenses = budgetsWithSpent
            .filter { it.category in listOf(Category.BILLS, Category.EDUCATION, Category.TRANSPORT) }
            .sumOf { it.spent }
        if (income > 0.0 && fixedExpenses > 0.0) {
            val fixedRatio = (fixedExpenses / income) * 100.0
            if (fixedRatio > 40.0) {
                spots.add(
                    BlindSpot(
                        id = "spot_high_fixed_costs",
                        title = "High Proportion Committed to Fixed Expenses",
                        severity = AlertSeverity.WARNING,
                        categoryIcon = "🔒",
                        whatWeNoticed = "${fixedRatio.toInt()}% of your income is committed to fixed bills, transport, and education.",
                        whyItMatters = "High fixed obligations reduce flexibility to absorb unexpected shocks or grow investments.",
                        suggestedAction = "Audit recurring plans, utilities, and travel subscriptions for potential savings."
                    )
                )
            }
        }

        // Blind Spot 3: Active Goal Contribution Gap
        val activeGoal = goals.firstOrNull { it.remainingAmount > 0.0 }
        val monthlySurplus = (income - totalExpenses).coerceAtLeast(0.0)
        if (activeGoal != null && income > 0.0) {
            val monthsToTarget = 12.0
            val requiredMonthly = activeGoal.remainingAmount / monthsToTarget
            if (requiredMonthly > monthlySurplus && requiredMonthly > 0.0) {
                spots.add(
                    BlindSpot(
                        id = "spot_goal_shortfall",
                        title = "Savings Goal Requires Higher Monthly Contribution",
                        severity = AlertSeverity.WARNING,
                        categoryIcon = "🎯",
                        whatWeNoticed = "Reaching '${activeGoal.name}' in 12 months requires about ${CurrencyFormatter.formatINR(requiredMonthly)}/month, above your current monthly surplus of ${CurrencyFormatter.formatINR(monthlySurplus)}.",
                        whyItMatters = "Without adjusting contributions or timeline, your target date (${activeGoal.targetDate}) may slip.",
                        suggestedAction = "Direct discretionary savings into '${activeGoal.name}' or adjust the target date to match your pace."
                    )
                )
            }
        }

        // Blind Spot 4: Invisible Recurring Micro-Purchases
        val microPurchases = transactions.filter {
            it.type.equals(TransactionType.EXPENSE.name, true) && it.amount in 50.0..300.0
        }
        val microTotal = microPurchases.sumOf { it.amount }
        if (microPurchases.size >= 4 && microTotal >= 1000.0) {
            spots.add(
                BlindSpot(
                    id = "spot_micro_spending",
                    title = "Small Micro-Expenses Adding Up",
                    severity = AlertSeverity.INFO,
                    categoryIcon = "☕",
                    whatWeNoticed = "You logged ${microPurchases.size} small expenses between ₹50 and ₹300 totaling ${CurrencyFormatter.formatINR(microTotal)}.",
                    whyItMatters = "Frequent small payments can quietly add up to ${CurrencyFormatter.formatINR(microTotal * 12)} per year.",
                    suggestedAction = "Set a weekly micro-spend cap to keep small daily purchases intentional."
                )
            )
        }

        // Blind Spot 5: Non-Essential Spending Creep (Personal or Family)
        val nonEssentialPersonal = transactions
            .filter { it.type.equals(TransactionType.EXPENSE.name, true) && !it.isEssential }
            .sumOf { it.amount }
        val nonEssentialFamily = familyExpenses.filter { !it.isEssential }.sumOf { it.amount }
        if (income > 0.0 && nonEssentialPersonal > income * 0.30) {
            spots.add(
                BlindSpot(
                    id = "spot_non_essential_creep",
                    title = "High Non-Essential Spending Share",
                    severity = AlertSeverity.WARNING,
                    categoryIcon = "🛍️",
                    whatWeNoticed = "Non-essential spending reached ${CurrencyFormatter.formatINR(nonEssentialPersonal)} (${((nonEssentialPersonal / income) * 100).toInt()}% of income).",
                    whyItMatters = "Keeping discretionary outlays under 30% helps preserve long-term savings momentum.",
                    suggestedAction = "Review non-essential transactions and set category limits to stay balanced."
                )
            )
        }
        if (familyIncome > 0.0 && nonEssentialFamily > familyIncome * 0.25) {
            spots.add(
                BlindSpot(
                    id = "spot_family_non_essential",
                    title = "Household Non-Essential Outflow Elevated",
                    severity = AlertSeverity.WARNING,
                    categoryIcon = "👨‍👩‍👧‍👦",
                    whatWeNoticed = "Non-essential family spending reached ${CurrencyFormatter.formatINR(nonEssentialFamily)} (${((nonEssentialFamily / familyIncome) * 100).toInt()}% of household income).",
                    whyItMatters = "Discretionary household leakage can slow down shared family savings goals.",
                    suggestedAction = "Review non-essential family expenses together and reallocate surplus to shared goals."
                )
            )
        }

        return spots
    }

    // === EMERGENCY STRESS TEST & DOMINO EFFECT ===

    fun calculateEmergencyStressTest(
        savings: Double,
        essentialMonthlyExpenses: Double,
        scenario: StressScenario
    ): StressTestResult {
        if (savings <= 0.0 && essentialMonthlyExpenses <= 0.0) {
            return StressTestResult(
                scenario = scenario,
                essentialMonthlyExpense = 0.0,
                initialSavings = 0.0,
                remainingSavingsAfterShock = 0.0,
                monthsCoveredAfterShock = 0.0,
                resilienceStatus = ResilienceStatus.CRITICAL,
                shortfall = 0.0,
                explanation = "Add your monthly expenses and savings to run an emergency stress test.",
                recommendedSteps = listOf(
                    "Log your essential monthly expenses in Transactions.",
                    "Set your savings target or emergency reserve in Profile or Savings Goals."
                ),
                hasEnoughData = false
            )
        }

        val shockCost = scenario.lumpSumExpense + (scenario.incomeReductionMonths * essentialMonthlyExpenses)
        val adjustedMonthlyExpense = essentialMonthlyExpenses + scenario.monthlyExpenseHike

        val remainingSavings = (savings - shockCost).coerceAtLeast(0.0)
        val monthsCovered = if (adjustedMonthlyExpense > 0.0) remainingSavings / adjustedMonthlyExpense else 0.0
        val shortfall = if (savings < shockCost) shockCost - savings else 0.0

        val status = when {
            monthsCovered >= 6.0 -> ResilienceStatus.STABLE
            monthsCovered >= 3.0 -> ResilienceStatus.WATCH
            monthsCovered >= 1.5 -> ResilienceStatus.VULNERABLE
            else -> ResilienceStatus.CRITICAL
        }

        val explanation = when (scenario) {
            StressScenario.SALARY_DELAY_1M ->
                "If income is delayed by 30 days, your savings (${CurrencyFormatter.formatINR(savings)}) leave ${String.format("%.1f", monthsCovered)} months of remaining buffer."
            StressScenario.SALARY_DELAY_3M ->
                if (shortfall > 0)
                    "A 3-month income pause would deplete reserves, creating an estimated shortfall of ${CurrencyFormatter.formatINR(shortfall)}."
                else
                    "Your reserve can bridge a 90-day income disruption, leaving ${String.format("%.1f", monthsCovered)} months of buffer."
            StressScenario.MEDICAL_EMERGENCY_25K ->
                "A ₹25,000 medical expense reduces your reserve to ${CurrencyFormatter.formatINR(remainingSavings)}, covering ${String.format("%.1f", monthsCovered)} months."
            StressScenario.MAJOR_EXPENSE_50K ->
                if (shortfall > 0)
                    "A ₹50,000 emergency exceeds your current reserves by ${CurrencyFormatter.formatINR(shortfall)}."
                else
                    "Current savings absorb this ₹50,000 shock with ${String.format("%.1f", monthsCovered)} months remaining."
            StressScenario.RENT_HIKE ->
                "A ₹3,000/month cost increase raises annual expenses by ₹36,000, bringing your buffer to ${String.format("%.1f", monthsCovered)} months."
        }

        val steps = when (status) {
            ResilienceStatus.STABLE -> listOf(
                "Maintain your disciplined savings trajectory.",
                "Verify adequate health and term coverage to protect liquid savings.",
                "Keep emergency funds in instant-access accounts."
            )
            ResilienceStatus.WATCH -> listOf(
                "Build your emergency buffer toward 6 months of essential expenses.",
                "Pause large discretionary purchases until emergency targets are met.",
                "Keep reserves separate from daily spending accounts."
            )
            ResilienceStatus.VULNERABLE -> listOf(
                "Direct monthly surplus into your emergency cushion first.",
                "Review active recurring expenses to reduce fixed monthly burn.",
                "Track daily expenses closely to protect cashflow."
            )
            ResilienceStatus.CRITICAL -> listOf(
                "Prioritize essential living costs (food, housing, utilities) first.",
                "Build an initial 1-month emergency buffer as quickly as possible.",
                "Avoid high-interest short-term debt during cash crunches."
            )
        }

        return StressTestResult(
            scenario = scenario,
            essentialMonthlyExpense = adjustedMonthlyExpense,
            initialSavings = savings,
            remainingSavingsAfterShock = remainingSavings,
            monthsCoveredAfterShock = monthsCovered,
            resilienceStatus = status,
            shortfall = shortfall,
            explanation = explanation,
            recommendedSteps = steps,
            hasEnoughData = true
        )
    }

    fun getDominoScenarios(
        monthlyIncome: Double = 0.0,
        essentialMonthly: Double = 0.0,
        currentSavings: Double = 0.0,
        currentHealthScore: Int = 0
    ): List<DominoScenario> {
        if (monthlyIncome <= 0.0 && essentialMonthly <= 0.0) {
            return emptyList()
        }

        val emiAmount = (monthlyIncome * 0.25).coerceAtLeast(3000.0)
        val sipAmount = (monthlyIncome * 0.15).coerceAtLeast(1500.0)
        val r = 0.12 / 12.0
        val fv10Yr = sipAmount * (((1.0 + r).pow(120) - 1.0) / r) * (1.0 + r)
        val surplusAfterEmi = (monthlyIncome - essentialMonthly - emiAmount).coerceAtLeast(0.0)
        val projectedDropScore = (currentHealthScore - 18).coerceIn(15, 90)
        val projectedBoostScore = (currentHealthScore + 10).coerceIn(30, 99)

        return listOf(
            DominoScenario(
                triggerName = "New ${CurrencyFormatter.formatINR(emiAmount)}/mo EMI",
                triggerDescription = "Committing 25% of your ${CurrencyFormatter.formatINR(monthlyIncome)} income to a fixed monthly EMI",
                triggerEmoji = "💳",
                steps = listOf(
                    DominoNode(
                        stepNumber = 1,
                        title = "Immediate Cashflow Reduction",
                        description = "Monthly disposable income drops by ${CurrencyFormatter.formatINR(emiAmount)}.",
                        impactTag = "-${CurrencyFormatter.formatINR(emiAmount)} / mo",
                        isNegative = true
                    ),
                    DominoNode(
                        stepNumber = 2,
                        title = "Remaining Monthly Surplus Tightens",
                        description = "Available monthly surplus narrows to ${CurrencyFormatter.formatINR(surplusAfterEmi)} after essential expenses.",
                        impactTag = "Tighter Cashflow",
                        isNegative = true
                    ),
                    DominoNode(
                        stepNumber = 3,
                        title = "Emergency Buffer Growth Slows",
                        description = "Building a 3-month buffer (${CurrencyFormatter.formatINR(essentialMonthly * 3)}) takes longer with fixed debt obligations.",
                        impactTag = "Slower Buffer",
                        isNegative = true
                    ),
                    DominoNode(
                        stepNumber = 4,
                        title = "Health Score Impact",
                        description = if (currentHealthScore > 0) "Your health score could dip from $currentHealthScore/100 toward $projectedDropScore/100." else "Fixed obligations increase financial sensitivity to income delays.",
                        impactTag = if (currentHealthScore > 0) "Est: $projectedDropScore/100" else "Higher Risk",
                        isNegative = true
                    )
                )
            ),
            DominoScenario(
                triggerName = "Automate ${CurrencyFormatter.formatINR(sipAmount)}/mo SIP",
                triggerDescription = "Saving 15% of your income automatically before discretionary spending",
                triggerEmoji = "🚀",
                steps = listOf(
                    DominoNode(
                        stepNumber = 1,
                        title = "Pay Yourself First Enforced",
                        description = "${CurrencyFormatter.formatINR(sipAmount)} is set aside immediately each month.",
                        impactTag = "Habit Built",
                        isNegative = false
                    ),
                    DominoNode(
                        stepNumber = 2,
                        title = "Compounding Growth Unlocked",
                        description = "At 12% illustrative annual return, ${CurrencyFormatter.formatINR(sipAmount)}/mo grows to ~${CurrencyFormatter.formatINR(fv10Yr)} in 10 years.",
                        impactTag = "+${CurrencyFormatter.formatINR(fv10Yr)}",
                        isNegative = false
                    ),
                    DominoNode(
                        stepNumber = 3,
                        title = "Resilience Strengthens",
                        description = if (currentHealthScore > 0) "Consistent saving supports lifting your health score toward $projectedBoostScore/100." else "Steady contributions expand your financial cushion month over month.",
                        impactTag = if (currentHealthScore > 0) "Est: $projectedBoostScore/100" else "Stronger Buffer",
                        isNegative = false
                    )
                )
            )
        )
    }

    // === INVISIBLE MONEY CALCULATOR (STRICTLY FROM REAL TRANSACTIONS) ===

    fun calculateInvisibleMoney(transactions: List<TransactionEntity>): InvisibleMoneyReport {
        val expenseTx = transactions.filter { it.type.equals(TransactionType.EXPENSE.name, true) }

        val snacks = expenseTx.filter {
            it.amount in 20.0..300.0 && (
                it.category.equals(Category.FOOD.displayName, true) ||
                    it.description.contains("Chai", true) ||
                    it.description.contains("Coffee", true) ||
                    it.description.contains("Snack", true)
                )
        }
        val streaming = expenseTx.filter {
            it.category.equals(Category.ENTERTAINMENT.displayName, true) && it.amount in 99.0..700.0
        }
        val deliveryCab = expenseTx.filter {
            it.amount in 40.0..350.0 && (
                it.category.equals(Category.TRANSPORT.displayName, true) ||
                    it.description.contains("Auto", true) ||
                    it.description.contains("Cab", true) ||
                    it.description.contains("Delivery", true)
                )
        }

        val snackSum = snacks.sumOf { it.amount }
        val streamSum = streaming.sumOf { it.amount }
        val cabSum = deliveryCab.sumOf { it.amount }

        val r = 0.12 / 12.0
        val n = 60
        fun compound5Yr(monthly: Double): Double =
            if (monthly > 0.0) monthly * (((1.0 + r).pow(n) - 1.0) / r) * (1.0 + r) else 0.0

        val items = buildList {
            if (snackSum > 0.0) {
                add(
                    InvisibleMoneyItem(
                        description = "Small Food, Coffee & Snack Purchases",
                        monthlyEstimate = snackSum,
                        yearlyEstimate = snackSum * 12.0,
                        countPerMonth = snacks.size,
                        emoji = "☕",
                        potential5YrInvestmentValue = compound5Yr(snackSum)
                    )
                )
            }
            if (streamSum > 0.0) {
                add(
                    InvisibleMoneyItem(
                        description = "Entertainment & Subscription Charges",
                        monthlyEstimate = streamSum,
                        yearlyEstimate = streamSum * 12.0,
                        countPerMonth = streaming.size,
                        emoji = "📱",
                        potential5YrInvestmentValue = compound5Yr(streamSum)
                    )
                )
            }
            if (cabSum > 0.0) {
                add(
                    InvisibleMoneyItem(
                        description = "Short-Distance Rides & Delivery Fees",
                        monthlyEstimate = cabSum,
                        yearlyEstimate = cabSum * 12.0,
                        countPerMonth = deliveryCab.size,
                        emoji = "🛵",
                        potential5YrInvestmentValue = compound5Yr(cabSum)
                    )
                )
            }
        }

        val totalMonthly = items.sumOf { it.monthlyEstimate }
        val totalYearly = totalMonthly * 12.0
        val potential5Yr = compound5Yr(totalMonthly)

        return InvisibleMoneyReport(
            totalMonthlyInvisible = totalMonthly,
            totalYearlyInvisible = totalYearly,
            potential5YrWealth = potential5Yr,
            items = items
        )
    }

    // === FAMILY FINANCIAL HEALTH SCORE ===

    fun calculateFamilyHealthScore(
        totalIncome: Double,
        totalExpenses: Double,
        budgetsWithSpent: List<FamilyBudgetWithSpent>,
        emergencyTarget: Double,
        currentEmergencyFund: Double,
        goals: List<FamilyGoalEntity>
    ): FamilyHealthScore {
        if (totalIncome <= 0.0 && totalExpenses <= 0.0 && budgetsWithSpent.isEmpty() && goals.isEmpty()) {
            return FamilyHealthScore(
                overallScore = 0,
                label = "Not Enough Data",
                budgetScore = 0,
                savingsStrength = 0,
                emergencyPreparedness = 0,
                debtPressureScore = 0,
                goalProgressScore = 0,
                advice = "Add family members, income, and expenses to calculate your household resilience score.",
                positiveAreas = emptyList(),
                improvementAreas = emptyList(),
                hasEnoughData = false
            )
        }

        if (totalIncome <= 0.0) {
            return FamilyHealthScore(
                overallScore = 0,
                label = "Add Income",
                budgetScore = 0,
                savingsStrength = 0,
                emergencyPreparedness = 0,
                debtPressureScore = 0,
                goalProgressScore = 0,
                advice = "Add at least one earning family member's monthly income to compute the household score.",
                positiveAreas = emptyList(),
                improvementAreas = listOf("Add family member income"),
                hasEnoughData = false
            )
        }

        val hasBudgets = budgetsWithSpent.isNotEmpty()
        val budgetScore = if (hasBudgets) {
            val nonExceeded = budgetsWithSpent.count { it.spent <= it.limit }
            ((nonExceeded.toDouble() / budgetsWithSpent.size) * 100.0).toInt()
        } else 0

        val netSavings = (totalIncome - totalExpenses).coerceAtLeast(0.0)
        val savingsRate = (netSavings / totalIncome) * 100.0
        val savingsStrength = ((savingsRate / 25.0) * 100.0).coerceIn(0.0, 100.0).toInt()

        val target = if (emergencyTarget > 0.0) emergencyTarget else totalExpenses * 6.0
        val emergencyPreparedness = if (target > 0.0) {
            ((currentEmergencyFund / target) * 100.0).coerceIn(0.0, 100.0).toInt()
        } else 0

        val expenseRatio = (totalExpenses / totalIncome) * 100.0
        val debtPressureScore = when {
            expenseRatio <= 60.0 -> 90
            expenseRatio <= 75.0 -> 75
            expenseRatio <= 90.0 -> 55
            else -> 35
        }

        val hasGoals = goals.isNotEmpty()
        val goalProgressScore = if (hasGoals) {
            (goals.map { it.progressPercentage }.average()).toInt().coerceIn(0, 100)
        } else 0

        val overall = if (hasBudgets && hasGoals) {
            (budgetScore * 0.25 + savingsStrength * 0.25 + emergencyPreparedness * 0.25 + debtPressureScore * 0.15 + goalProgressScore * 0.10).toInt()
        } else {
            (savingsStrength * 0.45 + emergencyPreparedness * 0.30 + debtPressureScore * 0.25).toInt()
        }.coerceIn(0, 99)

        val label = when {
            overall >= 80 -> "Resilient & Stable"
            overall >= 65 -> "Good Progress"
            overall >= 50 -> "Fair / Needs Attention"
            else -> "Vulnerable"
        }

        val positives = mutableListOf<String>()
        val improvements = mutableListOf<String>()

        if (savingsRate >= 20.0) positives.add("Strong household savings rate of ${savingsRate.toInt()}%")
        if (hasBudgets && budgetScore >= 80) positives.add("Disciplined adherence to household budgets")
        if (emergencyPreparedness >= 50) positives.add("Emergency cushion is at $emergencyPreparedness% of target")

        if (emergencyPreparedness < 50 && target > 0.0) improvements.add("Grow your household emergency reserve toward ${CurrencyFormatter.formatINR(target)}")
        if (hasBudgets && budgetScore < 70) improvements.add("Some household budgets are exceeded; review top expenses")
        if (savingsRate < 15.0) improvements.add("Household savings rate is below 20%")

        val advice = if (overall >= 75) {
            "Your household shows strong resilience based on recorded income and spending."
        } else {
            "Reviewing discretionary expenses and growing your emergency reserve will raise your family score."
        }

        return FamilyHealthScore(
            overallScore = overall,
            label = label,
            budgetScore = budgetScore,
            savingsStrength = savingsStrength,
            emergencyPreparedness = emergencyPreparedness,
            debtPressureScore = debtPressureScore,
            goalProgressScore = goalProgressScore,
            advice = advice,
            positiveAreas = positives,
            improvementAreas = improvements,
            hasEnoughData = true
        )
    }

    // === FAMILY CHALLENGES (Educational Simulation) ===

    fun getFamilyMoneyChallenges(): List<FamilyMoneyChallenge> {
        return listOf(
            FamilyMoneyChallenge(
                id = "challenge_extra_5000",
                scenarioTitle = "Scenario: Unexpected ₹5,000 Surplus",
                contextDescription = "Imagine your household receives an unexpected ₹5,000 bonus or cashback. Compare how different allocation choices affect long-term resilience:",
                amountToDecide = 5000.0,
                options = listOf(
                    MoneyChallengeOption(
                        id = "save_all",
                        title = "Deposit All in Emergency Fund",
                        emoji = "🛡️",
                        summary = "Add ₹5,000 directly into a liquid emergency reserve.",
                        advantages = "Strengthens financial resilience immediately; expands safety runway without risk.",
                        limitations = "Provides zero immediate celebration for hard work.",
                        whenItMakesSense = "Best when emergency fund is under 3 months of essential expenses.",
                        longTermImpact = "Compounds into immediate peace of mind during unexpected shocks."
                    ),
                    MoneyChallengeOption(
                        id = "invest_all",
                        title = "Invest in Equity Mutual Fund (SIP)",
                        emoji = "📈",
                        summary = "Put the entire ₹5,000 into a diversified index/equity fund.",
                        advantages = "Beats inflation; potential to grow over a 10-year period.",
                        limitations = "Subject to short-term market volatility; not ideal for urgent emergencies.",
                        whenItMakesSense = "Ideal when emergency reserve is already funded and time horizon is >5 years.",
                        longTermImpact = "Maximizes long-term wealth creation."
                    ),
                    MoneyChallengeOption(
                        id = "split_50_50",
                        title = "Smart Split: 50% Save, 50% Reward",
                        emoji = "⚖️",
                        summary = "Save ₹2,500 towards goals and enjoy ₹2,500 together.",
                        advantages = "Balanced approach: funds the future while rewarding discipline.",
                        limitations = "Takes slightly longer to reach financial milestones than 100% saving.",
                        whenItMakesSense = "Recommended for sustainable long-term financial habits.",
                        longTermImpact = "Builds a healthy relationship with money without burnout."
                    ),
                    MoneyChallengeOption(
                        id = "spend_all",
                        title = "Spend Entirely on Lifestyle / Shopping",
                        emoji = "🛍️",
                        summary = "Use the full ₹5,000 for immediate non-essential purchases.",
                        advantages = "Immediate gratification.",
                        limitations = "Zero wealth accumulation; reinforces lifestyle inflation.",
                        whenItMakesSense = "Only when emergency and goal targets are already satisfied.",
                        longTermImpact = "Missed opportunity to build financial security."
                    )
                )
            )
        )
    }
}
