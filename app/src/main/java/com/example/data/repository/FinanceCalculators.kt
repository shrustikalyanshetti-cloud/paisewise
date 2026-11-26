package com.example.data.repository

import com.example.data.model.AlertSeverity
import com.example.data.model.BlindSpot
import com.example.data.model.BudgetEntity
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
        val remainingBudget = (totalBudget - totalExpenses).coerceAtLeast(0.0)
        return if (daysRemaining > 0) remainingBudget / daysRemaining else remainingBudget
    }

    fun calculate50_30_20(monthlyIncome: Double): BudgetGuideline {
        return BudgetGuideline(
            needs = monthlyIncome * 0.50,
            wants = monthlyIncome * 0.30,
            savings = monthlyIncome * 0.20
        )
    }

    fun calculateFinancialHealthScore(
        income: Double,
        expenses: Double,
        budgetsWithSpent: List<BudgetWithSpent>,
        emergencySaved: Double
    ): FinancialHealthScore {
        if (income <= 0) {
            return FinancialHealthScore(
                overallScore = 50,
                label = "Fair",
                savingsScore = 50,
                budgetScore = 50,
                expenseScore = 50,
                emergencyScore = 50,
                advice = "Start logging your income and regular expenses to generate your health score."
            )
        }

        // 1. Savings rate score (target: >= 20% gives 100%)
        val savings = (income - expenses).coerceAtLeast(0.0)
        val savingsRate = (savings / income) * 100.0
        val savingsScore = ((savingsRate / 20.0) * 100.0).coerceIn(0.0, 100.0).toInt()

        // 2. Budget discipline (ratio of non-exceeded budgets)
        val budgetScore = if (budgetsWithSpent.isNotEmpty()) {
            val nonExceeded = budgetsWithSpent.count { it.spent <= it.limit }
            ((nonExceeded.toDouble() / budgetsWithSpent.size) * 100.0).toInt()
        } else {
            75
        }

        // 3. Expense control (Expenses <= 70% of income is ideal)
        val expenseRatio = (expenses / income) * 100.0
        val expenseScore = when {
            expenseRatio <= 60.0 -> 95
            expenseRatio <= 75.0 -> 80
            expenseRatio <= 90.0 -> 65
            expenseRatio <= 100.0 -> 45
            else -> 25
        }

        // 4. Emergency fund progress (ideal is 3x monthly expenses)
        val emergencyTarget = (expenses * 3.0).coerceAtLeast(15000.0)
        val emergencyScore = ((emergencySaved / emergencyTarget) * 100.0).coerceIn(0.0, 100.0).toInt()

        // Weighted overall score: Savings (30%), Budget (30%), Expense control (20%), Emergency (20%)
        val overall = (savingsScore * 0.30 + budgetScore * 0.30 + expenseScore * 0.20 + emergencyScore * 0.20).toInt()
            .coerceIn(10, 99)

        val label = when {
            overall >= 85 -> "Excellent"
            overall >= 70 -> "Good"
            overall >= 50 -> "Fair"
            else -> "Needs Attention"
        }

        val advice = when {
            savingsRate >= 25.0 && budgetScore >= 80 ->
                "Outstanding financial discipline! You have a high savings rate and strong budget adherence."
            budgetScore < 70 ->
                "A few categories are exceeding their limits. Trimming discretionary spending will quickly raise your score."
            savingsRate < 15.0 ->
                "Try allocating at least 20% of your income towards savings before spending."
            emergencyScore < 50 ->
                "Focus on building your emergency cushion to cover at least 3 months of essential expenses."
            else ->
                "You're doing well! Keeping discretionary shopping under control will keep you safely on track."
        }

        return FinancialHealthScore(
            overallScore = overall,
            label = label,
            savingsScore = savingsScore,
            budgetScore = budgetScore,
            expenseScore = expenseScore,
            emergencyScore = emergencyScore,
            advice = advice
        )
    }

    fun generateInsights(
        income: Double,
        expenses: Double,
        transactions: List<TransactionEntity>,
        budgetsWithSpent: List<BudgetWithSpent>,
        goals: List<SavingsGoalEntity>
    ): List<SmartInsight> {
        val insights = mutableListOf<SmartInsight>()

        // 1. Savings rate insight
        if (income > 0) {
            val savings = (income - expenses).coerceAtLeast(0.0)
            val rate = ((savings / income) * 100.0).toInt()
            if (rate >= 20) {
                insights.add(
                    SmartInsight(
                        id = "savings_positive",
                        title = "Strong Savings Habit",
                        message = "You have saved $rate% of your income this month. Great discipline towards your future!",
                        type = InsightType.POSITIVE,
                        metricValue = "$rate% Saved"
                    )
                )
            } else {
                insights.add(
                    SmartInsight(
                        id = "savings_tip",
                        title = "Boost Your Savings",
                        message = "Your savings rate is currently $rate%. Aim for the 50/30/20 rule to reach 20% savings.",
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
                    message = "Spending in $names has exceeded the allocated limit. Review recent entries to cut back.",
                    type = InsightType.WARNING,
                    metricValue = "${exceeded.size} Exceeded"
                )
            )
        } else if (budgetsWithSpent.isNotEmpty()) {
            insights.add(
                SmartInsight(
                    id = "budget_positive",
                    title = "Within Monthly Budget",
                    message = "All active categories are well within their planned limits this month. Keep it up!",
                    type = InsightType.POSITIVE,
                    metricValue = "100% On Track"
                )
            )
        }

        // 3. Category spending insight
        val foodBudget = budgetsWithSpent.find { it.category == Category.FOOD }
        if (foodBudget != null && foodBudget.usagePercentage > 75) {
            insights.add(
                SmartInsight(
                    id = "food_usage",
                    title = "Food & Dining Alert",
                    message = "You have used ${foodBudget.usagePercentage.toInt()}% of your Food budget. Consider cooking or campus dining.",
                    type = InsightType.WARNING,
                    metricValue = "${foodBudget.usagePercentage.toInt()}%"
                )
            )
        }

        // 4. Savings Goal insight
        val laptopGoal = goals.find { it.name.contains("Laptop", ignoreCase = true) } ?: goals.firstOrNull()
        if (laptopGoal != null) {
            insights.add(
                SmartInsight(
                    id = "goal_progress",
                    title = "${laptopGoal.iconEmoji} ${laptopGoal.name} Goal",
                    message = "You have saved ${laptopGoal.progressPercentage.toInt()}% towards your target. On track for ${laptopGoal.targetDate}!",
                    type = InsightType.POSITIVE,
                    metricValue = "${laptopGoal.progressPercentage.toInt()}%"
                )
            )
        }

        // 5. Practical improvement tip
        insights.add(
            SmartInsight(
                id = "discretionary_tip",
                title = "Smart Micro-Saving Tip",
                message = "Reducing discretionary expenses like takeout or impulse shopping by ₹500 can add up to ₹6,000 extra savings yearly.",
                type = InsightType.TIP,
                metricValue = "+₹500/mo"
            )
        )

        return insights
    }

    fun generateAlerts(
        budgetsWithSpent: List<BudgetWithSpent>,
        income: Double,
        expenses: Double
    ): List<SpendingAlert> {
        val alerts = mutableListOf<SpendingAlert>()

        // Check for exceeded budgets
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

        // Check overall balance
        if (income > 0 && expenses > income) {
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
        currentAge: Int = 22,
        monthlyIncome: Double = 25000.0,
        monthlyExpenses: Double = 16400.0,
        currentSavings: Double = 12000.0,
        monthlySavings: Double = 5000.0,
        horizonYears: Int = 10,
        annualReturnRate: Double = 0.10, // 10% expected annual return
        annualIncomeGrowth: Double = 0.08, // 8% expected career growth
        annualExpenseGrowth: Double = 0.06 // 6% expected inflation
    ): FutureProjectionSummary {
        val points = mutableListOf<FutureProjectionPoint>()
        var runningSavings = currentSavings
        var runningMonthlyIncome = monthlyIncome
        var runningMonthlyExpenses = monthlyExpenses
        var runningMonthlySavings = monthlySavings
        var totalInvested = currentSavings

        points.add(
            FutureProjectionPoint(
                year = 0,
                age = currentAge,
                projectedSavings = currentSavings,
                projectedAnnualExpenses = monthlyExpenses * 12,
                projectedAnnualIncome = monthlyIncome * 12,
                projectedNetWorth = currentSavings
            )
        )

        for (year in 1..horizonYears) {
            // Apply annual salary increment and inflation
            runningMonthlyIncome *= (1.0 + annualIncomeGrowth)
            runningMonthlyExpenses *= (1.0 + annualExpenseGrowth)
            runningMonthlySavings = (runningMonthlyIncome - runningMonthlyExpenses).coerceAtLeast(monthlySavings)

            // Monthly compounding for 12 months
            val monthlyRate = annualReturnRate / 12.0
            for (m in 1..12) {
                runningSavings = (runningSavings + runningMonthlySavings) * (1.0 + monthlyRate)
                totalInvested += runningMonthlySavings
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
        val emergencyCoverageMonths = if (endMonthlyExpense > 0) runningSavings / endMonthlyExpense else 12.0
        val resilienceScore = (70 + (emergencyCoverageMonths * 3).toInt()).coerceIn(40, 99)

        return FutureProjectionSummary(
            horizonYears = horizonYears,
            endSavings = runningSavings,
            totalInvested = totalInvested,
            totalInterestEarned = totalInterest,
            emergencyCoverageMonths = emergencyCoverageMonths,
            resilienceScore = resilienceScore,
            goalAchieved = runningSavings >= 300000.0,
            pathPoints = points
        )
    }

    fun calculateWhatIfScenarios(
        currentSavings: Double = 12000.0,
        monthlyIncome: Double = 25000.0,
        monthlyExpenses: Double = 16400.0,
        monthlySavings: Double = 5000.0
    ): List<WhatIfComparison> {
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
            // Scenario A: Save ₹2,000 more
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
                    explanation = "Increasing monthly savings by ₹2,000 adds over ${CurrencyFormatter.formatINR(alt5 - base5)} to your 5-year wealth through compounding, accelerating your goals by 18 months."
                )
            },
            // Scenario B: Reduce monthly expenses by ₹3,000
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
                    explanation = "Cutting ₹3,000 in discretionary lifestyle expenses permanently frees up cashflow and can generate an extra ${CurrencyFormatter.formatINR(alt10 - base10)} over 10 years."
                )
            },
            // Scenario C: Take a ₹10 Lakh Loan (EMI approx ₹9,650/mo)
            run {
                val emi = 9650.0
                val adjSavings = (monthlySavings - 6000.0).coerceAtLeast(1000.0)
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
                    explanation = "A ₹10 Lakh loan locks ₹9,650/mo into mandatory EMIs, reducing your monthly savings capacity and slowing your other goals unless income increases accordingly."
                )
            },
            // Scenario D: Boost Emergency Fund to 6 months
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
                    explanation = "Securing a 6-month liquid emergency cushion prevents you from dipping into retirement investments or taking costly credit card debt when emergencies occur."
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
        familyIncome: Double = 50000.0
    ): List<BlindSpot> {
        val spots = mutableListOf<BlindSpot>()

        val totalExpenses = transactions.filter { it.type == TransactionType.EXPENSE.name }.sumOf { it.amount }
        val income = if (userProfile.monthlyIncome > 0) userProfile.monthlyIncome else 25000.0
        val currentSavings = userProfile.currentSavings

        // Blind Spot 1: Emergency savings deficit
        val essentialMonthly = totalExpenses * 0.75
        val monthsCovered = if (essentialMonthly > 0) currentSavings / essentialMonthly else 0.5
        if (monthsCovered < 3.0) {
            spots.add(
                BlindSpot(
                    id = "spot_emergency_deficit",
                    title = "Emergency Buffer Shorter Than Recommended",
                    severity = AlertSeverity.CRITICAL,
                    categoryIcon = "🛡️",
                    whatWeNoticed = "Your current savings cover approximately ${String.format("%.1f", monthsCovered)} months of essential expenses, below the 3 to 6-month safety benchmark.",
                    whyItMatters = "Any sudden medical event, family emergency, or salary delay could force you to borrow high-interest loans.",
                    suggestedAction = "Temporarily allocate 50% of your monthly savings into a high-liquidity emergency fund until at least 3 months (${CurrencyFormatter.formatINR(essentialMonthly * 3)}) are secured."
                )
            )
        }

        // Blind Spot 2: High Fixed Expense Commitments
        val fixedExpenses = budgetsWithSpent
            .filter { it.category in listOf(Category.BILLS, Category.EDUCATION, Category.TRANSPORT) }
            .sumOf { it.spent }
        val fixedRatio = if (income > 0) (fixedExpenses / income) * 100.0 else 0.0
        if (fixedRatio > 40.0) {
            spots.add(
                BlindSpot(
                    id = "spot_high_fixed_costs",
                    title = "High Proportion Committed to Fixed Expenses",
                    severity = AlertSeverity.WARNING,
                    categoryIcon = "🔒",
                    whatWeNoticed = "${fixedRatio.toInt()}% of your income is already spoken for by fixed commitments (bills, transport, education).",
                    whyItMatters = "High fixed obligations reduce your agility to absorb unexpected financial shocks or capitalize on investment opportunities.",
                    suggestedAction = "Audit monthly utility plans, subscriptions, and recurring travel passes for optimization opportunities."
                )
            )
        }

        // Blind Spot 3: Goal Timeline Contribution Mismatch
        val laptopGoal = goals.find { it.name.contains("Laptop", ignoreCase = true) }
        if (laptopGoal != null && laptopGoal.remainingAmount > 0) {
            val monthsToTarget = 12.0 // e.g. 12-14 months
            val requiredMonthly = laptopGoal.remainingAmount / monthsToTarget
            val currentMonthlySavings = userProfile.usualSavings
            if (requiredMonthly > currentMonthlySavings) {
                spots.add(
                    BlindSpot(
                        id = "spot_goal_shortfall",
                        title = "Savings Goal May Require Higher Contribution",
                        severity = AlertSeverity.WARNING,
                        categoryIcon = "🎯",
                        whatWeNoticed = "Reaching your ${laptopGoal.name} goal by ${laptopGoal.targetDate} requires saving ${CurrencyFormatter.formatINR(requiredMonthly)}/month, which is higher than your current allocation.",
                        whyItMatters = "Without an adjustment, you may experience an estimated shortfall of ${CurrencyFormatter.formatINR(laptopGoal.remainingAmount - (currentMonthlySavings * monthsToTarget))} when the target date arrives.",
                        suggestedAction = "Increase your monthly goal contribution by trimming discretionary expenses, or extend the target date slightly to keep monthly installments realistic."
                    )
                )
            }
        }

        // Blind Spot 4: Invisible Recurring Micro-Purchases
        val microPurchases = transactions.filter {
            it.type == TransactionType.EXPENSE.name && it.amount in 50.0..300.0
        }
        val microTotal = microPurchases.sumOf { it.amount }
        if (microPurchases.size >= 4 && microTotal >= 1000.0) {
            spots.add(
                BlindSpot(
                    id = "spot_micro_spending",
                    title = "Invisible Micro-Expenses Adding Up Quietly",
                    severity = AlertSeverity.INFO,
                    categoryIcon = "☕",
                    whatWeNoticed = "You logged ${microPurchases.size} small transactions between ₹50 and ₹300 totaling ${CurrencyFormatter.formatINR(microTotal)} this month.",
                    whyItMatters = "Frequent small digital UPI purchases often go unnoticed but quietly erode up to ${CurrencyFormatter.formatINR(microTotal * 12)} per year from your savings.",
                    suggestedAction = "Set a dedicated weekly petty cash/UPI budget limit (e.g. ₹500/week) to contain impulsive micro-spending."
                )
            )
        }

        // Blind Spot 5: Non-Essential Spending Creep
        val nonEssentialExpenses = familyExpenses.filter { !it.isEssential }.sumOf { it.amount }
        if (nonEssentialExpenses > 8000.0) {
            spots.add(
                BlindSpot(
                    id = "spot_family_non_essential",
                    title = "Household Non-Essential Outflow is Rising",
                    severity = AlertSeverity.WARNING,
                    categoryIcon = "🛍️",
                    whatWeNoticed = "Non-essential family spending (dining, shopping, impulse outings) reached ${CurrencyFormatter.formatINR(nonEssentialExpenses)} this month.",
                    whyItMatters = "Discretionary leakage delays milestone funding for shared family goals like children's education.",
                    suggestedAction = "Discuss a 10% voluntary family spending pause on non-essentials this weekend to channel funds into your shared goal."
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
        val shockCost = scenario.lumpSumExpense + (scenario.incomeReductionMonths * essentialMonthlyExpenses)
        val adjustedMonthlyExpense = essentialMonthlyExpenses + scenario.monthlyExpenseHike

        val remainingSavings = (savings - shockCost).coerceAtLeast(0.0)
        val monthsCovered = if (adjustedMonthlyExpense > 0) remainingSavings / adjustedMonthlyExpense else 0.0
        val shortfall = if (savings < shockCost) shockCost - savings else 0.0

        val status = when {
            monthsCovered >= 6.0 -> ResilienceStatus.STABLE
            monthsCovered >= 3.0 -> ResilienceStatus.WATCH
            monthsCovered >= 1.5 -> ResilienceStatus.VULNERABLE
            else -> ResilienceStatus.CRITICAL
        }

        val explanation = when (scenario) {
            StressScenario.SALARY_DELAY_1M ->
                "If salary is delayed by 30 days, your savings can absorb the month's essential expenses with ${String.format("%.1f", monthsCovered)} months of remaining buffer."
            StressScenario.SALARY_DELAY_3M ->
                if (shortfall > 0)
                    "A 3-month salary pause would deplete liquid reserves, creating an estimated shortfall of ${CurrencyFormatter.formatINR(shortfall)}."
                else
                    "Your liquid reserve can bridge a 90-day salary disruption, leaving ${String.format("%.1f", monthsCovered)} months of remaining buffer."
            StressScenario.MEDICAL_EMERGENCY_25K ->
                "A ₹25,000 sudden hospital bill reduces your reserve, leaving ${String.format("%.1f", monthsCovered)} months of living costs covered."
            StressScenario.MAJOR_EXPENSE_50K ->
                if (shortfall > 0)
                    "A ₹50,000 emergency expense exceeds current reserves by ${CurrencyFormatter.formatINR(shortfall)}, requiring external borrowing."
                else
                    "Current savings can absorb this ₹50,000 shock, with ${String.format("%.1f", monthsCovered)} months remaining for essentials."
            StressScenario.RENT_HIKE ->
                "A ₹3,000/month recurring cost hike increases annual expenses by ₹36,000, lowering your ongoing resilience buffer."
        }

        val steps = when (status) {
            ResilienceStatus.STABLE -> listOf(
                "Maintain your disciplined savings trajectory.",
                "Review health and term insurance to guard against medical shocks without touching liquid savings.",
                "Consider parking part of your reserve in a sweep-in FD for higher returns."
            )
            ResilienceStatus.WATCH -> listOf(
                "Prioritize building your emergency buffer to at least 4–6 months.",
                "Delay non-essential gadget upgrades or holiday travel until emergency targets are met.",
                "Keep emergency reserves in instant-redemption accounts with zero penalty."
            )
            ResilienceStatus.VULNERABLE -> listOf(
                "Temporarily divert all discretionary spending into your emergency cushion.",
                "Verify whether employer or government health cover is active for all family members.",
                "Set a weekly cash budget to prevent unintentional digital spending."
            )
            ResilienceStatus.CRITICAL -> listOf(
                "Create an immediate survival budget covering strictly food, shelter, and electricity.",
                "Reach out to trusted family members rather than high-interest instant loan apps.",
                "Explore short-term freelancing or side gigs to supplement cashflow immediately."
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
            recommendedSteps = steps
        )
    }

    fun getDominoScenarios(): List<DominoScenario> {
        return listOf(
            DominoScenario(
                triggerName = "New ₹15,000 Gadget / Car EMI",
                triggerDescription = "Committing to a new fixed monthly financing obligation for 36 months",
                triggerEmoji = "🚗",
                steps = listOf(
                    DominoNode(
                        stepNumber = 1,
                        title = "Immediate Cashflow Reduction",
                        description = "Monthly disposable household income instantly decreases by ₹15,000.",
                        impactTag = "-₹15,000 / mo",
                        isNegative = true
                    ),
                    DominoNode(
                        stepNumber = 2,
                        title = "Monthly Savings Compressed",
                        description = "Discretionary and goal savings allocations are cut by 40% to fund the EMI.",
                        impactTag = "Savings Slowed",
                        isNegative = true
                    ),
                    DominoNode(
                        stepNumber = 3,
                        title = "Emergency Fund Growth Stalled",
                        description = "Reaching a 6-month safety buffer is delayed by an estimated 14 months.",
                        impactTag = "+14 Mos Delay",
                        isNegative = true
                    ),
                    DominoNode(
                        stepNumber = 4,
                        title = "Higher Vulnerability to Shocks",
                        description = "Any sudden medical event or job transition now risks debt defaults.",
                        impactTag = "Risk Elevated",
                        isNegative = true
                    ),
                    DominoNode(
                        stepNumber = 5,
                        title = "Overall Financial Resilience Drops",
                        description = "Your financial health score drops from 82/100 to 58/100 due to fixed debt load.",
                        impactTag = "Score: 58 / 100",
                        isNegative = true
                    )
                )
            ),
            DominoScenario(
                triggerName = "Automate ₹3,000 Monthly SIP Today",
                triggerDescription = "Directing ₹3,000 into a disciplined mutual fund on salary day",
                triggerEmoji = "🚀",
                steps = listOf(
                    DominoNode(
                        stepNumber = 1,
                        title = "Pay Yourself First Enforced",
                        description = "Money is saved before lifestyle spending consumes it.",
                        impactTag = "Habit Built",
                        isNegative = false
                    ),
                    DominoNode(
                        stepNumber = 2,
                        title = "Lifestyle Creep Curtailed",
                        description = "Frees you from unnecessary takeout and impulse shopping without deprivation.",
                        impactTag = "Zero Waste",
                        isNegative = false
                    ),
                    DominoNode(
                        stepNumber = 3,
                        title = "Power of Compounding Unlocked",
                        description = "Generates an estimated ₹2.4 Lakhs in 5 years and ₹6.1 Lakhs in 10 years at 12%.",
                        impactTag = "+₹6.1L Wealth",
                        isNegative = false
                    ),
                    DominoNode(
                        stepNumber = 4,
                        title = "Early Goal Achievement",
                        description = "Children's higher education or laptop fund is achieved 2 years ahead of schedule.",
                        impactTag = "2 Yrs Ahead",
                        isNegative = false
                    ),
                    DominoNode(
                        stepNumber = 5,
                        title = "Family Peace of Mind",
                        description = "Financial resilience score elevates to 88/100 with strong peace of mind.",
                        impactTag = "Resilience: 88",
                        isNegative = false
                    )
                )
            )
        )
    }

    // === INVISIBLE MONEY CALCULATOR ===

    fun calculateInvisibleMoney(transactions: List<TransactionEntity>): InvisibleMoneyReport {
        val expenseTx = transactions.filter { it.type == TransactionType.EXPENSE.name }

        // Detect coffee/tea snacks, online delivery fees, convenience charges, streaming
        val snacks = expenseTx.filter {
            it.amount in 40.0..250.0 && (it.category == Category.FOOD.displayName || it.description.contains("Chai", true) || it.description.contains("Coffee", true))
        }
        val streaming = expenseTx.filter {
            it.category == Category.ENTERTAINMENT.displayName && it.amount in 150.0..600.0
        }
        val deliveryCab = expenseTx.filter {
            it.amount in 50.0..300.0 && (it.category == Category.TRANSPORT.displayName || it.description.contains("Auto", true) || it.description.contains("Cab", true))
        }

        val snackSum = snacks.sumOf { it.amount }.let { if (it > 0) it else 950.0 }
        val streamSum = streaming.sumOf { it.amount }.let { if (it > 0) it else 450.0 }
        val cabSum = deliveryCab.sumOf { it.amount }.let { if (it > 0) it else 450.0 }

        val totalMonthly = snackSum + streamSum + cabSum
        val totalYearly = totalMonthly * 12.0

        // In 5 years at 12% compounding: FV = P * [((1+r)^n - 1) / r] * (1+r)
        val r = 0.12 / 12.0
        val n = 60
        val potential5Yr = totalMonthly * (((1.0 + r).pow(n) - 1.0) / r) * (1.0 + r)

        val items = listOf(
            InvisibleMoneyItem(
                description = "Daily Chai, Snacks & Quick Cafeteria Munchies",
                monthlyEstimate = snackSum,
                yearlyEstimate = snackSum * 12.0,
                countPerMonth = (snackSum / 70.0).toInt().coerceAtLeast(8),
                emoji = "☕",
                potential5YrInvestmentValue = snackSum * (((1.0 + r).pow(n) - 1.0) / r) * (1.0 + r)
            ),
            InvisibleMoneyItem(
                description = "Recurring App & Streaming Subscriptions",
                monthlyEstimate = streamSum,
                yearlyEstimate = streamSum * 12.0,
                countPerMonth = 2,
                emoji = "📱",
                potential5YrInvestmentValue = streamSum * (((1.0 + r).pow(n) - 1.0) / r) * (1.0 + r)
            ),
            InvisibleMoneyItem(
                description = "Short-Distance Cabs & Delivery Surcharges",
                monthlyEstimate = cabSum,
                yearlyEstimate = cabSum * 12.0,
                countPerMonth = 4,
                emoji = "🛵",
                potential5YrInvestmentValue = cabSum * (((1.0 + r).pow(n) - 1.0) / r) * (1.0 + r)
            )
        )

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
        if (totalIncome <= 0) {
            return FamilyHealthScore(
                overallScore = 60,
                label = "Fair",
                budgetScore = 60,
                savingsStrength = 60,
                emergencyPreparedness = 50,
                debtPressureScore = 70,
                goalProgressScore = 50,
                advice = "Enter your household income and expenses to evaluate family resilience.",
                positiveAreas = listOf("Baseline household profile established"),
                improvementAreas = listOf("Log monthly family budget limits")
            )
        }

        // 1. Budget control
        val budgetScore = if (budgetsWithSpent.isNotEmpty()) {
            val nonExceeded = budgetsWithSpent.count { it.spent <= it.limit }
            ((nonExceeded.toDouble() / budgetsWithSpent.size) * 100.0).toInt()
        } else 80

        // 2. Savings strength
        val netSavings = (totalIncome - totalExpenses).coerceAtLeast(0.0)
        val savingsRate = (netSavings / totalIncome) * 100.0
        val savingsStrength = ((savingsRate / 25.0) * 100.0).coerceIn(0.0, 100.0).toInt()

        // 3. Emergency preparedness
        val target = if (emergencyTarget > 0) emergencyTarget else totalExpenses * 6.0
        val emergencyPreparedness = if (target > 0) {
            ((currentEmergencyFund / target) * 100.0).coerceIn(0.0, 100.0).toInt()
        } else 50

        // 4. Debt pressure (assuming estimated EMIs)
        val debtRatio = (totalExpenses / totalIncome) * 100.0
        val debtPressureScore = when {
            debtRatio <= 60.0 -> 90
            debtRatio <= 75.0 -> 75
            debtRatio <= 90.0 -> 55
            else -> 35
        }

        // 5. Goal progress
        val goalProgressScore = if (goals.isNotEmpty()) {
            (goals.map { it.progressPercentage }.average()).toInt().coerceIn(10, 100)
        } else 50

        val overall = (
            budgetScore * 0.25 +
            savingsStrength * 0.25 +
            emergencyPreparedness * 0.25 +
            debtPressureScore * 0.15 +
            goalProgressScore * 0.10
        ).toInt().coerceIn(20, 99)

        val label = when {
            overall >= 80 -> "Resilient & Stable"
            overall >= 65 -> "Good Progress"
            overall >= 50 -> "Fair / Needs Attention"
            else -> "Vulnerable"
        }

        val positives = mutableListOf<String>()
        val improvements = mutableListOf<String>()

        if (savingsRate >= 20.0) positives.add("Strong household savings rate of ${savingsRate.toInt()}%")
        if (budgetScore >= 80) positives.add("Disciplined adherence to category budgets")
        if (emergencyPreparedness >= 50) positives.add("Emergency cushion covers over 3 months of family needs")

        if (emergencyPreparedness < 50) improvements.add("Prioritize building the 6-month family emergency fund")
        if (budgetScore < 70) improvements.add("Some category budgets are exceeded; review grocery & shopping outlays")
        if (savingsRate < 15.0) improvements.add("Family savings rate is below the 20% guideline")

        val advice = if (overall >= 75) {
            "Your family exhibits admirable financial resilience with stable income-to-expense ratios."
        } else {
            "Trimming non-essential household outlays and strengthening the emergency fund will elevate your resilience score."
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
            positiveAreas = positives.ifEmpty { listOf("Steady income recorded across members") },
            improvementAreas = improvements.ifEmpty { listOf("Keep monitoring monthly discretionary allocations") }
        )
    }

    // === FAMILY CHALLENGES ===

    fun getFamilyMoneyChallenges(): List<FamilyMoneyChallenge> {
        return listOf(
            FamilyMoneyChallenge(
                id = "challenge_extra_5000",
                scenarioTitle = "The Unexpected ₹5,000 Surplus",
                contextDescription = "Your family received a ₹5,000 festive bonus / cashback surplus this month. How should this money be allocated?",
                amountToDecide = 5000.0,
                options = listOf(
                    MoneyChallengeOption(
                        id = "save_all",
                        title = "Deposit All in Emergency Fund",
                        emoji = "🛡️",
                        summary = "Add ₹5,000 directly into the family liquid emergency reserve.",
                        advantages = "Strengthens financial resilience immediately; expands safety runway without risk.",
                        limitations = "Provides zero emotional gratification or celebration for family hard work.",
                        whenItMakesSense = "Best when emergency fund is under 3 months of essential expenses.",
                        longTermImpact = "Compounds into immediate peace of mind during unexpected shocks."
                    ),
                    MoneyChallengeOption(
                        id = "invest_all",
                        title = "Invest in Equity Mutual Fund (SIP)",
                        emoji = "📈",
                        summary = "Put the entire ₹5,000 into a diversified index/equity fund.",
                        advantages = "Beats inflation; potential to grow into ₹15,000+ over a 10-year period.",
                        limitations = "Subject to short-term market volatility; not accessible for urgent emergencies.",
                        whenItMakesSense = "Ideal when emergency reserve is already funded and time horizon is >5 years.",
                        longTermImpact = "Maximizes long-term family wealth creation."
                    ),
                    MoneyChallengeOption(
                        id = "split_50_50",
                        title = "Smart Split: 50% Save, 50% Reward",
                        emoji = "⚖️",
                        summary = "Deposit ₹2,500 into savings and enjoy a ₹2,500 family dinner / celebration.",
                        advantages = "Balanced approach: funds the future while rewarding family members for their discipline.",
                        limitations = "Takes slightly longer to reach financial milestones than 100% saving.",
                        whenItMakesSense = "Highly recommended for sustainable long-term financial psychology.",
                        longTermImpact = "Builds healthy relationship with money without burnout."
                    ),
                    MoneyChallengeOption(
                        id = "spend_all",
                        title = "Spend on Home Comforts / Shopping",
                        emoji = "🛍️",
                        summary = "Use the full ₹5,000 for luxury clothes or entertainment.",
                        advantages = "Immediate gratification and fun.",
                        limitations = "Zero wealth accumulation; reinforces lifestyle inflation whenever surplus arrives.",
                        whenItMakesSense = "Only when all emergency, retirement, and goal targets are 100% satisfied.",
                        longTermImpact = "Missed opportunity to compound financial freedom."
                    )
                )
            )
        )
    }
}
