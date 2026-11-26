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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrencyFormatter
import com.example.data.model.FamilyBudgetEntity
import com.example.data.model.FamilyBudgetWithSpent
import com.example.data.model.FamilyExpenseEntity
import com.example.data.model.FamilyGoalEntity
import com.example.data.model.FamilyMemberEntity
import com.example.data.model.FamilyProfile
import com.example.ui.components.CategoryChartColors
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedLight
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Navy900
import com.example.ui.theme.NavyPrimary
import com.example.ui.viewmodel.FamilyDashboardUiState

@Composable
fun FamilyFinanceScreen(
    state: FamilyDashboardUiState,
    onUpdateFamilyProfile: (FamilyProfile) -> Unit,
    onAddMember: (name: String, relation: String, ageGroup: String, income: Double, contrib: Double, resp: String) -> Unit,
    onDeleteMember: (FamilyMemberEntity) -> Unit,
    onAddExpense: (amount: Double, category: String, paidBy: String, member: String, payment: String, essential: Boolean, note: String) -> Unit,
    onDeleteExpense: (FamilyExpenseEntity) -> Unit,
    onSetBudget: (category: String, limit: Double) -> Unit,
    onDeleteBudget: (FamilyBudgetEntity) -> Unit,
    onAddGoal: (name: String, target: Double, current: Double, date: String, monthly: Double, emoji: String) -> Unit,
    onAddMoneyToGoal: (FamilyGoalEntity, Double) -> Unit,
    onDeleteGoal: (FamilyGoalEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Overview & Expenses, 1: Budget & Goals, 2: Resilience & Simulation
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var showAddBudgetDialog by remember { mutableStateOf(false) }
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var contributingGoal by remember { mutableStateOf<FamilyGoalEntity?>(null) }
    var emergencyMonths by remember { mutableStateOf(state.familyProfile.emergencyFundMonths) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        0 -> showAddExpenseDialog = true
                        1 -> showAddBudgetDialog = true
                        2 -> showAddGoalDialog = true
                    }
                },
                containerColor = NavyPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("fab_family_action")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Family Item")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header: Family Profile & Resilience Score
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("family_hero_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(NavyPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FamilyRestroom,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = state.familyProfile.familyName,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${state.members.size} Household Members • ${state.familyProfile.primaryGoal}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldLight
                            ) {
                                Text(
                                    text = "${state.healthScore.overallScore}/100 • ${state.healthScore.label}",
                                    color = EmeraldGreen,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Household 4-Metric Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricPill("Income", CurrencyFormatter.formatINR(state.totalIncome), EmeraldGreen, Modifier.weight(1f))
                            MetricPill("Expenses", CurrencyFormatter.formatINR(state.totalExpenses), AlertRed, Modifier.weight(1f))
                            MetricPill("Available", CurrencyFormatter.formatINR(state.availableBalance), Indigo600, Modifier.weight(1f))
                            MetricPill("Savings", CurrencyFormatter.formatINR(state.familySavings), EmeraldGreen, Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Essential vs Non-Essential Breakdown Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Essential: ${CurrencyFormatter.formatINR(state.essentialExpenses)} (${state.essentialPercentage}%)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = "Discretionary: ${CurrencyFormatter.formatINR(state.nonEssentialExpenses)} (${100 - state.essentialPercentage}%)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        LinearProgressIndicator(
                            progress = { (state.essentialPercentage / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = Indigo600,
                            trackColor = AmberWarning.copy(alpha = 0.4f)
                        )
                    }
                }
            }

            // Tabs: 0: Overview & Expenses, 1: Budgets & Goals, 2: Emergency & Resilience
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Expenses & Members", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Budgets & Goals", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Resilience Test", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                }
            }

            // Tab 0: Family Members & Expenses
            if (selectedTab == 0) {
                // Family Members Section
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Household Members & Contributions",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        TextButton(
                            onClick = { showAddMemberDialog = true },
                            modifier = Modifier.testTag("add_family_member_btn")
                        ) {
                            Text("+ Add Member")
                        }
                    }
                }

                items(state.members, key = { it.id }) { member ->
                    FamilyMemberCard(
                        member = member,
                        onDeleteClick = { onDeleteMember(member) }
                    )
                }

                // Family Expenses Section
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Household Expenses (${state.expenses.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        TextButton(
                            onClick = { showAddExpenseDialog = true },
                            modifier = Modifier.testTag("add_family_expense_btn")
                        ) {
                            Text("+ Log Expense")
                        }
                    }
                }

                if (state.expenses.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("No household expenses recorded yet.", style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(onClick = { showAddExpenseDialog = true }) {
                                    Text("+ Log First Family Expense")
                                }
                            }
                        }
                    }
                } else {
                    items(state.expenses, key = { it.id }) { expense ->
                        FamilyExpenseCard(
                            expense = expense,
                            onDeleteClick = { onDeleteExpense(expense) }
                        )
                    }
                }
            }

            // Tab 1: Budgets & Goals
            if (selectedTab == 1) {
                // Family Budgets
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Household Budgets",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        TextButton(onClick = { showAddBudgetDialog = true }) {
                            Text("+ Set Budget")
                        }
                    }
                }

                items(state.budgetsWithSpent, key = { it.category }) { item ->
                    val usage = item.usagePercentage
                    val isExceeded = item.isExceeded
                    val (badgeColor, badgeBg, label) = when {
                        isExceeded -> Triple(AlertRed, AlertRedLight, "Exceeded")
                        usage >= 80 -> Triple(AmberWarning, AmberLight, "Warning (${usage.toInt()}%)")
                        else -> Triple(EmeraldGreen, EmeraldLight, "On Track (${usage.toInt()}%)")
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = item.category,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${CurrencyFormatter.formatINR(item.spent)} / ${CurrencyFormatter.formatINR(item.limit)}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                }
                                Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                                    Text(
                                        text = label,
                                        color = badgeColor,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (usage / 100f).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                color = badgeColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }

                // Family Goals
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Shared Family Savings Goals",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        TextButton(onClick = { showAddGoalDialog = true }) {
                            Text("+ New Goal")
                        }
                    }
                }

                items(state.goals, key = { it.id }) { goal ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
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
                                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        )
                                    }
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = EmeraldLight) {
                                    Text(
                                        text = "${goal.progressPercentage.toInt()}%",
                                        color = EmeraldGreen,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            LinearProgressIndicator(
                                progress = { (goal.progressPercentage / 100f).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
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
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                )

                                Button(
                                    onClick = { contributingGoal = goal },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                    modifier = Modifier.testTag("family_contribute_goal_${goal.id}")
                                ) {
                                    Text("+ Contribute", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Tab 2: Family Emergency Fund & Resilience Simulation
            if (selectedTab == 2) {
                // Emergency Fund Target Calculator
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("emergency_calc_card"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Security, contentDescription = null, tint = Indigo600)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Family Emergency Fund Target",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            Text(
                                text = "Formula: Essential Monthly Household Expenses × Target Months",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )

                            // Months selector pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(3, 6, 9, 12).forEach { m ->
                                    FilterChip(
                                        selected = emergencyMonths == m,
                                        onClick = {
                                            emergencyMonths = m
                                            val calculatedTarget = state.essentialExpenses * m
                                            onUpdateFamilyProfile(
                                                state.familyProfile.copy(
                                                    emergencyFundMonths = m,
                                                    emergencyFundTarget = calculatedTarget
                                                )
                                            )
                                        },
                                        label = { Text("$m Months") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            val calculatedTarget = state.essentialExpenses * emergencyMonths
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${CurrencyFormatter.formatINR(state.essentialExpenses)} × $emergencyMonths Months",
                                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        )
                                        Text(
                                            text = "Target: ${CurrencyFormatter.formatINR(calculatedTarget)}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Current Reserve: ${CurrencyFormatter.formatINR(state.familyProfile.currentEmergencyFund)}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                        val pct = if (calculatedTarget > 0) ((state.familyProfile.currentEmergencyFund / calculatedTarget) * 100.0).toInt() else 0
                                        Text(
                                            text = "$pct% Funded",
                                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldGreen, fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Note: General planning guideline only, not certified financial advice.",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                    }
                }

                // Family Resilience Simulation
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("family_simulation_card"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Family Resilience Stress Simulation",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Simulation: What happens if primary income stops for 3 months?",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )

                            val primaryIncome = state.members.maxByOrNull { it.monthlyIncome }?.monthlyIncome ?: 30000.0
                            val essential3Months = state.essentialExpenses * 3.0
                            val currentSavings = state.familyProfile.currentEmergencyFund
                            val shortfall = (essential3Months - currentSavings).coerceAtLeast(0.0)
                            val monthsCovered = if (state.essentialExpenses > 0) currentSavings / state.essentialExpenses else 0.0

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (shortfall > 0) AlertRedLight else EmeraldLight,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (shortfall > 0) "⚠️ Potential Buffer Shortfall" else "✓ Family Cushion Holds Firm",
                                        fontWeight = FontWeight.Bold,
                                        color = if (shortfall > 0) AlertRed else EmeraldGreen
                                    )
                                    Text(
                                        text = "• Primary Income Lost: ${CurrencyFormatter.formatINR(primaryIncome * 3)} over 3 months\n" +
                                                "• 3-Month Essential Expenses: ${CurrencyFormatter.formatINR(essential3Months)}\n" +
                                                "• Available Liquid Savings: ${CurrencyFormatter.formatINR(currentSavings)}\n" +
                                                "• Months Covered: ${String.format("%.1f", monthsCovered)} months\n" +
                                                if (shortfall > 0) "• Projected Shortfall: ${CurrencyFormatter.formatINR(shortfall)}" else "• Buffer Surplus: Safe",
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp)
                                    )
                                }
                            }

                            Text(
                                text = "Suggested Planning Action: Strengthening secondary income streams and boosting liquid emergency funds to reach 6 full months prevents household distress during transitions.",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }

    // Dialog: Add Member
    if (showAddMemberDialog) {
        AddMemberDialog(
            onDismiss = { showAddMemberDialog = false },
            onSave = { name, rel, age, inc, contrib, resp ->
                onAddMember(name, rel, age, inc, contrib, resp)
                showAddMemberDialog = false
            }
        )
    }

    // Dialog: Add Family Expense
    if (showAddExpenseDialog) {
        AddFamilyExpenseDialog(
            members = state.members,
            onDismiss = { showAddExpenseDialog = false },
            onSave = { amt, cat, paidBy, member, pay, ess, note ->
                onAddExpense(amt, cat, paidBy, member, pay, ess, note)
                showAddExpenseDialog = false
            }
        )
    }

    // Dialog: Set Family Budget
    if (showAddBudgetDialog) {
        AddFamilyBudgetDialog(
            onDismiss = { showAddBudgetDialog = false },
            onSave = { cat, limit ->
                onSetBudget(cat, limit)
                showAddBudgetDialog = false
            }
        )
    }

    // Dialog: Add Family Goal
    if (showAddGoalDialog) {
        AddFamilyGoalDialog(
            onDismiss = { showAddGoalDialog = false },
            onSave = { name, target, current, date, monthly, emoji ->
                onAddGoal(name, target, current, date, monthly, emoji)
                showAddGoalDialog = false
            }
        )
    }

    // Dialog: Contribute to Goal
    contributingGoal?.let { goal ->
        var amountText by remember { mutableStateOf("5000") }
        AlertDialog(
            onDismissRequest = { contributingGoal = null },
            title = { Text("Contribute to ${goal.name}") },
            text = {
                Column {
                    Text("Target: ${CurrencyFormatter.formatINR(goal.targetAmount)} (Currently: ${CurrencyFormatter.formatINR(goal.currentAmount)})")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                        label = { Text("Contribution (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = amountText.toDoubleOrNull() ?: 1000.0
                        onAddMoneyToGoal(goal, parsed)
                        contributingGoal = null
                    }
                ) {
                    Text("Contribute")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { contributingGoal = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MetricPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.1f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = color))
        }
    }
}

@Composable
private fun FamilyMemberCard(
    member: FamilyMemberEntity,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(Indigo100),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = member.name.take(1),
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary,
                    fontSize = 18.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(member.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(
                    "${member.relationship} • ${member.ageGroup}",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Text(
                    "Income: ${CurrencyFormatter.formatINR(member.monthlyIncome)} | Contrib: ${CurrencyFormatter.formatINR(member.contribution)}",
                    style = MaterialTheme.typography.labelSmall.copy(color = EmeraldGreen, fontWeight = FontWeight.SemiBold)
                )
                Text(
                    "Role: ${member.responsibility}",
                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
            IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertRed.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun FamilyExpenseCard(
    expense: FamilyExpenseEntity,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (expense.isEssential) Indigo100 else AmberLight),
                contentAlignment = Alignment.Center
            ) {
                Text(if (expense.isEssential) "🏠" else "🛍️", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(expense.category, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (expense.isEssential) Indigo50() else AmberLight.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = if (expense.isEssential) "Essential" else "Non-Essential",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (expense.isEssential) Indigo600 else AmberWarning,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    "Paid by ${expense.paidBy} (${expense.paymentMethod})",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                if (expense.note.isNotBlank()) {
                    Text(expense.note, style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyFormatter.formatINR(expense.amount),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AlertRed)
                )
                IconButton(onClick = onDeleteClick, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertRed.copy(alpha = 0.7f), modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun Indigo50() = Color(0xFFEFF6FF)

@Composable
private fun AddMemberDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, relation: String, ageGroup: String, income: Double, contrib: Double, resp: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("Parent / Spouse") }
    var ageGroup by remember { mutableStateOf("Adult (40)") }
    var incomeText by remember { mutableStateOf("25000") }
    var contribText by remember { mutableStateOf("20000") }
    var resp by remember { mutableStateOf("Groceries & Bills") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Family Member", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = relation, onValueChange = { relation = it }, label = { Text("Relationship") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ageGroup, onValueChange = { ageGroup = it }, label = { Text("Age Group") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = incomeText, onValueChange = { incomeText = it.filter { c -> c.isDigit() } }, label = { Text("Monthly Income (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = contribText, onValueChange = { contribText = it.filter { c -> c.isDigit() } }, label = { Text("Monthly Contribution (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = resp, onValueChange = { resp = it }, label = { Text("Primary Responsibility") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val inc = incomeText.toDoubleOrNull() ?: 0.0
                val contrib = contribText.toDoubleOrNull() ?: 0.0
                onSave(name.ifBlank { "Family Member" }, relation, ageGroup, inc, contrib, resp)
            }) { Text("Add Member") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddFamilyExpenseDialog(
    members: List<FamilyMemberEntity>,
    onDismiss: () -> Unit,
    onSave: (amount: Double, category: String, paidBy: String, member: String, payment: String, essential: Boolean, note: String) -> Unit
) {
    val categories = listOf(
        "Housing / Rent", "Groceries", "Electricity & Water", "Education",
        "Healthcare", "Transportation", "Communication", "Insurance",
        "EMI / Loans", "Shopping", "Entertainment", "Family Events & Dining", "Other"
    )
    var amountText by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf(categories[1]) }
    var paidBy by remember { mutableStateOf(members.firstOrNull()?.name ?: "Father (Rajesh)") }
    var isEssential by remember { mutableStateOf(true) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Family Expense", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Category:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Groceries", "Education", "Healthcare", "Rent").forEach { c ->
                        FilterChip(
                            selected = selectedCat == c || (c == "Rent" && selectedCat.startsWith("Housing")),
                            onClick = { selectedCat = if (c == "Rent") "Housing / Rent" else c },
                            label = { Text(c, fontSize = 11.sp) }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Type: ", style = MaterialTheme.typography.bodySmall)
                    FilterChip(
                        selected = isEssential,
                        onClick = { isEssential = true },
                        label = { Text("Essential") }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    FilterChip(
                        selected = !isEssential,
                        onClick = { isEssential = false },
                        label = { Text("Discretionary") }
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note / Store") },
                    placeholder = { Text("e.g. DMart weekly grocery") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amountText.toDoubleOrNull() ?: 500.0
                onSave(amt, selectedCat, paidBy, "Household", "UPI", isEssential, note)
            }) { Text("Save Expense") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddFamilyBudgetDialog(
    onDismiss: () -> Unit,
    onSave: (category: String, limit: Double) -> Unit
) {
    var category by remember { mutableStateOf("Groceries") }
    var limitText by remember { mutableStateOf("8000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Household Budget") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = limitText, onValueChange = { limitText = it.filter { c -> c.isDigit() } }, label = { Text("Monthly Limit (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val limit = limitText.toDoubleOrNull() ?: 5000.0
                onSave(category, limit)
            }) { Text("Set Budget") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddFamilyGoalDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, target: Double, current: Double, date: String, monthly: Double, emoji: String) -> Unit
) {
    var name by remember { mutableStateOf("Children's Higher Education") }
    var targetText by remember { mutableStateOf("500000") }
    var currentText by remember { mutableStateOf("200000") }
    var dateText by remember { mutableStateOf("May 2028") }
    var monthlyText by remember { mutableStateOf("5000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Shared Family Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Goal Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = targetText, onValueChange = { targetText = it.filter { c -> c.isDigit() } }, label = { Text("Target Amount (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = currentText, onValueChange = { currentText = it.filter { c -> c.isDigit() } }, label = { Text("Current Saved (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text("Target Date") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = monthlyText, onValueChange = { monthlyText = it.filter { c -> c.isDigit() } }, label = { Text("Target Monthly Contribution (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val target = targetText.toDoubleOrNull() ?: 100000.0
                val current = currentText.toDoubleOrNull() ?: 0.0
                val monthly = monthlyText.toDoubleOrNull() ?: 2000.0
                onSave(name, target, current, dateText, monthly, "🎓")
            }) { Text("Create Goal") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
