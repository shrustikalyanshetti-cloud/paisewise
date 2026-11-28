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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Category
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.ui.components.AddEditTransactionDialog
import com.example.ui.components.TransactionRowItem
import com.example.ui.theme.AlertRed
import com.example.ui.theme.NavyPrimary

@Composable
fun TransactionsScreen(
    transactions: List<TransactionEntity>,
    searchQuery: String,
    selectedType: TransactionType?,
    selectedCategory: Category?,
    selectedPayment: PaymentMethod?,
    onSearchChange: (String) -> Unit,
    onTypeFilterChange: (TransactionType?) -> Unit,
    onCategoryFilterChange: (Category?) -> Unit,
    onPaymentFilterChange: (PaymentMethod?) -> Unit,
    onClearFilters: () -> Unit,
    onAddTransaction: (Double, TransactionType, Category, String, PaymentMethod, Long, Boolean, String) -> Unit,
    onUpdateTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var deletingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = NavyPrimary,
                contentColor = androidx.compose.ui.graphics.Color.White,
                modifier = Modifier.testTag("fab_add_transaction")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Transaction")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_search_bar"),
                placeholder = { Text("Search by description, category, or amount...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Chips Horizontal Scroll
            val filterScrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(filterScrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Type Chips
                FilterChip(
                    selected = selectedType == null && selectedCategory == null && selectedPayment == null && searchQuery.isEmpty(),
                    onClick = onClearFilters,
                    label = { Text("All") }
                )
                FilterChip(
                    selected = selectedType == TransactionType.EXPENSE,
                    onClick = {
                        onTypeFilterChange(if (selectedType == TransactionType.EXPENSE) null else TransactionType.EXPENSE)
                    },
                    label = { Text("💸 Expenses") }
                )
                FilterChip(
                    selected = selectedType == TransactionType.INCOME,
                    onClick = {
                        onTypeFilterChange(if (selectedType == TransactionType.INCOME) null else TransactionType.INCOME)
                    },
                    label = { Text("💼 Income") }
                )

                // Category chips (Popular)
                listOf(Category.FOOD, Category.TRANSPORT, Category.EDUCATION, Category.SHOPPING, Category.BILLS).forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            onCategoryFilterChange(if (selectedCategory == cat) null else cat)
                        },
                        label = { Text("${cat.iconEmoji} ${cat.displayName}") }
                    )
                }

                // Payment chips
                listOf(PaymentMethod.UPI, PaymentMethod.CASH, PaymentMethod.CARD).forEach { pay ->
                    FilterChip(
                        selected = selectedPayment == pay,
                        onClick = {
                            onPaymentFilterChange(if (selectedPayment == pay) null else pay)
                        },
                        label = { Text("${pay.iconEmoji} ${pay.displayName}") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Results count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${transactions.size} Transactions Found",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                if (selectedType != null || selectedCategory != null || selectedPayment != null || searchQuery.isNotEmpty()) {
                    TextButton(onClick = onClearFilters) {
                        Text("Reset Filters", fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Transaction List
            if (transactions.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val hasActiveFilter = selectedType != null || selectedCategory != null || selectedPayment != null || searchQuery.isNotEmpty()
                            Text("💳", fontSize = 36.sp)
                            Text(
                                text = if (hasActiveFilter) "No matching transactions found" else "No transactions yet",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (hasActiveFilter) {
                                    "Try adjusting your filters or search keywords."
                                } else {
                                    "Log your first income or expense to start tracking your finances."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Button(
                                onClick = { showAddDialog = true },
                                modifier = Modifier.testTag("empty_add_tx_btn")
                            ) {
                                Text("+ Add Transaction")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(transactions, key = { it.id }) { tx ->
                        TransactionRowItem(
                            transaction = tx,
                            onEditClick = { editingTransaction = tx },
                            onDeleteClick = { deletingTransaction = tx }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(72.dp)) // padding for FAB
                    }
                }
            }
        }
    }

    // Add Dialog
    if (showAddDialog) {
        AddEditTransactionDialog(
            initialTransaction = null,
            onDismiss = { showAddDialog = false },
            onSave = { amount, type, category, desc, pay, date, isEssential, note ->
                onAddTransaction(amount, type, category, desc, pay, date, isEssential, note)
                showAddDialog = false
            }
        )
    }

    // Edit Dialog
    editingTransaction?.let { tx ->
        AddEditTransactionDialog(
            initialTransaction = tx,
            onDismiss = { editingTransaction = null },
            onSave = { amount, type, category, desc, pay, date, isEssential, note ->
                onUpdateTransaction(
                    tx.copy(
                        amount = amount,
                        type = type.name,
                        category = category.displayName,
                        description = desc,
                        paymentMethod = pay.displayName,
                        date = date,
                        isEssential = isEssential,
                        note = note
                    )
                )
                editingTransaction = null
            }
        )
    }

    // Delete Confirmation Dialog
    deletingTransaction?.let { tx ->
        AlertDialog(
            onDismissRequest = { deletingTransaction = null },
            title = { Text("Delete Transaction") },
            text = { Text("Are you sure you want to remove '${tx.description}' (₹${tx.amount.toInt()})?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTransaction(tx)
                        deletingTransaction = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                    modifier = Modifier.testTag("confirm_delete_tx_btn")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { deletingTransaction = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
