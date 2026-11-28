package com.example.data.repository

import android.content.SharedPreferences
import com.example.data.local.BudgetDao
import com.example.data.local.FamilyDao
import com.example.data.local.SavingsGoalDao
import com.example.data.local.TransactionDao
import com.example.data.local.UserDao
import com.example.data.model.BudgetEntity
import com.example.data.model.Category
import com.example.data.model.FamilyBudgetEntity
import com.example.data.model.FamilyExpenseEntity
import com.example.data.model.FamilyGoalEntity
import com.example.data.model.FamilyMemberEntity
import com.example.data.model.FamilyProfile
import com.example.data.model.FamilyProfileEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.ProfessionType
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.UserEntity
import com.example.data.model.UserProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.Calendar

sealed class AuthResult {
    data class Success(val profile: UserProfile) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

data class OnboardingMemberDraft(
    val name: String,
    val relationship: String,
    val monthlyIncome: Double
)

@OptIn(ExperimentalCoroutinesApi::class)
class PaisaWiseRepository(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val savingsGoalDao: SavingsGoalDao,
    private val familyDao: FamilyDao,
    private val userDao: UserDao,
    private val prefs: SharedPreferences? = null
) {
    companion object {
        const val DEMO_USER_ID = "__demo_user__"
        private const val KEY_ACTIVE_USER_ID = "active_user_id"
        private const val KEY_DARK_THEME = "dark_theme"
    }

    private val _activeUserId = MutableStateFlow<String?>(
        prefs?.getString(KEY_ACTIVE_USER_ID, null)
    )
    val activeUserId: StateFlow<String?> = _activeUserId.asStateFlow()

    val isAuthenticated: Flow<Boolean> = _activeUserId.map { it != null }

    private val _isDarkTheme = MutableStateFlow(
        prefs?.getBoolean(KEY_DARK_THEME, false) ?: false
    )
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Reactive user-scoped UserProfile
    val userProfile: Flow<UserProfile> = _activeUserId.flatMapLatest { uid ->
        if (uid == null) {
            flowOf(UserProfile())
        } else {
            userDao.getUserByIdFlow(uid).map { entity ->
                entity?.toUserProfile() ?: UserProfile()
            }
        }
    }

    // Reactive user-scoped FamilyProfile
    val familyProfile: Flow<FamilyProfile> = _activeUserId.flatMapLatest { uid ->
        if (uid == null) {
            flowOf(FamilyProfile())
        } else {
            combine(
                familyDao.getFamilyProfile(uid),
                familyDao.getAllMembers(uid)
            ) { famEntity, members ->
                famEntity?.toFamilyProfile(members.size)
                    ?: FamilyProfile(
                        memberCount = members.size,
                        isCreated = members.isNotEmpty()
                    )
            }
        }
    }

    // Personal Room Streams (strictly isolated by activeUserId)
    val allTransactions: Flow<List<TransactionEntity>> = _activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else transactionDao.getAllTransactions(uid)
    }

