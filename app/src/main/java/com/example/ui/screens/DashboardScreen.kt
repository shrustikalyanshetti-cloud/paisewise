package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrencyFormatter
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.ui.components.AddEditTransactionDialog
import com.example.ui.components.AddMoneyToGoalDialog
import com.example.ui.components.FinancialHealthScoreCard
import com.example.ui.components.FinancialMetricCard
import com.example.ui.components.SafeToSpendCard
import com.example.ui.components.SmartInsightCard
import com.example.ui.components.TransactionRowItem
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedLight
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.Indigo600
import com.example.ui.theme.NavyPrimary
import com.example.ui.viewmodel.DashboardUiState
import java.util.Calendar

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    profile: UserProfile,
    onNavigateToTransactions: () -> Unit,
    onNavigateToBudgets: () -> Unit,
    onNavigateToGoals: () -> Unit,
    onOpenMonthlyReport: () -> Unit,
    onAddTransaction: (
        amount: Double,
        type: TransactionType,
        category: com.example.data.model.Category,
        desc: String,
        pay: com.example.data.model.PaymentMethod,
        date: Long,
        isEssential: Boolean,
        note: String
    ) -> Unit,
    onAddMoneyToGoal: (SavingsGoalEntity, Double) -> Unit,
    onNavigateToFamilyFinance: () -> Unit = {},
    onNavigateToFutureSimulator: () -> Unit = {},
    onNavigateToBlindSpots: () -> Unit = {},
    onNavigateToStressTest: () -> Unit = {},
    onNavigateToChallenges: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var showAddTxDialog by remember { mutableStateOf(false) }
    var defaultTxType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedGoalForDeposit by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    val greetingTime = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Greeting Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                val firstName = profile.name.split(" ").firstOrNull()?.takeIf { it.isNotBlank() } ?: "there"
                Text(
                    text = "$greetingTime, $firstName 👋",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Here's your financial overview.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            OutlinedButton(
                onClick = onOpenMonthlyReport,
                modifier = Modifier.testTag("dashboard_report_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = "Report",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Report", style = MaterialTheme.typography.labelMedium)
            }
        }

        // Active Alerts Banner if budget exceeded or warning exists
        val topAlert = state.alerts.firstOrNull()
        if (topAlert != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AlertRedLight,
                modifier = Modifier.fillMaxWidth().testTag("spending_alert_banner")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = AlertRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = topAlert.title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = AlertRed
                            )
                        )
                        Text(
                            text = topAlert.message,
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface)
                        )
                    }
                }
            }
        }

        // 4 Financial Summary Cards Grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FinancialMetricCard(
                    title = "Total Income",
                    amount = state.totalIncome,
                    iconEmoji = "💼",
                    indicatorColor = EmeraldGreen,
                    modifier = Modifier.weight(1f),
                    subtitle = if (state.totalIncome > 0) "Monthly Total" else "Add income to start"
                )
                FinancialMetricCard(
                    title = "Total Expenses",
                    amount = state.totalExpenses,
                    iconEmoji = "💸",
                    indicatorColor = AlertRed,
                    modifier = Modifier.weight(1f),
                    subtitle = when {
                        state.totalIncome > 0 -> "${((state.totalExpenses / state.totalIncome) * 100).toInt()}% of income"
                        state.totalExpenses > 0 -> "Logged expenses"
                        else -> "No expenses yet"
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FinancialMetricCard(
                    title = "Current Balance",
                    amount = state.currentBalance,
                    iconEmoji = "💳",
                    indicatorColor = Indigo600,
                    modifier = Modifier.weight(1f),
                    subtitle = "Available Funds"
                )
                FinancialMetricCard(
                    title = "Total Savings",
                    amount = state.totalSavings,
                    iconEmoji = "🪙",
                    indicatorColor = EmeraldGreen,
                    modifier = Modifier.weight(1f),
                    subtitle = if (state.totalIncome > 0) "${state.savingsRate.toInt()}% savings rate" else "No income data yet"
                )
            }
        }

        // Quick Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    defaultTxType = TransactionType.EXPENSE
                    showAddTxDialog = true
                },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("quick_add_expense_btn"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Expense")
            }

            FilledTonalButton(
                onClick = {
                    defaultTxType = TransactionType.INCOME
                    showAddTxDialog = true
                },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("quick_add_income_btn"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Income")
            }
        }

        // Signature Card: Safe to Spend Today
        SafeToSpendCard(
            dailySafeAmount = state.safeToSpendToday,
            remainingBudget = state.remainingBudget,
            daysRemaining = state.daysRemaining,
            savingsAmount = state.totalSavings,
            hasBudgetConfigured = state.hasBudgetConfigured,
            onViewBudgetClick = onNavigateToBudgets
        )

        // Financial Health Score Card
        FinancialHealthScoreCard(healthScore = state.healthScore)

        // Financial Intelligence & Family Hub
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Financial Intelligence & Family",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "AI-ML Insights",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                )
            }

            // Two main hero tiles: Family Finance & Future Simulator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_hub_family"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    onClick = onNavigateToFamilyFinance
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("👨‍👩‍👧‍👦", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Family Finance",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Household budget, members & shared goals",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Open Hub →",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_hub_simulator"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    onClick = onNavigateToFutureSimulator
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔮", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Future Simulator",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "5, 10, 20 yr compounding & What-If lab",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Simulate →",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreen
                            )
                        )
                    }
                }
            }

            // Quick Intelligence Pills Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_hub_blindspots"),
                    onClick = onNavigateToBlindSpots
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("🔎", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Blind Spots",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_hub_stress"),
                    onClick = onNavigateToStressTest
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("⚡", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Stress Test",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_hub_challenges"),
                    onClick = onNavigateToChallenges
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("🎲", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Challenges",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Your Money Insights",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            if (state.insights.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Add more information to calculate personalized insights.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                state.insights.take(3).forEach { insight ->
                    SmartInsightCard(insight = insight)
                }
            }
        }

        // Savings Goal Preview Card
        val previewGoal = state.laptopGoal
        if (previewGoal == null) {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("dashboard_goal_empty"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                            text = "No savings goals yet",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Create a target to track your progress.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                    TextButton(onClick = onNavigateToGoals) {
                        Text("+ Create Goal", fontWeight = FontWeight.Bold, color = EmeraldGreen)
                    }
                }
            }
        } else {
            val goal = previewGoal
            Card(
                modifier = Modifier.fillMaxWidth().testTag("dashboard_goal_preview"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(goal.iconEmoji, fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = goal.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Target Date: ${goal.targetDate}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldLight
                        ) {
                            Text(
                                text = "${goal.progressPercentage.toInt()}%",
                                color = EmeraldGreen,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { (goal.progressPercentage / 100f).toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = EmeraldGreen,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${CurrencyFormatter.formatINR(goal.currentAmount)} / ${CurrencyFormatter.formatINR(goal.targetAmount)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                        )

                        TextButton(
                            onClick = { selectedGoalForDeposit = goal },
                            modifier = Modifier.testTag("add_money_to_laptop_btn")
                        ) {
                            Text("+ Add Money", fontWeight = FontWeight.Bold, color = EmeraldGreen)
                        }
                    }
                }
            }
        }

        // Recent Transactions Section
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                TextButton(
                    onClick = onNavigateToTransactions,
                    modifier = Modifier.testTag("view_all_transactions_btn")
                ) {
                    Text("View All")
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (state.recentTransactions.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No transactions yet.", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { showAddTxDialog = true }) {
                            Text("+ Add Transaction")
                        }
                    }
                }
            } else {
                state.recentTransactions.forEach { tx ->
                    TransactionRowItem(
                        transaction = tx,
                        onEditClick = onNavigateToTransactions,
                        onDeleteClick = onNavigateToTransactions
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    // Add Transaction Dialog
    if (showAddTxDialog) {
        AddEditTransactionDialog(
            initialTransaction = null,
            initialType = defaultTxType,
            onDismiss = { showAddTxDialog = false },
            onSave = { amount, type, category, desc, payMethod, date, isEssential, note ->
                onAddTransaction(amount, type, category, desc, payMethod, date, isEssential, note)
                showAddTxDialog = false
            }
        )
    }

    // Add Money Dialog
    selectedGoalForDeposit?.let { goal ->
        AddMoneyToGoalDialog(
            goalName = goal.name,
            onDismiss = { selectedGoalForDeposit = null },
            onAdd = { amount ->
                onAddMoneyToGoal(goal, amount)
                selectedGoalForDeposit = null
            }
        )
    }
}
