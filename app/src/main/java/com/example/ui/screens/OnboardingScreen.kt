package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrencyFormatter
import com.example.data.repository.OnboardingMemberDraft
import com.example.ui.components.PaisaWiseBrandLogo
import com.example.ui.theme.AlertRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NavyPrimary

@Composable
fun OnboardingScreen(
    initialName: String = "",
    initialIncome: Double = 0.0,
    initialGoal: String = "",
    onComplete: (
        fullName: String,
        goal: String,
        income: Double,
        monthlyBudget: Double,
        emergencyTarget: Double,
        familyName: String,
        initialMembers: List<OnboardingMemberDraft>
    ) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableStateOf(1) } // 1, 2, 3

    // Step 1: Personal profile & Goal
    var fullNameText by remember(initialName) { mutableStateOf(initialName) }
    var selectedGoal by remember(initialGoal) { mutableStateOf(initialGoal) }

    // Step 2: Optional Monthly Income, Budget & Emergency Target
    var incomeText by remember(initialIncome) {
        mutableStateOf(if (initialIncome > 0) initialIncome.toInt().toString() else "")
    }
    var monthlyBudgetText by remember { mutableStateOf("") }
    var emergencyTargetText by remember { mutableStateOf("") }

    // Step 3: Optional Family Name & Family Members
    var familyNameText by remember { mutableStateOf("") }
    val memberDrafts = remember { mutableStateListOf<OnboardingMemberDraft>() }
    var showAddMemberRow by remember { mutableStateOf(false) }
    var draftMemberName by remember { mutableStateOf("") }
    var draftMemberRelation by remember { mutableStateOf("") }
    var draftMemberIncome by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val goalsList = listOf(
        "Save money" to "🪙",
        "Control spending" to "✂️",
        "Build emergency fund" to "🛡️",
        "Buy something important" to "🎯",
        "Learn personal finance" to "📚"
    )

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PaisaWiseBrandLogo(showTagline = false)
            TextButton(
                onClick = onSkip,
                modifier = Modifier.testTag("onboarding_skip_button")
            ) {
                Text("Skip Setup", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Welcome to PaisaWise 👋",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Let's set up your financial space.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LinearProgressIndicator(
            progress = { step / 3f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = EmeraldGreen,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Step $step of 3",
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("onboarding_step_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (step) {
                    1 -> {
                        Text(
                            text = "Tell us about you & your main goal",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )

                        OutlinedTextField(
                            value = fullNameText,
                            onValueChange = {
                                fullNameText = it
                                errorMessage = null
                            },
                            label = { Text("Full Name") },
                            placeholder = { Text("Your name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboard_name_input")
                        )

                        Text(
                            text = "What is your main financial goal?",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            goalsList.forEach { (goal, emoji) ->
                                val isSelected = selectedGoal == goal
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedGoal = goal }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(emoji, fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = goal,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                                else MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        Text(
                            text = "Monthly Targets (Optional)",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Leave any field blank to skip for now — you can add or update these anytime.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )

                        OutlinedTextField(
                            value = incomeText,
                            onValueChange = { incomeText = it.filter { char -> char.isDigit() } },
                            label = { Text("Monthly Income (Optional)") },
                            placeholder = { Text("e.g. 25000") },
                            leadingIcon = { Text("₹", fontWeight = FontWeight.Bold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboard_income_input"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = monthlyBudgetText,
                            onValueChange = { monthlyBudgetText = it.filter { char -> char.isDigit() } },
                            label = { Text("Monthly Budget Target (Optional)") },
                            placeholder = { Text("e.g. 15000") },
                            leadingIcon = { Text("₹", fontWeight = FontWeight.Bold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboard_budget_input"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = emergencyTargetText,
                            onValueChange = { emergencyTargetText = it.filter { char -> char.isDigit() } },
                            label = { Text("Emergency Savings Target (Optional)") },
                            placeholder = { Text("e.g. 50000") },
                            leadingIcon = { Text("₹", fontWeight = FontWeight.Bold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboard_emergency_input"),
                            singleLine = true
                        )
                    }

                    3 -> {
                        Text(
                            text = "Family Space (Optional)",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Managing household finances together? Enter your family name and members below, or skip to keep it personal.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )

                        OutlinedTextField(
                            value = familyNameText,
                            onValueChange = { familyNameText = it },
                            label = { Text("Family Name (Optional)") },
                            placeholder = { Text("e.g. Kalyanshetti Family") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboard_family_name_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Family Members (${memberDrafts.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            TextButton(
                                onClick = { showAddMemberRow = !showAddMemberRow },
                                modifier = Modifier.testTag("onboard_add_member_toggle")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (showAddMemberRow) "Hide" else "Add Member")
                            }
                        }

                        if (showAddMemberRow) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = draftMemberName,
                                        onValueChange = { draftMemberName = it },
                                        label = { Text("Member Name") },
                                        placeholder = { Text("Full name") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draftMemberRelation,
                                        onValueChange = { draftMemberRelation = it },
                                        label = { Text("Relationship") },
                                        placeholder = { Text("e.g. Parent, Spouse, Sibling") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draftMemberIncome,
                                        onValueChange = { draftMemberIncome = it.filter { c -> c.isDigit() } },
                                        label = { Text("Monthly Income (Optional)") },
                                        leadingIcon = { Text("₹", fontWeight = FontWeight.Bold) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            if (draftMemberName.isNotBlank()) {
                                                memberDrafts.add(
                                                    OnboardingMemberDraft(
                                                        name = draftMemberName.trim(),
                                                        relationship = draftMemberRelation.trim().ifBlank { "Member" },
                                                        monthlyIncome = draftMemberIncome.toDoubleOrNull() ?: 0.0
                                                    )
                                                )
                                                draftMemberName = ""
                                                draftMemberRelation = ""
                                                draftMemberIncome = ""
                                                showAddMemberRow = false
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Add to List")
                                    }
                                }
                            }
                        }

                        memberDrafts.forEachIndexed { idx, draft ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(draft.name, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = if (draft.monthlyIncome > 0) {
                                                "${draft.relationship} • ${CurrencyFormatter.formatINR(draft.monthlyIncome)}/mo"
                                            } else {
                                                draft.relationship
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }
                                    IconButton(onClick = { memberDrafts.removeAt(idx) }) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove member", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = AlertRed,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (step > 1) {
                OutlinedButton(
                    onClick = { step -= 1 },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Back")
                }
            }

            Button(
                onClick = {
                    if (step == 1 && fullNameText.isBlank()) {
                        errorMessage = "Please enter your full name."
                        return@Button
                    }
                    errorMessage = null
                    if (step < 3) {
                        step += 1
                    } else {
                        onComplete(
                            fullNameText.trim(),
                            selectedGoal.ifBlank { "Save money" },
                            incomeText.toDoubleOrNull() ?: 0.0,
                            monthlyBudgetText.toDoubleOrNull() ?: 0.0,
                            emergencyTargetText.toDoubleOrNull() ?: 0.0,
                            familyNameText.trim(),
                            memberDrafts.toList()
                        )
                    }
                },
                modifier = Modifier
                    .weight(2f)
                    .height(50.dp)
                    .testTag("onboarding_next_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Text(
                    text = if (step < 3) "Continue" else "Create My Financial Space",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
