package com.example

import com.example.data.model.BudgetWithSpent
import com.example.data.model.Category
import com.example.data.model.CurrencyFormatter
import com.example.data.model.StressScenario
import com.example.data.model.UserProfile
import com.example.data.repository.FinanceCalculators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun test50_30_20Calculation() {
        val income = 25000.0
        val guideline = FinanceCalculators.calculate50_30_20(income)
        assertEquals(12500.0, guideline.needs, 0.01)
        assertEquals(7500.0, guideline.wants, 0.01)
        assertEquals(5000.0, guideline.savings, 0.01)
    }

    @Test
    fun testSafeToSpendCalculation() {
        val totalBudget = 15000.0
        val totalExpenses = 9000.0
        val daysRemaining = 15
        val safeDaily = FinanceCalculators.calculateSafeToSpend(totalBudget, totalExpenses, daysRemaining)
        assertEquals(400.0, safeDaily, 0.01)
        assertEquals(0.0, FinanceCalculators.calculateSafeToSpend(0.0, 500.0, 10), 0.01)
    }

    @Test
    fun testFinancialHealthScoreWithRealData() {
        val budgets = listOf(
            BudgetWithSpent(Category.FOOD, 4000.0, 3200.0),
            BudgetWithSpent(Category.TRANSPORT, 2000.0, 1500.0),
            BudgetWithSpent(Category.EDUCATION, 3000.0, 2500.0)
        )
        val score = FinanceCalculators.calculateFinancialHealthScore(
            income = 25000.0,
            expenses = 12600.0,
            budgetsWithSpent = budgets,
            emergencySaved = 12000.0
        )
        assertTrue(score.hasEnoughData)
        assertTrue("Health score should be between 50 and 100", score.overallScore in 50..100)
        assertTrue("Health label should be Good or Excellent", score.label in listOf("Good", "Excellent"))
    }

    @Test
    fun testZeroDataReturnsInsufficientDataStates() {
        val personalScore = FinanceCalculators.calculateFinancialHealthScore(
            income = 0.0,
            expenses = 0.0,
            budgetsWithSpent = emptyList(),
            emergencySaved = 0.0
        )
        assertFalse(personalScore.hasEnoughData)
        assertEquals(0, personalScore.overallScore)
        assertEquals("Not Enough Data", personalScore.label)

        val future = FinanceCalculators.calculateFutureProjection()
        assertFalse(future.hasEnoughData)
        assertTrue(future.pathPoints.isEmpty())

        val stress = FinanceCalculators.calculateEmergencyStressTest(0.0, 0.0, StressScenario.SALARY_DELAY_1M)
        assertFalse(stress.hasEnoughData)

        val domino = FinanceCalculators.getDominoScenarios(0.0, 0.0, 0.0, 0)
        assertTrue(domino.isEmpty())

        val blindSpots = FinanceCalculators.detectBlindSpots(
            userProfile = UserProfile(),
            transactions = emptyList(),
            budgetsWithSpent = emptyList(),
            goals = emptyList()
        )
        assertTrue(blindSpots.isEmpty())

        val familyScore = FinanceCalculators.calculateFamilyHealthScore(
            totalIncome = 0.0,
            totalExpenses = 0.0,
            budgetsWithSpent = emptyList(),
            emergencyTarget = 0.0,
            currentEmergencyFund = 0.0,
            goals = emptyList()
        )
        assertFalse(familyScore.hasEnoughData)
        assertEquals(0, familyScore.overallScore)
    }

    @Test
    fun testCurrencyFormatter() {
        val formatted = CurrencyFormatter.formatINR(25000.0)
        assertTrue(formatted.contains("₹"))
        assertTrue(formatted.contains("25,000"))
    }
}
