package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.PaisaWiseBrandLogo
import com.example.ui.theme.AlertRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NavyPrimary

@Composable
fun AuthScreen(
    onLogin: (email: String, password: String) -> Unit,
    onRegister: (name: String, email: String, password: String, income: Double, goal: String) -> Unit,
    onContinueAsDemo: () -> Unit,
    authError: String? = null,
    onClearError: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Login, 1 = Register

    // Login state (never pre-filled with fake credentials)
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    // Register state
    var regName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regIncome by remember { mutableStateOf("") }
    var regGoal by remember { mutableStateOf("") }

    var localError by remember { mutableStateOf<String?>(null) }
    val displayError = localError ?: authError
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        PaisaWiseBrandLogo(showTagline = true)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auth_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = {
                            selectedTab = 0
                            localError = null
                            onClearError()
                        },
                        text = { Text("Login", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = {
                            selectedTab = 1
                            localError = null
                            onClearError()
                        },
                        text = { Text("Create Account", fontWeight = FontWeight.Bold) }
                    )
                }

                if (selectedTab == 0) {
                    Text(
                        text = "Welcome Back",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Sign in to access your personal and family financial space.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    OutlinedTextField(
                        value = loginEmail,
                        onValueChange = {
                            loginEmail = it
                            localError = null
                            onClearError()
                        },
                        label = { Text("Email Address") },
                        placeholder = { Text("name@example.com") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_email_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    OutlinedTextField(
                        value = loginPassword,
                        onValueChange = {
                            loginPassword = it
                            localError = null
                            onClearError()
                        },
                        label = { Text("Password") },
                        placeholder = { Text("Enter your password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    Button(
                        onClick = {
                            if (loginEmail.isBlank() || !loginEmail.contains("@")) {
                                localError = "Please enter a valid email address."
                                return@Button
                            }
                            if (loginPassword.isBlank()) {
                                localError = "Please enter your password."
                                return@Button
                            }
                            onLogin(loginEmail.trim(), loginPassword)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("login_submit_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                    ) {
                        Text("Login", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onContinueAsDemo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("demo_user_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = EmeraldGreen
                        )
                    ) {
                        Text("⚡ Explore Demo Mode (Sample Data)", fontWeight = FontWeight.Bold)
                    }

                    TextButton(
                        onClick = {
                            selectedTab = 1
                            localError = null
                            onClearError()
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Don't have an account? Create Account")
                    }
                } else {
                    Text(
                        text = "Create Your Account",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Your financial data is strictly private to your account.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    OutlinedTextField(
                        value = regName,
                        onValueChange = {
                            regName = it
                            localError = null
                            onClearError()
                        },
                        label = { Text("Full Name *") },
                        placeholder = { Text("Enter your full name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_name_input")
                    )

                    OutlinedTextField(
                        value = regEmail,
                        onValueChange = {
                            regEmail = it
                            localError = null
                            onClearError()
                        },
                        label = { Text("Email Address *") },
                        placeholder = { Text("name@example.com") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_email_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    OutlinedTextField(
                        value = regPassword,
                        onValueChange = {
                            regPassword = it
                            localError = null
                            onClearError()
                        },
                        label = { Text("Password *") },
                        placeholder = { Text("At least 4 characters") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_password_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    OutlinedTextField(
                        value = regIncome,
                        onValueChange = {
                            regIncome = it.filter { char -> char.isDigit() }
                            localError = null
                        },
                        label = { Text("Monthly Income (Optional)") },
                        placeholder = { Text("You can add or skip in setup") },
                        leadingIcon = { Text("₹", fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_income_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    OutlinedTextField(
                        value = regGoal,
                        onValueChange = {
                            regGoal = it
                            localError = null
                        },
                        label = { Text("Primary Financial Goal (Optional)") },
                        placeholder = { Text("e.g. Build emergency fund") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_goal_input")
                    )

                    Button(
                        onClick = {
                            if (regName.isBlank()) {
                                localError = "Please enter your full name."
                                return@Button
                            }
                            if (regEmail.isBlank() || !regEmail.contains("@")) {
                                localError = "Please enter a valid email address."
                                return@Button
                            }
                            if (regPassword.length < 4) {
                                localError = "Password must be at least 4 characters."
                                return@Button
                            }
                            val inc = regIncome.toDoubleOrNull() ?: 0.0
                            onRegister(regName.trim(), regEmail.trim(), regPassword, inc, regGoal.trim())
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reg_submit_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        Text("Create Account & Continue", fontWeight = FontWeight.Bold)
                    }

                    TextButton(
                        onClick = {
                            selectedTab = 0
                            localError = null
                            onClearError()
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Already have an account? Login")
                    }
                }

                if (displayError != null) {
                    Text(
                        text = displayError,
                        color = AlertRed,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_error_text")
                    )
                }
            }
        }
    }
}
