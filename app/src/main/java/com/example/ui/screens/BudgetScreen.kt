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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import com.example.data.model.BudgetEntity
import com.example.data.model.BudgetWithSpent
import com.example.data.model.Category
import com.example.data.model.CurrencyFormatter
import com.example.data.repository.FinanceCalculators
import com.example.ui.components.AddEditBudgetDialog
import com.example.ui.components.CategoryBudgetCard
import com.example.ui.theme.AlertRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.Indigo600
import com.example.ui.theme.NavyPrimary

@Composable
fun BudgetScreen(
    budgetsWithSpent: List<BudgetWithSpent>,
    monthlyIncome: Double,
    onSetBudget: (Category, Double) -> Unit,
    onDeleteBudget: (BudgetEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var editingLimit by remember { mutableStateOf<Double?>(null) }
    var deletingCategory by remember { mutableStateOf<Category?>(null) }

    val guideline50_30_20 = remember(monthlyIncome) {
        FinanceCalculators.calculate50_30_20(monthlyIncome)
    }

    val totalBudgetLimit = budgetsWithSpent.sumOf { it.limit }
    val totalBudgetSpent = budgetsWithSpent.sumOf { it.spent }
    val overallUsage = if (totalBudgetLimit > 0) ((totalBudgetSpent / totalBudgetLimit) * 100.0).toInt() else 0

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingCategory = null
                    editingLimit = null
                    showAddDialog = true
                },
                containerColor = NavyPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("fab_add_budget")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Set Budget")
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
            // Overall Monthly Budget Status Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("overall_budget_card"),
                    shape = RoundedCornerShape(18.dp),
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
                            Column {
                                Text(
                                    text = "Monthly Budget Planner",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Active Tracking Across Categories",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when {
                                    totalBudgetLimit <= 0 -> MaterialTheme.colorScheme.surfaceVariant
                                    overallUsage > 100 -> AlertRed.copy(alpha = 0.15f)
                                    else -> EmeraldGreen.copy(alpha = 0.15f)
                                }
                            ) {
                                Text(
                                    text = if (totalBudgetLimit > 0) "$overallUsage% Used" else "No Limits Set",
                                    color = when {
                                        totalBudgetLimit <= 0 -> MaterialTheme.colorScheme.onSurfaceVariant
                                        overallUsage > 100 -> AlertRed
                                        else -> EmeraldGreen
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Spent: ${CurrencyFormatter.formatINR(totalBudgetSpent)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Limit: ${CurrencyFormatter.formatINR(totalBudgetLimit)}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { (overallUsage / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape),
                            color = if (overallUsage > 100) AlertRed else Indigo600,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }

            // Suggested Budget (50/30/20 Rule) Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("guideline_50_30_20_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Suggested Budget (50/30/20 Guideline)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        if (monthlyIncome > 0.0) {
                            Text(
                                text = "Based on your income of ${CurrencyFormatter.formatINR(monthlyIncome)}, here is the recommended baseline allocation:",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GuidelinePill(
                                    label = "Needs (50%)",
                                    amount = guideline50_30_20.needs,
                                    color = Indigo600,
                                    modifier = Modifier.weight(1f)
                                )
                                GuidelinePill(
                                    label = "Wants (30%)",
                                    amount = guideline50_30_20.wants,
                                    color = Color(0xFFF59E0B),
                                    modifier = Modifier.weight(1f)
                                )
                                GuidelinePill(
                                    label = "Savings (20%)",
                                    amount = guideline50_30_20.savings,
                                    color = EmeraldGreen,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            Text(
                                text = "Add your monthly income in Profile or log an Income transaction to view personalized 50/30/20 guidelines.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            // Category Budgets Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Category Budgets (${budgetsWithSpent.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    TextButton(
                        onClick = {
                            editingCategory = null
                            editingLimit = null
                            showAddDialog = true
                        },
                        modifier = Modifier.testTag("add_budget_btn")
                    ) {
                        Text("+ Add Category")
                    }
                }
            }

            // Category Budgets List
            if (budgetsWithSpent.isEmpty()) {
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
                            Text("No category budgets set yet.", style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = { showAddDialog = true }) {
                                Text("+ Set First Budget")
                            }
                        }
                    }
                }
            } else {
                items(budgetsWithSpent, key = { it.category.name }) { item ->
                    CategoryBudgetCard(
                        budgetWithSpent = item,
                        onEditClick = {
                            editingCategory = item.category
                            editingLimit = item.limit
                            showAddDialog = true
                        },
                        onDeleteClick = {
                            deletingCategory = item.category
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }

    // Add / Edit Dialog
    if (showAddDialog) {
        AddEditBudgetDialog(
            initialCategory = editingCategory,
            initialLimit = editingLimit,
            onDismiss = { showAddDialog = false },
            onSave = { cat, limit ->
                onSetBudget(cat, limit)
                showAddDialog = false
            }
        )
    }

    // Delete Confirmation Dialog
    deletingCategory?.let { cat ->
        AlertDialog(
            onDismissRequest = { deletingCategory = null },
            title = { Text("Delete Budget") },
            text = { Text("Are you sure you want to remove the budget for ${cat.displayName}?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteBudget(BudgetEntity(category = cat.displayName, monthlyLimit = 0.0))
                        deletingCategory = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { deletingCategory = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun GuidelinePill(
    label: String,
    amount: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = CurrencyFormatter.formatINR(amount),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            )
        }
    }
}
