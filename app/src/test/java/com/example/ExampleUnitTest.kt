package com.example

import com.example.data.model.BudgetWithSpent
import com.example.data.model.Category
import com.example.data.model.CurrencyFormatter
import com.example.data.repository.FinanceCalculators
import org.junit.Assert.assertEquals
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
    }

    @Test
    fun testFinancialHealthScore() {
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
        assertTrue("Health score should be between 50 and 100", score.overallScore in 50..100)
        assertTrue("Health label should be Good or Excellent", score.label in listOf("Good", "Excellent"))
    }

    @Test
    fun testCurrencyFormatter() {
        val formatted = CurrencyFormatter.formatINR(25000.0)
        assertTrue(formatted.contains("₹"))
        assertTrue(formatted.contains("25,000"))
    }
}