    val allBudgets: Flow<List<BudgetEntity>> = _activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else budgetDao.getAllBudgets(uid)
    }

    val allGoals: Flow<List<SavingsGoalEntity>> = _activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else savingsGoalDao.getAllGoals(uid)
    }

    // Family Room Streams (strictly isolated by activeUserId)
    val allFamilyMembers: Flow<List<FamilyMemberEntity>> = _activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else familyDao.getAllMembers(uid)
    }

    val allFamilyExpenses: Flow<List<FamilyExpenseEntity>> = _activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else familyDao.getAllExpenses(uid)
    }

    val allFamilyBudgets: Flow<List<FamilyBudgetEntity>> = _activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else familyDao.getAllBudgets(uid)
    }

    val allFamilyGoals: Flow<List<FamilyGoalEntity>> = _activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else familyDao.getAllGoals(uid)
    }

    fun toggleDarkTheme() {
        val next = !_isDarkTheme.value
        _isDarkTheme.value = next
        prefs?.edit()?.putBoolean(KEY_DARK_THEME, next)?.apply()
    }

    fun setDarkTheme(enabled: Boolean) {
        _isDarkTheme.value = enabled
        prefs?.edit()?.putBoolean(KEY_DARK_THEME, enabled)?.apply()
    }

    private fun setSessionUserId(uid: String?) {
        _activeUserId.value = uid
        if (uid == null) {
            prefs?.edit()?.remove(KEY_ACTIVE_USER_ID)?.apply()
        } else {
            prefs?.edit()?.putString(KEY_ACTIVE_USER_ID, uid)?.apply()
        }
    }

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    suspend fun restoreSession(): UserProfile? {
        val uid = _activeUserId.value ?: return null
        val user = userDao.getUserById(uid)
        if (user == null) {
            setSessionUserId(null)
            return null
        }
        return user.toUserProfile()
    }

    suspend fun register(
        name: String,
        email: String,
        password: String,
        income: Double = 0.0,
        goal: String = ""
    ): AuthResult {
        val normalizedEmail = email.trim().lowercase()
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) return AuthResult.Error("Please enter your full name.")
        if (normalizedEmail.isBlank() || !normalizedEmail.contains("@")) {
            return AuthResult.Error("Please enter a valid email address.")
        }
        if (normalizedEmail == DEMO_USER_ID) {
            return AuthResult.Error("This identifier is reserved.")
        }
        if (password.length < 4) {
            return AuthResult.Error("Password must be at least 4 characters.")
        }

        val existing = userDao.getUserById(normalizedEmail)
        if (existing != null) {
            return AuthResult.Error("An account with this email already exists. Please login instead.")
        }

        val user = UserEntity(
            userId = normalizedEmail,
            name = trimmedName,
            email = normalizedEmail,
            passwordHash = hashPassword(password),
            monthlyIncome = income.coerceAtLeast(0.0),
            financialGoal = goal.trim(),
            hasFamilyProfile = false,
            isDemoUser = false,
            isOnboarded = false
        )
        userDao.upsertUser(user)
        setSessionUserId(normalizedEmail)
        return AuthResult.Success(user.toUserProfile())
    }

    suspend fun login(email: String, password: String): AuthResult {
        val normalizedEmail = email.trim().lowercase()
        if (normalizedEmail.isBlank()) {
            return AuthResult.Error("Please enter your email address.")
        }
        if (password.isBlank()) {
            return AuthResult.Error("Please enter your password.")
        }
        val existing = userDao.getUserById(normalizedEmail)
            ?: return AuthResult.Error("No account found for this email. Please create an account.")

        if (existing.passwordHash != hashPassword(password)) {
            return AuthResult.Error("Incorrect password. Please try again.")
        }

        setSessionUserId(normalizedEmail)
        return AuthResult.Success(existing.toUserProfile())
    }

    fun logout() {
        setSessionUserId(null)
    }

    suspend fun updateProfile(profile: UserProfile) {
        val uid = _activeUserId.value ?: return
        val existing = userDao.getUserById(uid) ?: return
        userDao.upsertUser(
            existing.copy(
                name = profile.name,
                monthlyIncome = profile.monthlyIncome,
                typicalExpenses = profile.typicalExpenses,
                currentSavings = profile.currentSavings,
                financialGoal = profile.financialGoal,
                usualSavings = profile.usualSavings,
                monthlyBudget = profile.monthlyBudget,
                emergencyFundTarget = profile.emergencyFundTarget,
                preferredCurrency = profile.preferredCurrency,
                profession = profile.profession.name,
                hasFamilyProfile = profile.hasFamilyProfile,
                isOnboarded = profile.isOnboarded
            )
        )
    }

    suspend fun updateProfession(profession: ProfessionType) {
        val uid = _activeUserId.value ?: return
        val existing = userDao.getUserById(uid) ?: return
        userDao.upsertUser(existing.copy(profession = profession.name))
    }

    suspend fun completeOnboarding(
        fullName: String,
        goal: String,
        income: Double,
        monthlyBudget: Double,
        emergencyTarget: Double,
        familyName: String,
        initialMembers: List<OnboardingMemberDraft>,
        profession: ProfessionType = ProfessionType.GENERAL
    ) {
        val uid = _activeUserId.value ?: return
        val existing = userDao.getUserById(uid) ?: return

        val trimmedFamily = familyName.trim()
        val shouldCreateFamily = trimmedFamily.isNotEmpty() || initialMembers.isNotEmpty()

        userDao.upsertUser(
            existing.copy(
                name = fullName.trim().ifBlank { existing.name },
                financialGoal = goal.trim(),
                monthlyIncome = income.coerceAtLeast(0.0),
                monthlyBudget = monthlyBudget.coerceAtLeast(0.0),
                emergencyFundTarget = emergencyTarget.coerceAtLeast(0.0),
                profession = profession.name,
                hasFamilyProfile = shouldCreateFamily,
                isOnboarded = true
            )
        )

        if (shouldCreateFamily) {
            val resolvedFamilyName = trimmedFamily.ifBlank { "My Family" }
            familyDao.upsertFamilyProfile(
                FamilyProfileEntity(
                    userId = uid,
                    familyName = resolvedFamilyName,
                    primaryGoal = goal.trim(),
                    targetMonthlySavings = 0.0,
                    emergencyFundMonths = 6,
                    emergencyFundTarget = emergencyTarget.coerceAtLeast(0.0),
                    currentEmergencyFund = 0.0,
                    isCreated = true
                )
            )
            if (initialMembers.isNotEmpty()) {
                val entities = initialMembers.map { draft ->
                    FamilyMemberEntity(
                        userId = uid,
                        name = draft.name.trim(),
                        relationship = draft.relationship.trim().ifBlank { "Member" },
                        ageGroup = "Adult",
                        monthlyIncome = draft.monthlyIncome.coerceAtLeast(0.0),
                        contribution = draft.monthlyIncome.coerceAtLeast(0.0),
                        responsibility = "Shared Household"
                    )
                }
                familyDao.insertMembers(entities)
            }
        }
    }

    suspend fun skipOnboarding() {
        val uid = _activeUserId.value ?: return
        val existing = userDao.getUserById(uid) ?: return
        userDao.upsertUser(existing.copy(isOnboarded = true))
    }

    suspend fun updateFamilyProfile(family: FamilyProfile) {
        val uid = _activeUserId.value ?: return
        familyDao.upsertFamilyProfile(
            FamilyProfileEntity(
                userId = uid,
                familyName = family.familyName.trim(),
                primaryGoal = family.primaryGoal.trim(),
                targetMonthlySavings = family.targetMonthlySavings.coerceAtLeast(0.0),
                emergencyFundMonths = family.emergencyFundMonths.coerceIn(1, 24),
                emergencyFundTarget = family.emergencyFundTarget.coerceAtLeast(0.0),
                currentEmergencyFund = family.currentEmergencyFund.coerceAtLeast(0.0),
                isCreated = family.isCreated || family.familyName.isNotBlank()
            )
        )
        val user = userDao.getUserById(uid)
        if (user != null && !user.hasFamilyProfile) {
            userDao.upsertUser(user.copy(hasFamilyProfile = true))
        }
    }

    // === PERSONAL TRANSACTIONS ===
    suspend fun addTransaction(
        amount: Double,
        type: TransactionType,
        category: Category,
        description: String,
        paymentMethod: PaymentMethod,
        date: Long = System.currentTimeMillis(),
        isEssential: Boolean = true,
        note: String = ""
    ): Long {
        val uid = _activeUserId.value ?: return -1L
        return transactionDao.insertTransaction(
            TransactionEntity(
                userId = uid,
                amount = amount,
                type = type.name,
                category = category.displayName,
                description = description,
                paymentMethod = paymentMethod.displayName,
                date = date,
                isEssential = isEssential,
                note = note
            )
        )
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        val uid = _activeUserId.value ?: return
        transactionDao.updateTransaction(transaction.copy(userId = uid))
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        val uid = _activeUserId.value ?: return
        transactionDao.deleteById(transaction.id, uid)
    }

    // === PERSONAL BUDGETS ===
    suspend fun setBudget(category: Category, limit: Double) {
        val uid = _activeUserId.value ?: return
        val existing = budgetDao.getBudgetForCategory(uid, category.displayName)
        if (existing != null) {
            budgetDao.updateBudget(existing.copy(monthlyLimit = limit))
        } else {
            budgetDao.insertBudget(
                BudgetEntity(
                    userId = uid,
                    category = category.displayName,
                    monthlyLimit = limit
                )
            )
        }
    }

    suspend fun deleteBudget(budget: BudgetEntity) {
        val uid = _activeUserId.value ?: return
        if (budget.id != 0L) {
            budgetDao.deleteById(budget.id, uid)
        } else {
            budgetDao.deleteByCategory(uid, budget.category)
        }
    }

    // === PERSONAL GOALS ===
    suspend fun addSavingsGoal(
        name: String,
        targetAmount: Double,
        currentAmount: Double,
        targetDate: String,
        category: String = "Goal",
        iconEmoji: String = "🎯"
    ): Long {
        val uid = _activeUserId.value ?: return -1L
        return savingsGoalDao.insertGoal(
            SavingsGoalEntity(
                userId = uid,
                name = name,
                targetAmount = targetAmount,
                currentAmount = currentAmount,
                targetDate = targetDate,
                category = category,
                iconEmoji = iconEmoji
            )
        )
    }

    suspend fun addMoneyToGoal(goal: SavingsGoalEntity, amountToAdd: Double) {
        val uid = _activeUserId.value ?: return
        val updated = goal.copy(
            userId = uid,
            currentAmount = (goal.currentAmount + amountToAdd).coerceAtMost(goal.targetAmount)
        )
        savingsGoalDao.updateGoal(updated)
    }

    suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        val uid = _activeUserId.value ?: return
        savingsGoalDao.deleteById(goal.id, uid)
    }

    // === FAMILY MEMBERS CRUD ===
    suspend fun addFamilyMember(
        name: String,
        relationship: String,
        ageGroup: String,
        monthlyIncome: Double,
        contribution: Double,
        responsibility: String
    ): Long {
        val uid = _activeUserId.value ?: return -1L
        val existingFam = familyDao.getFamilyProfileOnce(uid)
        if (existingFam == null || !existingFam.isCreated) {
            familyDao.upsertFamilyProfile(
                FamilyProfileEntity(
                    userId = uid,
                    familyName = "My Family",
                    isCreated = true
                )
            )
        }
        return familyDao.insertMember(
            FamilyMemberEntity(
                userId = uid,
                name = name,
                relationship = relationship,
                ageGroup = ageGroup,
                monthlyIncome = monthlyIncome,
                contribution = contribution,
                responsibility = responsibility
            )
        )
    }

    suspend fun updateFamilyMember(member: FamilyMemberEntity) {
        val uid = _activeUserId.value ?: return
        familyDao.updateMember(member.copy(userId = uid))
    }

    suspend fun deleteFamilyMember(member: FamilyMemberEntity) {
        val uid = _activeUserId.value ?: return
        familyDao.deleteMemberById(member.id, uid)
    }

    // === FAMILY EXPENSES CRUD ===
    suspend fun addFamilyExpense(
        amount: Double,
        category: String,
        paidBy: String,
        familyMember: String,
        paymentMethod: String,
        isEssential: Boolean,
        note: String = "",
        date: Long = System.currentTimeMillis()
    ): Long {
        val uid = _activeUserId.value ?: return -1L
        return familyDao.insertExpense(
            FamilyExpenseEntity(
                userId = uid,
                amount = amount,
                category = category,
                paidBy = paidBy,
                familyMember = familyMember,
                paymentMethod = paymentMethod,
                isEssential = isEssential,
                note = note,
                date = date
            )
        )
    }

    suspend fun deleteFamilyExpense(expense: FamilyExpenseEntity) {
        val uid = _activeUserId.value ?: return
        familyDao.deleteExpenseById(expense.id, uid)
    }

    // === FAMILY BUDGETS CRUD ===
    suspend fun setFamilyBudget(category: String, limit: Double) {
        val uid = _activeUserId.value ?: return
        val existing = familyDao.getBudgetForCategory(uid, category)
        if (existing != null) {
            familyDao.updateBudget(existing.copy(monthlyLimit = limit))
        } else {
            familyDao.insertBudget(
                FamilyBudgetEntity(
                    userId = uid,
                    category = category,
                    monthlyLimit = limit
                )
            )
        }
    }

    suspend fun deleteFamilyBudget(budget: FamilyBudgetEntity) {
        val uid = _activeUserId.value ?: return
        familyDao.deleteBudgetById(budget.id, uid)
    }

    // === FAMILY GOALS CRUD ===
    suspend fun addFamilyGoal(
        name: String,
        targetAmount: Double,
        currentAmount: Double,
        targetDate: String,
        monthlyContribution: Double,
        iconEmoji: String = "🎯"
    ): Long {
        val uid = _activeUserId.value ?: return -1L
        return familyDao.insertGoal(
            FamilyGoalEntity(
                userId = uid,
                name = name,
                targetAmount = targetAmount,
                currentAmount = currentAmount,
                targetDate = targetDate,
                monthlyContribution = monthlyContribution,
                iconEmoji = iconEmoji
            )
        )
    }

    suspend fun addMoneyToFamilyGoal(goal: FamilyGoalEntity, amountToAdd: Double) {
        val uid = _activeUserId.value ?: return
        val updated = goal.copy(
            userId = uid,
            currentAmount = (goal.currentAmount + amountToAdd).coerceAtMost(goal.targetAmount)
        )
        familyDao.updateGoal(updated)
    }

    suspend fun deleteFamilyGoal(goal: FamilyGoalEntity) {
        val uid = _activeUserId.value ?: return
        familyDao.deleteGoalById(goal.id, uid)
    }

    // === ISOLATED SAMPLE DEMO MODE (NEVER MIXED INTO REAL USERS) ===
    suspend fun seedDemoData() {
        val uid = DEMO_USER_ID

        // Clear ONLY demo user's records; real user accounts remain untouched
        transactionDao.clearForUser(uid)
        budgetDao.clearForUser(uid)
        savingsGoalDao.clearForUser(uid)
        familyDao.clearFamilyProfile(uid)
        familyDao.clearMembers(uid)
        familyDao.clearExpenses(uid)
        familyDao.clearBudgets(uid)
        familyDao.clearGoals(uid)

        val cal = Calendar.getInstance()
        val currentMonth = cal.get(Calendar.MONTH)
        val currentYear = cal.get(Calendar.YEAR)

        fun getDate(day: Int): Long {
            val c = Calendar.getInstance()
            c.set(currentYear, currentMonth, day.coerceIn(1, 28), 14, 30)
            return c.timeInMillis
        }

        // 1. Demo User Profile
        userDao.upsertUser(
            UserEntity(
                userId = uid,
                name = "Demo User",
                email = "demo@paisawise.app",
                passwordHash = "",
                monthlyIncome = 25000.0,
                typicalExpenses = 13600.0,
                currentSavings = 12000.0,
                financialGoal = "Save money & Build Emergency Fund",
                usualSavings = 5000.0,
                monthlyBudget = 18000.0,
                emergencyFundTarget = 50000.0,
                preferredCurrency = "INR (₹)",
                profession = ProfessionType.GENERAL.name,
                hasFamilyProfile = true,
                isDemoUser = true,
                isOnboarded = true
            )
        )

        // 2. Demo Personal Transactions
        val demoTransactions = listOf(
            TransactionEntity(
                userId = uid,
                amount = 20000.0,
                type = TransactionType.INCOME.name,
                category = Category.SALARY.displayName,
                description = "Monthly Stipend / Salary (Sample)",
                paymentMethod = PaymentMethod.BANK_TRANSFER.displayName,
                date = getDate(1),
                isEssential = true
            ),
            TransactionEntity(
                userId = uid,
                amount = 5000.0,
                type = TransactionType.INCOME.name,
                category = Category.FREELANCE.displayName,
                description = "Freelance Project Milestone (Sample)",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(8),
                isEssential = true
            ),
            TransactionEntity(
                userId = uid,
                amount = 1800.0,
                type = TransactionType.EXPENSE.name,
                category = Category.FOOD.displayName,
                description = "Monthly Groceries",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(3),
                isEssential = true
            ),
            TransactionEntity(
                userId = uid,
                amount = 850.0,
                type = TransactionType.EXPENSE.name,
                category = Category.FOOD.displayName,
                description = "Coffee & Snacks",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(7),
                isEssential = false
            ),
            TransactionEntity(
                userId = uid,
                amount = 550.0,
                type = TransactionType.EXPENSE.name,
                category = Category.FOOD.displayName,
                description = "Weekend Takeout",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(12),
                isEssential = false
            ),
            TransactionEntity(
                userId = uid,
                amount = 1000.0,
                type = TransactionType.EXPENSE.name,
                category = Category.TRANSPORT.displayName,
                description = "Metro Pass Recharge",
                paymentMethod = PaymentMethod.CARD.displayName,
                date = getDate(2),
                isEssential = true
            ),
            TransactionEntity(
                userId = uid,
                amount = 500.0,
                type = TransactionType.EXPENSE.name,
                category = Category.TRANSPORT.displayName,
                description = "Auto / Cab Travel",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(9),
                isEssential = true
            ),
            TransactionEntity(
                userId = uid,
                amount = 1500.0,
                type = TransactionType.EXPENSE.name,
                category = Category.EDUCATION.displayName,
                description = "Textbooks & Study Materials",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(4),
                isEssential = true
            ),
            TransactionEntity(
                userId = uid,
                amount = 1000.0,
                type = TransactionType.EXPENSE.name,
                category = Category.EDUCATION.displayName,
                description = "Online Course Subscription",
                paymentMethod = PaymentMethod.CARD.displayName,
                date = getDate(11),
                isEssential = true
            ),
            TransactionEntity(
                userId = uid,
                amount = 1450.0,
                type = TransactionType.EXPENSE.name,
                category = Category.SHOPPING.displayName,
                description = "Casual Apparel",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(6),
                isEssential = false
            ),
            TransactionEntity(
                userId = uid,
                amount = 550.0,
                type = TransactionType.EXPENSE.name,
                category = Category.SHOPPING.displayName,
                description = "Accessories & Stationery",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(14),
                isEssential = false
            ),
            TransactionEntity(
                userId = uid,
                amount = 1200.0,
                type = TransactionType.EXPENSE.name,
                category = Category.BILLS.displayName,
                description = "Broadband & Mobile Plan",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(5),
                isEssential = true
            ),
            TransactionEntity(
                userId = uid,
                amount = 1000.0,
                type = TransactionType.EXPENSE.name,
                category = Category.BILLS.displayName,
                description = "Electricity & Utilities",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(10),
                isEssential = true
            ),
            TransactionEntity(
                userId = uid,
                amount = 750.0,
                type = TransactionType.EXPENSE.name,
                category = Category.ENTERTAINMENT.displayName,
                description = "Movie Tickets",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(13),
                isEssential = false
            ),
            TransactionEntity(
                userId = uid,
                amount = 450.0,
                type = TransactionType.EXPENSE.name,
                category = Category.ENTERTAINMENT.displayName,
                description = "Music & Streaming Plan",
                paymentMethod = PaymentMethod.CARD.displayName,
                date = getDate(15),
                isEssential = false
            )
        )
        transactionDao.insertAll(demoTransactions)

        // 3. Demo Category Budgets
        budgetDao.insertAll(
            listOf(
                BudgetEntity(userId = uid, category = Category.FOOD.displayName, monthlyLimit = 4000.0),
                BudgetEntity(userId = uid, category = Category.TRANSPORT.displayName, monthlyLimit = 2000.0),
                BudgetEntity(userId = uid, category = Category.EDUCATION.displayName, monthlyLimit = 3000.0),
                BudgetEntity(userId = uid, category = Category.SHOPPING.displayName, monthlyLimit = 2500.0),
                BudgetEntity(userId = uid, category = Category.BILLS.displayName, monthlyLimit = 2500.0),
                BudgetEntity(userId = uid, category = Category.ENTERTAINMENT.displayName, monthlyLimit = 1500.0)
            )
        )

        // 4. Demo Personal Goals
        savingsGoalDao.insertAll(
            listOf(
                SavingsGoalEntity(
                    userId = uid,
                    name = "Workstation Laptop",
                    targetAmount = 70000.0,
                    currentAmount = 25000.0,
                    targetDate = "June 2027",
                    category = "Gadget",
                    iconEmoji = "💻"
                ),
                SavingsGoalEntity(
                    userId = uid,
                    name = "Emergency Buffer Fund",
                    targetAmount = 30000.0,
                    currentAmount = 12000.0,
                    targetDate = "December 2026",
                    category = "Security",
                    iconEmoji = "🛡️"
                )
            )
        )

        // 5. Demo Family Profile
        familyDao.upsertFamilyProfile(
            FamilyProfileEntity(
                userId = uid,
                familyName = "Sample Household (Demo)",
                primaryGoal = "Higher Education Fund",
                targetMonthlySavings = 10000.0,
                emergencyFundMonths = 6,
                emergencyFundTarget = 150000.0,
                currentEmergencyFund = 65000.0,
                isCreated = true
            )
        )

        familyDao.insertMembers(
            listOf(
                FamilyMemberEntity(
                    userId = uid,
                    name = "Primary Earner (Demo)",
                    relationship = "Parent",
                    ageGroup = "Adult",
                    monthlyIncome = 30000.0,
                    contribution = 25000.0,
                    responsibility = "Housing & Utilities"
                ),
                FamilyMemberEntity(
                    userId = uid,
                    name = "Co-Earner (Demo)",
                    relationship = "Parent",
                    ageGroup = "Adult",
                    monthlyIncome = 15000.0,
                    contribution = 12000.0,
                    responsibility = "Groceries & Education"
                ),
                FamilyMemberEntity(
                    userId = uid,
                    name = "Student Member (Demo)",
                    relationship = "Child",
                    ageGroup = "Young Adult",
                    monthlyIncome = 5000.0,
                    contribution = 3000.0,
                    responsibility = "Internet & Books"
                )
            )
        )

        familyDao.insertExpenses(
            listOf(
                FamilyExpenseEntity(
                    userId = uid,
                    amount = 10000.0,
                    category = "Housing / Rent",
                    paidBy = "Primary Earner (Demo)",
                    familyMember = "Household",
                    paymentMethod = "Bank Transfer",
                    isEssential = true,
                    note = "Monthly apartment rent",
                    date = getDate(1)
                ),
                FamilyExpenseEntity(
                    userId = uid,
                    amount = 5800.0,
                    category = "Groceries",
                    paidBy = "Co-Earner (Demo)",
                    familyMember = "Household",
                    paymentMethod = "UPI",
                    isEssential = true,
                    note = "Monthly groceries",
                    date = getDate(4)
                ),
                FamilyExpenseEntity(
                    userId = uid,
                    amount = 2200.0,
                    category = "Electricity & Water",
                    paidBy = "Primary Earner (Demo)",
                    familyMember = "Household",
                    paymentMethod = "UPI",
                    isEssential = true,
                    note = "Utility bills",
                    date = getDate(7)
                ),
                FamilyExpenseEntity(
                    userId = uid,
                    amount = 4500.0,
                    category = "Education",
                    paidBy = "Co-Earner (Demo)",
                    familyMember = "Student Member (Demo)",
                    paymentMethod = "UPI",
                    isEssential = true,
                    note = "Tuition & study materials",
                    date = getDate(10)
                ),
                FamilyExpenseEntity(
                    userId = uid,
                    amount = 2000.0,
                    category = "Family Events & Dining",
                    paidBy = "Primary Earner (Demo)",
                    familyMember = "Household",
                    paymentMethod = "UPI",
                    isEssential = false,
                    note = "Weekend family dinner",
                    date = getDate(18)
                )
            )
        )

        familyDao.insertBudgets(
            listOf(
                FamilyBudgetEntity(userId = uid, category = "Housing / Rent", monthlyLimit = 10000.0),
                FamilyBudgetEntity(userId = uid, category = "Groceries", monthlyLimit = 7000.0),
                FamilyBudgetEntity(userId = uid, category = "Education", monthlyLimit = 5000.0),
                FamilyBudgetEntity(userId = uid, category = "Electricity & Water", monthlyLimit = 3000.0),
                FamilyBudgetEntity(userId = uid, category = "Family Events & Dining", monthlyLimit = 3000.0)
            )
        )

        familyDao.insertGoals(
            listOf(
                FamilyGoalEntity(
                    userId = uid,
                    name = "Higher Education Fund (Demo)",
                    targetAmount = 500000.0,
                    currentAmount = 200000.0,
                    targetDate = "May 2028",
                    monthlyContribution = 5000.0,
                    iconEmoji = "🎓"
                ),
                FamilyGoalEntity(
                    userId = uid,
                    name = "Family Emergency Shield (Demo)",
                    targetAmount = 150000.0,
                    currentAmount = 65000.0,
                    targetDate = "December 2027",
                    monthlyContribution = 3000.0,
                    iconEmoji = "🛡️"
                )
            )
        )

        // Activate demo session last so streams pick up populated data
        setSessionUserId(uid)
    }

    private fun UserEntity.toUserProfile(): UserProfile {
        val prof = ProfessionType.entries.find { it.name == profession } ?: ProfessionType.GENERAL
        return UserProfile(
            userId = userId,
            name = name,
            email = email,
            monthlyIncome = monthlyIncome,
            typicalExpenses = typicalExpenses,
            currentSavings = currentSavings,
            financialGoal = financialGoal,
            usualSavings = usualSavings,
            monthlyBudget = monthlyBudget,
            emergencyFundTarget = emergencyFundTarget,
            preferredCurrency = preferredCurrency,
            profession = prof,
            hasFamilyProfile = hasFamilyProfile,
            isDemoUser = isDemoUser,
            isOnboarded = isOnboarded
        )
    }

    private fun FamilyProfileEntity.toFamilyProfile(memberCount: Int): FamilyProfile {
        return FamilyProfile(
            familyName = familyName,
            memberCount = memberCount,
            primaryGoal = primaryGoal,
            targetMonthlySavings = targetMonthlySavings,
            emergencyFundMonths = emergencyFundMonths,
            emergencyFundTarget = emergencyFundTarget,
            currentEmergencyFund = currentEmergencyFund,
            isCreated = isCreated
        )
    }
}
