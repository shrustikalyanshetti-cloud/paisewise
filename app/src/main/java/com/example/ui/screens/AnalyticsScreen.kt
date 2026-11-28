package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Category
import com.example.data.model.CurrencyFormatter
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.ui.components.CategoryChartColors
import com.example.ui.components.ExpenseDonutChart
import com.example.ui.components.IncomeExpenseBarChart
import com.example.ui.theme.AlertRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.Indigo600
import java.util.Calendar

@Composable
fun AnalyticsScreen(
    transactions: List<TransactionEntity>,
    monthlyIncome: Double,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val expenseTransactions = remember(transactions) {
        transactions.filter { it.type.equals(TransactionType.EXPENSE.name, ignoreCase = true) }
    }
    val incomeTransactions = remember(transactions) {
        transactions.filter { it.type.equals(TransactionType.INCOME.name, ignoreCase = true) }
    }

    val totalIncome = remember(incomeTransactions, monthlyIncome) {
        val sum = incomeTransactions.sumOf { it.amount }
        if (sum > 0.0) sum else monthlyIncome
    }
    val totalExpense = remember(expenseTransactions) {
        expenseTransactions.sumOf { it.amount }
    }
    val netSavings = (totalIncome - totalExpense).coerceAtLeast(0.0)
    val savingsRate = if (totalIncome > 0.0) ((netSavings / totalIncome) * 100.0).toInt() else 0

    val categorySpendingMap = remember(expenseTransactions) {
        expenseTransactions
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
    }

    val sortedCategories = remember(categorySpendingMap) {
        categorySpendingMap.entries.sortedByDescending { it.value }
    }

    // Real current month vs previous calendar month comparison from actual transactions
    val prevMonthExpenses = remember(expenseTransactions) {
        val prevCal = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }
        val prevMonth = prevCal.get(Calendar.MONTH)
        val prevYear = prevCal.get(Calendar.YEAR)
        expenseTransactions.filter { tx ->
            val c = Calendar.getInstance().apply { timeInMillis = tx.date }
            c.get(Calendar.MONTH) == prevMonth && c.get(Calendar.YEAR) == prevYear
        }.sumOf { it.amount }
    }

    val currentMonthExpenses = remember(expenseTransactions) {
        val nowCal = Calendar.getInstance()
        val curMonth = nowCal.get(Calendar.MONTH)
        val curYear = nowCal.get(Calendar.YEAR)
        expenseTransactions.filter { tx ->
            val c = Calendar.getInstance().apply { timeInMillis = tx.date }
            c.get(Calendar.MONTH) == curMonth && c.get(Calendar.YEAR) == curYear
        }.sumOf { it.amount }
    }

    val expenseDifference = currentMonthExpenses - prevMonthExpenses
    val pctChange = if (prevMonthExpenses > 0.0) ((expenseDifference / prevMonthExpenses) * 100.0).toInt() else 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Column {
            Text(
                text = "Financial Analytics",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Visual spending distribution and monthly comparison trends",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        if (transactions.isEmpty() && totalIncome <= 0.0) {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("analytics_empty_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("📈", fontSize = 36.sp)
                    Text(
                        text = "Not enough data yet.",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Add your income and expense transactions to generate spending charts, category breakdowns, and monthly trends.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
            return
        }

        // Monthly Comparison Summary Banner
        Card(
            modifier = Modifier.fillMaxWidth().testTag("monthly_comparison_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "This Month vs Previous Month",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (prevMonthExpenses > 0.0) {
                            "${CurrencyFormatter.formatINR(currentMonthExpenses)} vs ${CurrencyFormatter.formatINR(prevMonthExpenses)}"
                        } else {
                            "${CurrencyFormatter.formatINR(currentMonthExpenses)} this month"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                if (prevMonthExpenses > 0.0) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (pctChange <= 0) EmeraldLight else AlertRed.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = if (pctChange <= 0) "↓ ${-pctChange}% Lower" else "↑ +$pctChange% Higher",
                            color = if (pctChange <= 0) EmeraldGreen else AlertRed,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "No prev. month data",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Expense Distribution Donut Chart
        Card(
            modifier = Modifier.fillMaxWidth().testTag("donut_chart_card"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Text(
                    text = "Expense Distribution",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Proportion of total expenditure by category",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                ExpenseDonutChart(categorySpending = categorySpendingMap)
            }
        }

        // Income vs Expenses Comparison Bar Chart
        IncomeExpenseBarChart(
            income = totalIncome,
            expenses = totalExpense
        )

        // Ranked Category Spending Table/List
        Card(
            modifier = Modifier.fillMaxWidth().testTag("ranked_categories_card"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Highest Spending Categories",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                if (sortedCategories.isEmpty()) {
                    Text(
                        text = "No expense categories recorded yet.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                } else {
                    sortedCategories.forEachIndexed { index, entry ->
                        val cat = Category.fromString(entry.key)
                        val fraction = if (totalExpense > 0) (entry.value / totalExpense).toFloat() else 0f
                        val color = CategoryChartColors[index % CategoryChartColors.size]

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "#${index + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(cat.iconEmoji, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = entry.key,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                }

                                Text(
                                    text = "${CurrencyFormatter.formatINR(entry.value)} (${(fraction * 100).toInt()}%)",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = color,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Savings Trend Summary Card
        Card(
            modifier = Modifier.fillMaxWidth().testTag("savings_trend_card"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Text(
                    text = "Savings Trend & Habit Health",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Net Saved",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = CurrencyFormatter.formatINR(netSavings),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreen
                            )
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Savings Ratio",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = if (totalIncome > 0.0) "$savingsRate%" else "--",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Indigo600
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when {
                        totalIncome <= 0.0 -> "Add your monthly income to measure your savings ratio."
                        savingsRate >= 20 -> "🎯 Target met! You have preserved at least 20% of your income."
                        else -> "💡 Aim to save at least 20% (${CurrencyFormatter.formatINR(totalIncome * 0.2)}) next month."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
