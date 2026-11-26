package com.example

import com.example.data.model.CurrencyFormatter
import com.example.data.repository.FinanceCalculators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleRobolectricTest {

    @Test
    fun testAppNameConvention() {
        val appName = "PaisaWise"
        assertEquals("PaisaWise", appName)
    }

    @Test
    fun testSafeToSpendLogic() {
        val safe = FinanceCalculators.calculateSafeToSpend(20000.0, 10000.0, 10)
        assertEquals(1000.0, safe, 0.01)
    }

    @Test
    fun testInrCurrencyFormat() {
        val formatted = CurrencyFormatter.formatINR(5000.0)
        assertTrue(formatted.contains("₹"))
        assertTrue(formatted.contains("5,000"))
    }
}
