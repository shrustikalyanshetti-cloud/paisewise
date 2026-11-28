package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FamilyRestroom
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrencyFormatter
import com.example.data.model.FamilyBudgetEntity
import com.example.data.model.FamilyExpenseEntity
import com.example.data.model.FamilyGoalEntity
import com.example.data.model.FamilyMemberEntity
import com.example.data.model.FamilyProfile
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedLight
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo600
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
    var selectedTab by remember { mutableStateOf(0) } // 0: Expenses & Members, 1: Budgets & Goals, 2: Resilience Test
    var showCreateOrEditFamilyDialog by remember { mutableStateOf(false) }
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var showAddBudgetDialog by remember { mutableStateOf(false) }
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var contributingGoal by remember { mutableStateOf<FamilyGoalEntity?>(null) }
    var emergencyMonths by remember(state.familyProfile.emergencyFundMonths) {
        mutableStateOf(state.familyProfile.emergencyFundMonths)
    }

    val hasAnyFamilyData = state.familyProfile.isCreated ||
        state.members.isNotEmpty() ||
        state.expenses.isNotEmpty() ||
        state.budgets.isNotEmpty() ||
        state.goals.isNotEmpty()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (!hasAnyFamilyData) {
                        showCreateOrEditFamilyDialog = true
                    } else {
                        when (selectedTab) {
                            0 -> showAddExpenseDialog = true
                            1 -> showAddBudgetDialog = true
                            2 -> showAddGoalDialog = true
                        }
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
            if (!hasAnyFamilyData) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("family_empty_setup_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(NavyPrimary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FamilyRestroom,
                                    contentDescription = null,
                                    tint = NavyPrimary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Text(
                                text = "My Family",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "Family setup not completed",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "Create your household space to track family income, shared expenses, category budgets, emergency reserves, and collective savings goals.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = { showCreateOrEditFamilyDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("create_family_btn"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                            ) {
                                Text("Create Family Space", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { showAddMemberDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("add_first_member_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("+ Add First Household Member")
                            }
                        }
                    }
                }
            } else {
                // Header: Family Profile & Resilience Score
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("family_hero_card"),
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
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
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = state.familyProfile.familyName.ifBlank { "My Family" },
                                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                            )
                                            IconButton(
                                                onClick = { showCreateOrEditFamilyDialog = true },
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .testTag("edit_family_profile_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = "Edit Family Profile",
                                                    modifier = Modifier.size(16.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                        val goalSuffix = if (state.familyProfile.primaryGoal.isNotBlank()) {
                                            " • ${state.familyProfile.primaryGoal}"
                                        } else {
                                            ""
                                        }
                                        Text(
                                            text = "${state.members.size} Household Members$goalSuffix",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }
                                }

                                val (scoreBg, scoreFg, scoreText) = when {
                                    !state.healthScore.hasEnoughData -> Triple(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                        "Not Enough Data"
                                    )
                                    state.healthScore.overallScore >= 65 -> Triple(
                                        EmeraldLight,
                                        EmeraldGreen,
                                        "${state.healthScore.overallScore}/100 • ${state.healthScore.label}"
                                    )
                                    state.healthScore.overallScore >= 50 -> Triple(
                                        AmberLight,
                                        AmberWarning,
                                        "${state.healthScore.overallScore}/100 • ${state.healthScore.label}"
                                    )
                                    else -> Triple(
                                        AlertRedLight,
                                        AlertRed,
                                        "${state.healthScore.overallScore}/100 • ${state.healthScore.label}"
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = scoreBg
                                ) {
                                    Text(
                                        text = scoreText,
                                        color = scoreFg,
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

                            if (state.totalExpenses > 0.0) {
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
                            } else {
                                Text(
                                    text = "Log household expenses to see essential vs. discretionary breakdown.",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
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

                    if (state.members.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "No household members added yet.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(onClick = { showAddMemberDialog = true }) {
                                        Text("+ Add Household Member")
                                    }
                                }
                            }
                        }
                    } else {
                        items(state.members, key = { it.id }) { member ->
                            FamilyMemberCard(
                                member = member,
                                onDeleteClick = { onDeleteMember(member) }
                            )
                        }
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
                                    Text(
                                        "No household expenses recorded yet.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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

                    if (state.budgetsWithSpent.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "No household budgets set yet.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(onClick = { showAddBudgetDialog = true }) {
                                        Text("+ Set First Budget")
                                    }
                                }
                            }
                        }
                    } else {
                        items(state.budgetsWithSpent, key = { it.category }) { item ->
                            val budgetEntity = state.budgets.find { it.category == item.category }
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
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.category,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = "${CurrencyFormatter.formatINR(item.spent)} / ${CurrencyFormatter.formatINR(item.limit)}",
                                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                                                Text(
                                                    text = label,
                                                    color = badgeColor,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            if (budgetEntity != null) {
                                                IconButton(
                                                    onClick = { onDeleteBudget(budgetEntity) },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Delete,
                                                        contentDescription = "Delete Budget",
                                                        tint = AlertRed.copy(alpha = 0.7f),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { (usage / 100f).toFloat().coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape),
                                        color = badgeColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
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

                    if (state.goals.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "No shared family goals yet.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(onClick = { showAddGoalDialog = true }) {
                                        Text("+ Create Family Goal")
                                    }
                                }
                            }
                        }
                    } else {
                        items(state.goals, key = { it.id }) { goal ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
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
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(goal.iconEmoji, fontSize = 22.sp)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = goal.name,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                                )
                                                if (goal.targetDate.isNotBlank()) {
                                                    Text(
                                                        text = "Target Date: ${goal.targetDate}",
                                                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    )
                                                }
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(shape = RoundedCornerShape(8.dp), color = EmeraldLight) {
                                                Text(
                                                    text = "${goal.progressPercentage.toInt()}%",
                                                    color = EmeraldGreen,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { onDeleteGoal(goal) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Delete Goal",
                                                    tint = AlertRed.copy(alpha = 0.7f),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    LinearProgressIndicator(
                                        progress = { (goal.progressPercentage / 100f).toFloat().coerceIn(0f, 1f) },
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
                }

                // Tab 2: Family Emergency Fund & Resilience Simulation
                if (selectedTab == 2) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("emergency_calc_card"),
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
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Security, contentDescription = null, tint = Indigo600)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Family Emergency Fund Target",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                    TextButton(onClick = { showCreateOrEditFamilyDialog = true }) {
                                        Text("Edit Reserve")
                                    }
                                }

                                Text(
                                    text = "Formula: Essential Monthly Household Expenses × Target Months",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )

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
                                            label = { Text("$m Mo") },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                val calculatedTarget = if (state.essentialExpenses > 0.0) {
                                    state.essentialExpenses * emergencyMonths
                                } else {
                                    state.familyProfile.emergencyFundTarget
                                }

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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (state.essentialExpenses > 0.0) {
                                                    "${CurrencyFormatter.formatINR(state.essentialExpenses)} × $emergencyMonths Months"
                                                } else {
                                                    "Log essential family expenses to compute target"
                                                },
                                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            )
                                            Text(
                                                text = if (calculatedTarget > 0.0) {
                                                    "Target: ${CurrencyFormatter.formatINR(calculatedTarget)}"
                                                } else {
                                                    "Target: Not Calculated"
                                                },
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            )
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "Reserve: ${CurrencyFormatter.formatINR(state.familyProfile.currentEmergencyFund)}",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                            val pct = if (calculatedTarget > 0.0) {
                                                ((state.familyProfile.currentEmergencyFund / calculatedTarget) * 100.0).toInt()
                                            } else {
                                                0
                                            }
                                            Text(
                                                text = if (calculatedTarget > 0.0) "$pct% Funded" else "Add Expenses",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (calculatedTarget > 0.0) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontWeight = FontWeight.Bold
                                                )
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("family_simulation_card"),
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

                                val hasSimData = state.essentialExpenses > 0.0 ||
                                    state.members.any { it.monthlyIncome > 0.0 } ||
                                    state.familyProfile.currentEmergencyFund > 0.0

                                if (!hasSimData) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Not enough data yet. Add household members with income, essential expenses, or an emergency reserve to run this simulation.",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                } else {
                                    val primaryIncome = state.members.maxByOrNull { it.monthlyIncome }?.monthlyIncome ?: 0.0
                                    val essential3Months = state.essentialExpenses * 3.0
                                    val currentSavings = state.familyProfile.currentEmergencyFund
                                    val shortfall = (essential3Months - currentSavings).coerceAtLeast(0.0)
                                    val monthsCovered = if (state.essentialExpenses > 0.0) {
                                        currentSavings / state.essentialExpenses
                                    } else {
                                        0.0
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (shortfall > 0) AlertRedLight else EmeraldLight,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = if (shortfall > 0) "⚠️ Potential Buffer Shortfall" else "✓ Family Cushion Holds Firm",
                                                fontWeight = FontWeight.Bold,
                                                color = if (shortfall > 0) AlertRed else EmeraldGreen
                                            )
                                            val monthsLine = if (state.essentialExpenses > 0.0) {
                                                "• Months Covered: ${String.format("%.1f", monthsCovered)} months\n"
                                            } else {
                                                "• Months Covered: Log essential expenses to estimate\n"
                                            }
                                            Text(
                                                text = "• Primary Income Impact: ${CurrencyFormatter.formatINR(primaryIncome * 3)} over 3 months\n" +
                                                    "• 3-Month Essential Expenses: ${CurrencyFormatter.formatINR(essential3Months)}\n" +
                                                    "• Available Emergency Reserve: ${CurrencyFormatter.formatINR(currentSavings)}\n" +
                                                    monthsLine +
                                                    if (shortfall > 0) "• Projected Shortfall: ${CurrencyFormatter.formatINR(shortfall)}" else "• Buffer Surplus: Covered",
                                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "Suggested Planning Action: Strengthening secondary income streams and building liquid emergency funds toward 6 months prevents household distress during transitions.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }

    // Dialog: Create / Edit Family Profile
    if (showCreateOrEditFamilyDialog) {
        CreateOrEditFamilyDialog(
            initialProfile = state.familyProfile,
            onDismiss = { showCreateOrEditFamilyDialog = false },
            onSave = { updated ->
                onUpdateFamilyProfile(updated)
                showCreateOrEditFamilyDialog = false
            }
        )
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
        var amountText by remember { mutableStateOf("") }
        val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
        AlertDialog(
            onDismissRequest = { contributingGoal = null },
            title = { Text("Contribute to ${goal.name}") },
            text = {
                Column {
                    Text("Target: ${CurrencyFormatter.formatINR(goal.targetAmount)} (Currently: ${CurrencyFormatter.formatINR(goal.currentAmount)})")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Contribution (₹)") },
                        placeholder = { Text("e.g. 2000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = parsedAmount > 0.0,
                    onClick = {
                        onAddMoneyToGoal(goal, parsedAmount)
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Indigo100),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = member.name.take(1).ifBlank { "M" }.uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary,
                    fontSize = 18.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(member.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                val details = listOf(member.relationship, member.ageGroup).filter { it.isNotBlank() }.joinToString(" • ")
                if (details.isNotBlank()) {
                    Text(
                        details,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
                Text(
                    "Income: ${CurrencyFormatter.formatINR(member.monthlyIncome)} | Contrib: ${CurrencyFormatter.formatINR(member.contribution)}",
                    style = MaterialTheme.typography.labelSmall.copy(color = EmeraldGreen, fontWeight = FontWeight.SemiBold)
                )
                if (member.responsibility.isNotBlank()) {
                    Text(
                        "Role: ${member.responsibility}",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
private fun CreateOrEditFamilyDialog(
    initialProfile: FamilyProfile,
    onDismiss: () -> Unit,
    onSave: (FamilyProfile) -> Unit
) {
    var familyName by remember { mutableStateOf(initialProfile.familyName) }
    var primaryGoal by remember { mutableStateOf(initialProfile.primaryGoal) }
    var reserveText by remember {
        mutableStateOf(
            if (initialProfile.currentEmergencyFund > 0.0) initialProfile.currentEmergencyFund.toInt().toString() else ""
        )
    }
    var targetMonths by remember { mutableStateOf(initialProfile.emergencyFundMonths.coerceIn(3, 12)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialProfile.isCreated) "Edit Family Profile" else "Create Family Space",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = familyName,
                    onValueChange = { familyName = it },
                    label = { Text("Family Name *") },
                    placeholder = { Text("e.g. Kalyanshetti Family") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_family_name_input")
                )
                OutlinedTextField(
                    value = primaryGoal,
                    onValueChange = { primaryGoal = it },
                    label = { Text("Primary Family Goal (Optional)") },
                    placeholder = { Text("e.g. Emergency reserve & education") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reserveText,
                    onValueChange = { reserveText = it.filter { c -> c.isDigit() } },
                    label = { Text("Current Emergency Reserve (₹)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Target Emergency Coverage:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(3, 6, 9, 12).forEach { m ->
                        FilterChip(
                            selected = targetMonths == m,
                            onClick = { targetMonths = m },
                            label = { Text("${m}m", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = familyName.trim().isNotEmpty(),
                onClick = {
                    val reserve = reserveText.toDoubleOrNull() ?: 0.0
                    onSave(
                        initialProfile.copy(
                            familyName = familyName.trim(),
                            primaryGoal = primaryGoal.trim(),
                            currentEmergencyFund = reserve,
                            emergencyFundMonths = targetMonths,
                            isCreated = true
                        )
                    )
                },
                modifier = Modifier.testTag("dialog_save_family_btn")
            ) {
                Text("Save Family")
            }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddMemberDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, relation: String, ageGroup: String, income: Double, contrib: Double, resp: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("") }
    var ageGroup by remember { mutableStateOf("") }
    var incomeText by remember { mutableStateOf("") }
    var contribText by remember { mutableStateOf("") }
    var resp by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Family Member", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Member Name *") },
                    placeholder = { Text("e.g. Aarav") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = relation,
                    onValueChange = { relation = it },
                    label = { Text("Relationship") },
                    placeholder = { Text("e.g. Spouse, Parent, Child") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ageGroup,
                    onValueChange = { ageGroup = it },
                    label = { Text("Age Group") },
                    placeholder = { Text("e.g. Adult, Student, Senior") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = incomeText,
                    onValueChange = { incomeText = it.filter { c -> c.isDigit() } },
                    label = { Text("Monthly Income (₹)") },
                    placeholder = { Text("0 if non-earning") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contribText,
                    onValueChange = { contribText = it.filter { c -> c.isDigit() } },
                    label = { Text("Monthly Household Contribution (₹)") },
                    placeholder = { Text("0 if none") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = resp,
                    onValueChange = { resp = it },
                    label = { Text("Primary Responsibility (Optional)") },
                    placeholder = { Text("e.g. Groceries, Utilities, Study") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = name.trim().isNotEmpty(),
                onClick = {
                    val inc = incomeText.toDoubleOrNull() ?: 0.0
                    val contrib = contribText.toDoubleOrNull() ?: 0.0
                    onSave(
                        name.trim(),
                        relation.trim().ifBlank { "Member" },
                        ageGroup.trim().ifBlank { "Adult" },
                        inc,
                        contrib,
                        resp.trim()
                    )
                }
            ) { Text("Add Member") }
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
        "Groceries", "Housing / Rent", "Electricity & Water", "Education",
        "Healthcare", "Transportation", "Communication", "Insurance",
        "EMI / Loans", "Shopping", "Entertainment", "Family Events & Dining", "Other"
    )
    val payers = remember(members) {
        members.map { it.name }.filter { it.isNotBlank() }.ifEmpty { listOf("Self") }
    }
    val paymentMethods = listOf("UPI", "Card", "Cash", "Bank Transfer")

    var amountText by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf(categories.first()) }
    var paidBy by remember { mutableStateOf(payers.first()) }
    var selectedPayment by remember { mutableStateOf(paymentMethods.first()) }
    var isEssential by remember { mutableStateOf(true) }
    var note by remember { mutableStateOf("") }

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Family Expense", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount (₹) *") },
                    placeholder = { Text("e.g. 850") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Category:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { c ->
                        FilterChip(
                            selected = selectedCat == c,
                            onClick = { selectedCat = c },
                            label = { Text(c, fontSize = 11.sp) }
                        )
                    }
                }

                Text("Paid By:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    payers.forEach { person ->
                        FilterChip(
                            selected = paidBy == person,
                            onClick = { paidBy = person },
                            label = { Text(person, fontSize = 11.sp) }
                        )
                    }
                }

                Text("Payment Method:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    paymentMethods.forEach { pm ->
                        FilterChip(
                            selected = selectedPayment == pm,
                            onClick = { selectedPayment = pm },
                            label = { Text(pm, fontSize = 11.sp) }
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
                    label = { Text("Note / Store (Optional)") },
                    placeholder = { Text("e.g. Weekly groceries") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = parsedAmount > 0.0,
                onClick = {
                    onSave(parsedAmount, selectedCat, paidBy, "Household", selectedPayment, isEssential, note.trim())
                }
            ) { Text("Save Expense") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddFamilyBudgetDialog(
    onDismiss: () -> Unit,
    onSave: (category: String, limit: Double) -> Unit
) {
    val suggestions = listOf("Groceries", "Housing / Rent", "Electricity & Water", "Education", "Healthcare", "Transportation")
    var category by remember { mutableStateOf("") }
    var limitText by remember { mutableStateOf("") }
    val parsedLimit = limitText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Household Budget", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Quick Pick:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    suggestions.forEach { s ->
                        FilterChip(
                            selected = category == s,
                            onClick = { category = s },
                            label = { Text(s, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category Name *") },
                    placeholder = { Text("e.g. Groceries") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it.filter { c -> c.isDigit() } },
                    label = { Text("Monthly Limit (₹) *") },
                    placeholder = { Text("e.g. 6000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = category.trim().isNotEmpty() && parsedLimit > 0.0,
                onClick = {
                    onSave(category.trim(), parsedLimit)
                }
            ) { Text("Set Budget") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddFamilyGoalDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, target: Double, current: Double, date: String, monthly: Double, emoji: String) -> Unit
) {
    val emojis = listOf("🎯", "🛡️", "🎓", "🏠", "🚗", "✈️")
    var name by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }
    var currentText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }
    var monthlyText by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf(emojis.first()) }

    val parsedTarget = targetText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Shared Family Goal", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    emojis.forEach { emoji ->
                        FilterChip(
                            selected = selectedEmoji == emoji,
                            onClick = { selectedEmoji = emoji },
                            label = { Text(emoji) }
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Goal Name *") },
                    placeholder = { Text("e.g. Family Emergency Reserve") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter { c -> c.isDigit() } },
                    label = { Text("Target Amount (₹) *") },
                    placeholder = { Text("e.g. 200000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = currentText,
                    onValueChange = { currentText = it.filter { c -> c.isDigit() } },
                    label = { Text("Current Saved (₹)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Target Date (Optional)") },
                    placeholder = { Text("e.g. Dec 2027") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = monthlyText,
                    onValueChange = { monthlyText = it.filter { c -> c.isDigit() } },
                    label = { Text("Planned Monthly Contribution (₹)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = name.trim().isNotEmpty() && parsedTarget > 0.0,
                onClick = {
                    val current = currentText.toDoubleOrNull() ?: 0.0
                    val monthly = monthlyText.toDoubleOrNull() ?: 0.0
                    onSave(name.trim(), parsedTarget, current, dateText.trim(), monthly, selectedEmoji)
                }
            ) { Text("Create Goal") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
