package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.BlindSpot
import com.example.data.model.BudgetEntity
import com.example.data.model.BudgetGuideline
import com.example.data.model.BudgetWithSpent
import com.example.data.model.Category
import com.example.data.model.DominoScenario
import com.example.data.model.FamilyBudgetEntity
import com.example.data.model.FamilyBudgetWithSpent
import com.example.data.model.CurrencyFormatter
import com.example.data.model.FamilyExpenseEntity
import com.example.data.model.FamilyGoalEntity
import com.example.data.model.FamilyHealthScore
import com.example.data.model.FamilyMemberEntity
import com.example.data.model.FamilyMoneyChallenge
import com.example.data.model.FamilyProfile
import com.example.data.model.FinancialHealthScore
import com.example.data.model.FutureProjectionSummary
import com.example.data.model.InvisibleMoneyReport
import com.example.data.model.MonthlyReport
import com.example.data.model.PaymentMethod
import com.example.data.model.ProfessionType
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.SmartInsight
import com.example.data.model.SpendingAlert
import com.example.data.model.StressScenario
import com.example.data.model.StressTestResult
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.data.model.WhatIfComparison
import com.example.data.model.WhatIfScenarioType
import com.example.data.repository.FinanceCalculators
import com.example.data.repository.FinancialLiteracyData
import com.example.data.repository.PaisaWiseRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NavGroup(val title: String) {
    MAIN("Main"),
    INTELLIGENCE("Intelligence"),
    LEARN("Learn"),
    ACCOUNT("Account")
}

enum class Screen(val title: String, val icon: String, val group: NavGroup) {
    LANDING("Welcome", "🚀", NavGroup.ACCOUNT),
    AUTH("Sign In", "🔐", NavGroup.ACCOUNT),
    ONBOARDING("Setup", "✨", NavGroup.ACCOUNT),

    // MAIN
    DASHBOARD("Dashboard", "📊", NavGroup.MAIN),
    TRANSACTIONS("Transactions", "💳", NavGroup.MAIN),
    FAMILY_FINANCE("Family Finance", "👨‍👩‍👧‍👦", NavGroup.MAIN),
    BUDGET("Budget", "🎯", NavGroup.MAIN),
    SAVINGS_GOALS("Savings Goals", "🪙", NavGroup.MAIN),
    ANALYTICS("Analytics", "📈", NavGroup.MAIN),

    // INTELLIGENCE
    FUTURE_SIMULATOR("Future Simulator", "🔮", NavGroup.INTELLIGENCE),
    BLIND_SPOTS("Blind Spots", "🔎", NavGroup.INTELLIGENCE),
    STRESS_TEST("Stress Test", "⚡", NavGroup.INTELLIGENCE),

    // LEARN
    LEARN_MONEY("Learn Money", "📚", NavGroup.LEARN),
    CHALLENGES("Challenges", "🎲", NavGroup.LEARN),
    QUIZ("Quiz", "🏆", NavGroup.LEARN),

    // ACCOUNT
    PROFILE("Profile", "👤", NavGroup.ACCOUNT)
}

data class DashboardUiState(
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val currentBalance: Double = 0.0,
    val totalSavings: Double = 0.0,
    val savingsRate: Double = 0.0,
    val safeToSpendToday: Double = 0.0,
    val remainingBudget: Double = 0.0,
    val daysRemaining: Int = 15,
    val healthScore: FinancialHealthScore = FinancialHealthScore(78, "Good", 85, 75, 70, 60, "Your finances are stable."),
    val insights: List<SmartInsight> = emptyList(),
    val alerts: List<SpendingAlert> = emptyList(),
    val recentTransactions: List<TransactionEntity> = emptyList(),
    val budgetsWithSpent: List<BudgetWithSpent> = emptyList(),
    val laptopGoal: SavingsGoalEntity? = null
)

data class FamilyDashboardUiState(
    val familyProfile: FamilyProfile = FamilyProfile(),
    val members: List<FamilyMemberEntity> = emptyList(),
    val expenses: List<FamilyExpenseEntity> = emptyList(),
    val budgets: List<FamilyBudgetEntity> = emptyList(),
    val goals: List<FamilyGoalEntity> = emptyList(),
    val totalIncome: Double = 50000.0,
    val totalExpenses: Double = 30000.0,
    val availableBalance: Double = 20000.0,
    val familySavings: Double = 20000.0,
    val essentialExpenses: Double = 28000.0,
    val nonEssentialExpenses: Double = 2000.0,
    val essentialPercentage: Int = 93,
    val expensesByCategory: Map<String, Double> = emptyMap(),
    val expensesByMember: Map<String, Double> = emptyMap(),
    val budgetsWithSpent: List<FamilyBudgetWithSpent> = emptyList(),
    val healthScore: FamilyHealthScore = FamilyHealthScore(82, "Resilient & Stable", 80, 85, 75, 80, 70, "Your family finances are stable.", emptyList(), emptyList()),
    val familyInsights: List<String> = emptyList()
)

class PaisaWiseViewModel(
    private val repository: PaisaWiseRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = repository.userProfile
    val familyProfile: StateFlow<FamilyProfile> = repository.familyProfile
    val isAuthenticated: StateFlow<Boolean> = repository.isAuthenticated
    val isDarkTheme: StateFlow<Boolean> = repository.isDarkTheme

    // Navigation state with Backstack support
    private val _currentScreen = MutableStateFlow(Screen.LANDING)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val screenBackstack = mutableListOf<Screen>()

    // Toast/Snackbar notifications
    private val _messageEvent = MutableSharedFlow<String>()
    val messageEvent: SharedFlow<String> = _messageEvent.asSharedFlow()

    // Transaction filtering & search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTypeFilter = MutableStateFlow<TransactionType?>(null)
    val selectedTypeFilter: StateFlow<TransactionType?> = _selectedTypeFilter.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<Category?>(null)
    val selectedCategoryFilter: StateFlow<Category?> = _selectedCategoryFilter.asStateFlow()

    private val _selectedPaymentFilter = MutableStateFlow<PaymentMethod?>(null)
    val selectedPaymentFilter: StateFlow<PaymentMethod?> = _selectedPaymentFilter.asStateFlow()

    // Raw personal streams from Room
    val allTransactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBudgets: StateFlow<List<BudgetEntity>> = repository.allBudgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGoals: StateFlow<List<SavingsGoalEntity>> = repository.allGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Raw family streams from Room
    val allFamilyMembers: StateFlow<List<FamilyMemberEntity>> = repository.allFamilyMembers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFamilyExpenses: StateFlow<List<FamilyExpenseEntity>> = repository.allFamilyExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFamilyBudgets: StateFlow<List<FamilyBudgetEntity>> = repository.allFamilyBudgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFamilyGoals: StateFlow<List<FamilyGoalEntity>> = repository.allFamilyGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered personal transactions for Transactions Screen
    val filteredTransactions: StateFlow<List<TransactionEntity>> = combine(
        allTransactions,
        _searchQuery,
        _selectedTypeFilter,
        _selectedCategoryFilter,
        _selectedPaymentFilter
    ) { txList, query, typeFilter, catFilter, payFilter ->
        txList.filter { tx ->
            val matchesQuery = query.isBlank() ||
                    tx.description.contains(query, ignoreCase = true) ||
                    tx.category.contains(query, ignoreCase = true) ||
                    tx.amount.toString().contains(query)
            val matchesType = typeFilter == null || tx.type.equals(typeFilter.name, ignoreCase = true)
            val matchesCat = catFilter == null || tx.category.equals(catFilter.displayName, ignoreCase = true)
            val matchesPay = payFilter == null || tx.paymentMethod.equals(payFilter.displayName, ignoreCase = true)

            matchesQuery && matchesType && matchesCat && matchesPay
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Personal Dashboard aggregated UI state
    val dashboardState: StateFlow<DashboardUiState> = combine(
        allTransactions,
        allBudgets,
        allGoals,
        userProfile
    ) { transactions, budgets, goals, profile ->
        val totalIncome = transactions.filter { it.type == TransactionType.INCOME.name }.sumOf { it.amount }
        val effectiveIncome = if (totalIncome > 0) totalIncome else profile.monthlyIncome
        val totalExpenses = transactions.filter { it.type == TransactionType.EXPENSE.name }.sumOf { it.amount }
        val balance = (effectiveIncome - totalExpenses).coerceAtLeast(0.0)

        // Calculate Category spent
        val expenseByCategory = transactions
            .filter { it.type == TransactionType.EXPENSE.name }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        val budgetsWithSpent = budgets.map { b ->
            val cat = Category.fromString(b.category)
            val spent = expenseByCategory[b.category] ?: expenseByCategory[cat.displayName] ?: 0.0
            BudgetWithSpent(category = cat, limit = b.monthlyLimit, spent = spent)
        }

        val totalBudget = budgets.sumOf { it.monthlyLimit }.let { if (it > 0) it else effectiveIncome * 0.7 }
        val remainingBudget = (totalBudget - totalExpenses).coerceAtLeast(0.0)
        val daysRemaining = FinanceCalculators.getDaysRemainingInMonth()
        val safeToSpend = FinanceCalculators.calculateSafeToSpend(totalBudget, totalExpenses, daysRemaining)

        val totalSavedInGoals = goals.sumOf { it.currentAmount }
        val totalSavings = (effectiveIncome - totalExpenses).coerceAtLeast(0.0)
        val savingsRate = if (effectiveIncome > 0) ((totalSavings / effectiveIncome) * 100.0) else 0.0

        val healthScore = FinanceCalculators.calculateFinancialHealthScore(
            income = effectiveIncome,
            expenses = totalExpenses,
            budgetsWithSpent = budgetsWithSpent,
            emergencySaved = totalSavedInGoals
        )

        val insights = FinanceCalculators.generateInsights(
            income = effectiveIncome,
            expenses = totalExpenses,
            transactions = transactions,
            budgetsWithSpent = budgetsWithSpent,
            goals = goals
        )

        val alerts = FinanceCalculators.generateAlerts(
            budgetsWithSpent = budgetsWithSpent,
            income = effectiveIncome,
            expenses = totalExpenses
        )

        val laptopGoal = goals.find { it.name.contains("Laptop", ignoreCase = true) } ?: goals.firstOrNull()

        DashboardUiState(
            totalIncome = effectiveIncome,
            totalExpenses = totalExpenses,
            currentBalance = balance,
            totalSavings = totalSavings,
            savingsRate = savingsRate,
            safeToSpendToday = safeToSpend,
            remainingBudget = remainingBudget,
            daysRemaining = daysRemaining,
            healthScore = healthScore,
            insights = insights,
            alerts = alerts,
            recentTransactions = transactions.take(5),
            budgetsWithSpent = budgetsWithSpent,
            laptopGoal = laptopGoal
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())

    // Family Dashboard aggregated UI state
    val familyDashboardState: StateFlow<FamilyDashboardUiState> = combine(
        familyProfile,
        allFamilyMembers,
        allFamilyExpenses,
        allFamilyBudgets,
        allFamilyGoals
    ) { famProfile, members, expenses, budgets, goals ->
        val totalFamilyIncome = if (members.isNotEmpty()) members.sumOf { it.monthlyIncome } else 50000.0
        val totalFamilyExpenses = expenses.sumOf { it.amount }
        val available = (totalFamilyIncome - totalFamilyExpenses).coerceAtLeast(0.0)
        val familySavings = available

        val essentialSum = expenses.filter { it.isEssential }.sumOf { it.amount }
        val nonEssentialSum = expenses.filter { !it.isEssential }.sumOf { it.amount }
        val essentialPct = if (totalFamilyExpenses > 0) ((essentialSum / totalFamilyExpenses) * 100.0).toInt() else 85

        val expensesByCategory = expenses.groupBy { it.category }.mapValues { entry -> entry.value.sumOf { it.amount } }
        val expensesByMember = expenses.groupBy { it.paidBy }.mapValues { entry -> entry.value.sumOf { it.amount } }

        val budgetsWithSpent = budgets.map { b ->
            val spent = expensesByCategory[b.category] ?: 0.0
            FamilyBudgetWithSpent(category = b.category, limit = b.monthlyLimit, spent = spent)
        }

        val healthScore = FinanceCalculators.calculateFamilyHealthScore(
            totalIncome = totalFamilyIncome,
            totalExpenses = totalFamilyExpenses,
            budgetsWithSpent = budgetsWithSpent,
            emergencyTarget = famProfile.emergencyFundTarget,
            currentEmergencyFund = famProfile.currentEmergencyFund,
            goals = goals
        )

        val insights = mutableListOf<String>()
        val topCategory = expensesByCategory.maxByOrNull { it.value }
        if (topCategory != null) {
            insights.add("${topCategory.key} currently accounts for the largest share of household spending (${CurrencyFormatter.formatINR(topCategory.value)}).")
        }
        val groceryBudget = budgetsWithSpent.find { it.category.contains("Groceries", true) }
        if (groceryBudget != null && groceryBudget.usagePercentage >= 80) {
            insights.add("Groceries have reached ${groceryBudget.usagePercentage.toInt()}% of the monthly family budget.")
        }
        insights.add("Your emergency fund currently covers approximately ${(famProfile.currentEmergencyFund / (essentialSum.coerceAtLeast(20000.0))).toInt()} months of essential expenses.")

        FamilyDashboardUiState(
            familyProfile = famProfile,
            members = members,
            expenses = expenses,
            budgets = budgets,
            goals = goals,
            totalIncome = totalFamilyIncome,
            totalExpenses = totalFamilyExpenses,
            availableBalance = available,
            familySavings = familySavings,
            essentialExpenses = essentialSum,
            nonEssentialExpenses = nonEssentialSum,
            essentialPercentage = essentialPct,
            expensesByCategory = expensesByCategory,
            expensesByMember = expensesByMember,
            budgetsWithSpent = budgetsWithSpent,
            healthScore = healthScore,
            familyInsights = insights
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FamilyDashboardUiState())

    // === INTELLIGENCE: FUTURE SIMULATOR STATE ===
    private val _simulatorHorizon = MutableStateFlow(10) // 5, 10, 20
    val simulatorHorizon: StateFlow<Int> = _simulatorHorizon.asStateFlow()

    private val _simulatorAge = MutableStateFlow(24)
    val simulatorAge: StateFlow<Int> = _simulatorAge.asStateFlow()

    private val _simulatorMonthlySavings = MutableStateFlow(5000.0)
    val simulatorMonthlySavings: StateFlow<Double> = _simulatorMonthlySavings.asStateFlow()

    val futureProjection: StateFlow<FutureProjectionSummary> = combine(
        dashboardState,
        _simulatorHorizon,
        _simulatorAge,
        _simulatorMonthlySavings
    ) { dash, horizon, age, savingsRate ->
        FinanceCalculators.calculateFutureProjection(
            currentAge = age,
            monthlyIncome = dash.totalIncome,
            monthlyExpenses = dash.totalExpenses,
            currentSavings = dash.totalSavings.coerceAtLeast(12000.0),
            monthlySavings = savingsRate,
            horizonYears = horizon
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        FinanceCalculators.calculateFutureProjection()
    )

    // What-If Lab comparisons
    val whatIfScenarios: StateFlow<List<WhatIfComparison>> = combine(
        dashboardState,
        _simulatorMonthlySavings
    ) { dash, savingsRate ->
        FinanceCalculators.calculateWhatIfScenarios(
            currentSavings = dash.totalSavings.coerceAtLeast(12000.0),
            monthlyIncome = dash.totalIncome,
            monthlyExpenses = dash.totalExpenses,
            monthlySavings = savingsRate
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedWhatIf = MutableStateFlow(WhatIfScenarioType.INCREASE_SAVINGS)
    val selectedWhatIf: StateFlow<WhatIfScenarioType> = _selectedWhatIf.asStateFlow()

    fun setSimulatorHorizon(years: Int) {
        _simulatorHorizon.value = years
    }

    fun setSimulatorAge(age: Int) {
        _simulatorAge.value = age
    }

    fun setSimulatorMonthlySavings(amount: Double) {
        _simulatorMonthlySavings.value = amount
    }

    fun selectWhatIfScenario(scenario: WhatIfScenarioType) {
        _selectedWhatIf.value = scenario
    }

    // === INTELLIGENCE: FINANCIAL BLIND SPOT DETECTOR ===
    val blindSpots: StateFlow<List<BlindSpot>> = combine(
        userProfile,
        allTransactions,
        dashboardState,
        familyDashboardState
    ) { profile, txs, dash, famDash ->
        FinanceCalculators.detectBlindSpots(
            userProfile = profile,
            transactions = txs,
            budgetsWithSpent = dash.budgetsWithSpent,
            goals = allGoals.value,
            familyExpenses = famDash.expenses,
            familyIncome = famDash.totalIncome
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // === INTELLIGENCE: EMERGENCY STRESS TEST & DOMINO EFFECT ===
    private val _selectedStressScenario = MutableStateFlow(StressScenario.SALARY_DELAY_1M)
    val selectedStressScenario: StateFlow<StressScenario> = _selectedStressScenario.asStateFlow()

    val stressTestResult: StateFlow<StressTestResult> = combine(
        dashboardState,
        userProfile,
        _selectedStressScenario
    ) { dash, profile, scenario ->
        val essentialMonthly = dash.totalExpenses * 0.75
        val savings = profile.currentSavings.coerceAtLeast(12000.0)
        FinanceCalculators.calculateEmergencyStressTest(
            savings = savings,
            essentialMonthlyExpenses = essentialMonthly,
            scenario = scenario
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        FinanceCalculators.calculateEmergencyStressTest(12000.0, 12000.0, StressScenario.SALARY_DELAY_1M)
    )

    fun selectStressScenario(scenario: StressScenario) {
        _selectedStressScenario.value = scenario
    }

    val dominoScenarios: List<DominoScenario> = FinanceCalculators.getDominoScenarios()

    private val _selectedDominoIndex = MutableStateFlow(0)
    val selectedDominoIndex: StateFlow<Int> = _selectedDominoIndex.asStateFlow()

    fun selectDominoScenario(index: Int) {
        _selectedDominoIndex.value = index
    }

    // === INVISIBLE MONEY REPORT ===
    val invisibleMoneyReport: StateFlow<InvisibleMoneyReport> = allTransactions.combine(_searchQuery) { txs, _ ->
        FinanceCalculators.calculateInvisibleMoney(txs)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        FinanceCalculators.calculateInvisibleMoney(emptyList())
    )

    // === CHALLENGES STATE ===
    val familyChallenges: List<FamilyMoneyChallenge> = FinanceCalculators.getFamilyMoneyChallenges()

    private val _selectedChallengeOptionId = MutableStateFlow<String?>("split_50_50")
    val selectedChallengeOptionId: StateFlow<String?> = _selectedChallengeOptionId.asStateFlow()

    fun selectChallengeOption(optionId: String) {
        _selectedChallengeOptionId.value = optionId
    }

    // === QUIZ STATE ===
    private val _currentQuizIndex = MutableStateFlow(0)
    val currentQuizIndex: StateFlow<Int> = _currentQuizIndex.asStateFlow()

    private val _selectedQuizAnswer = MutableStateFlow(-1)
    val selectedQuizAnswer: StateFlow<Int> = _selectedQuizAnswer.asStateFlow()

    private val _isQuizAnswerSubmitted = MutableStateFlow(false)
    val isQuizAnswerSubmitted: StateFlow<Boolean> = _isQuizAnswerSubmitted.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _isQuizCompleted = MutableStateFlow(false)
    val isQuizCompleted: StateFlow<Boolean> = _isQuizCompleted.asStateFlow()

    init {
        // Initialize rich demo data on startup
        viewModelScope.launch {
            repository.seedDemoData()
        }
    }

    // Navigation handling
    fun navigateTo(screen: Screen) {
        if (_currentScreen.value != screen) {
            screenBackstack.add(_currentScreen.value)
            _currentScreen.value = screen
        }
    }

    fun navigateBack(): Boolean {
        if (screenBackstack.isNotEmpty()) {
            _currentScreen.value = screenBackstack.removeAt(screenBackstack.lastIndex)
            return true
        }
        return false
    }

    fun toggleTheme() {
        repository.toggleDarkTheme()
    }

    fun showMessage(msg: String) {
        viewModelScope.launch {
            _messageEvent.emit(msg)
        }
    }

    // Auth & Demo flows
    fun continueAsDemoUser() {
        viewModelScope.launch {
            repository.seedDemoData()
            _currentScreen.value = Screen.DASHBOARD
            screenBackstack.clear()
            _messageEvent.emit("PaisaWise Demo Loaded! Both Individual & Family data ready.")
        }
    }

    fun login(email: String) {
        repository.login(email)
        _currentScreen.value = Screen.DASHBOARD
        screenBackstack.clear()
        showMessage("Logged in successfully!")
    }

    fun register(name: String, email: String, income: Double, goal: String) {
        repository.register(name, email, income, goal)
        _currentScreen.value = Screen.ONBOARDING
    }

    fun updateProfile(profile: UserProfile) {
        repository.updateProfile(profile)
        showMessage("Profile updated.")
    }

    fun updateProfession(profession: ProfessionType) {
        repository.updateProfession(profession)
        showMessage("Switched mode: ${profession.title}")
    }

    fun completeOnboarding(
        goal: String,
        income: Double,
        savings: Double,
        typicalExpenses: Double = 16400.0,
        currentSavings: Double = 12000.0,
        profession: ProfessionType = ProfessionType.GENERAL,
        createFamily: Boolean = true
    ) {
        repository.completeOnboarding(goal, income, savings, typicalExpenses, currentSavings, profession, createFamily)
        _currentScreen.value = Screen.DASHBOARD
        screenBackstack.clear()
        showMessage("Profile setup complete! Welcome to PaisaWise.")
    }

    fun logout() {
        repository.logout()
        _currentScreen.value = Screen.LANDING
        screenBackstack.clear()
        showMessage("Logged out.")
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.seedDemoData()
            showMessage("All individual and family records reset to realistic demo data!")
        }
    }

    // === PERSONAL TRANSACTION CRUD ===
    fun addTransaction(
        amount: Double,
        type: TransactionType,
        category: Category,
        description: String,
        paymentMethod: PaymentMethod
    ) {
        viewModelScope.launch {
            repository.addTransaction(
                amount = amount,
                type = type,
                category = category,
                description = description,
                paymentMethod = paymentMethod
            )
            showMessage("Transaction added: ${if (type == TransactionType.INCOME) "+" else "-"}₹${amount.toInt()}")
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
            showMessage("Transaction updated successfully!")
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
            showMessage("Transaction deleted.")
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTypeFilter(type: TransactionType?) {
        _selectedTypeFilter.value = type
    }

    fun setCategoryFilter(category: Category?) {
        _selectedCategoryFilter.value = category
    }

    fun setPaymentFilter(payment: PaymentMethod?) {
        _selectedPaymentFilter.value = payment
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedTypeFilter.value = null
        _selectedCategoryFilter.value = null
        _selectedPaymentFilter.value = null
    }

    // === PERSONAL BUDGET CRUD ===
    fun setBudget(category: Category, limit: Double) {
        viewModelScope.launch {
            repository.setBudget(category, limit)
            showMessage("Budget set for ${category.displayName}: ₹${limit.toInt()}/month")
        }
    }

    fun deleteBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            repository.deleteBudget(budget)
            showMessage("Budget deleted.")
        }
    }

    // === PERSONAL SAVINGS GOAL CRUD ===
    fun addSavingsGoal(
        name: String,
        targetAmount: Double,
        currentAmount: Double,
        targetDate: String,
        category: String = "Goal",
        iconEmoji: String = "🎯"
    ) {
        viewModelScope.launch {
            repository.addSavingsGoal(
                name = name,
                targetAmount = targetAmount,
                currentAmount = currentAmount,
                targetDate = targetDate,
                category = category,
                iconEmoji = iconEmoji
            )
            showMessage("Savings Goal '$name' created! 🎯")
        }
    }

    fun addMoneyToGoal(goal: SavingsGoalEntity, amountToAdd: Double) {
        viewModelScope.launch {
            repository.addMoneyToGoal(goal, amountToAdd)
            val newAmount = goal.currentAmount + amountToAdd
            val pct = ((newAmount / goal.targetAmount) * 100.0).toInt().coerceAtMost(100)
            showMessage("Added ₹${amountToAdd.toInt()} to ${goal.name}! Progress: $pct% 🚀")
        }
    }

    fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch {
            repository.deleteSavingsGoal(goal)
            showMessage("Goal removed.")
        }
    }

    // === FAMILY FINANCE CRUD ===
    fun updateFamilyProfile(profile: FamilyProfile) {
        repository.updateFamilyProfile(profile)
        showMessage("Family profile updated.")
    }

    fun addFamilyMember(
        name: String,
        relationship: String,
        ageGroup: String,
        monthlyIncome: Double,
        contribution: Double,
        responsibility: String
    ) {
        viewModelScope.launch {
            repository.addFamilyMember(name, relationship, ageGroup, monthlyIncome, contribution, responsibility)
            showMessage("Added family member: $name")
        }
    }

    fun updateFamilyMember(member: FamilyMemberEntity) {
        viewModelScope.launch {
            repository.updateFamilyMember(member)
            showMessage("Member details updated.")
        }
    }

    fun deleteFamilyMember(member: FamilyMemberEntity) {
        viewModelScope.launch {
            repository.deleteFamilyMember(member)
            showMessage("Family member removed.")
        }
    }

    fun addFamilyExpense(
        amount: Double,
        category: String,
        paidBy: String,
        familyMember: String,
        paymentMethod: String,
        isEssential: Boolean,
        note: String = ""
    ) {
        viewModelScope.launch {
            repository.addFamilyExpense(amount, category, paidBy, familyMember, paymentMethod, isEssential, note)
            showMessage("Family expense of ₹${amount.toInt()} logged ($category)")
        }
    }

    fun deleteFamilyExpense(expense: FamilyExpenseEntity) {
        viewModelScope.launch {
            repository.deleteFamilyExpense(expense)
            showMessage("Family expense deleted.")
        }
    }

    fun setFamilyBudget(category: String, limit: Double) {
        viewModelScope.launch {
            repository.setFamilyBudget(category, limit)
            showMessage("Family budget for $category set to ₹${limit.toInt()}")
        }
    }

    fun deleteFamilyBudget(budget: FamilyBudgetEntity) {
        viewModelScope.launch {
            repository.deleteFamilyBudget(budget)
            showMessage("Family budget removed.")
        }
    }

    fun addFamilyGoal(
        name: String,
        targetAmount: Double,
        currentAmount: Double,
        targetDate: String,
        monthlyContribution: Double,
        iconEmoji: String = "🎓"
    ) {
        viewModelScope.launch {
            repository.addFamilyGoal(name, targetAmount, currentAmount, targetDate, monthlyContribution, iconEmoji)
            showMessage("Family Goal '$name' created!")
        }
    }

    fun addMoneyToFamilyGoal(goal: FamilyGoalEntity, amountToAdd: Double) {
        viewModelScope.launch {
            repository.addMoneyToFamilyGoal(goal, amountToAdd)
            val newAmount = goal.currentAmount + amountToAdd
            val pct = ((newAmount / goal.targetAmount) * 100.0).toInt().coerceAtMost(100)
            showMessage("Added ₹${amountToAdd.toInt()} to ${goal.name}! ($pct%) 🎯")
        }
    }

    fun deleteFamilyGoal(goal: FamilyGoalEntity) {
        viewModelScope.launch {
            repository.deleteFamilyGoal(goal)
            showMessage("Family goal removed.")
        }
    }

    // === QUIZ LOGIC ===
    fun selectQuizAnswer(index: Int) {
        if (!_isQuizAnswerSubmitted.value) {
            _selectedQuizAnswer.value = index
        }
    }

    fun submitQuizAnswer() {
        if (_selectedQuizAnswer.value == -1) return
        _isQuizAnswerSubmitted.value = true
        val currentQ = FinancialLiteracyData.quizQuestions.getOrNull(_currentQuizIndex.value)
        if (currentQ != null && _selectedQuizAnswer.value == currentQ.correctIndex) {
            _quizScore.value += 1
        }
    }

    fun nextQuizQuestion() {
        val totalQuestions = FinancialLiteracyData.quizQuestions.size
        if (_currentQuizIndex.value < totalQuestions - 1) {
            _currentQuizIndex.value += 1
            _selectedQuizAnswer.value = -1
            _isQuizAnswerSubmitted.value = false
        } else {
            _isQuizCompleted.value = true
        }
    }

    fun retakeQuiz() {
        _currentQuizIndex.value = 0
        _selectedQuizAnswer.value = -1
        _isQuizAnswerSubmitted.value = false
        _quizScore.value = 0
        _isQuizCompleted.value = false
    }

    // === MONTHLY REPORT ===
    fun generateMonthlyReport(): MonthlyReport {
        val state = dashboardState.value
        val topCategory = state.budgetsWithSpent.maxByOrNull { it.spent }
        val nonExceededCount = state.budgetsWithSpent.count { !it.isExceeded }
        val adherenceRate = if (state.budgetsWithSpent.isNotEmpty()) {
            (nonExceededCount.toDouble() / state.budgetsWithSpent.size) * 100.0
        } else 100.0

        return MonthlyReport(
            totalIncome = state.totalIncome,
            totalExpenses = state.totalExpenses,
            balance = state.currentBalance,
            totalSavings = state.totalSavings,
            savingsRate = state.savingsRate,
            highestCategory = topCategory?.category?.displayName ?: "Food",
            highestCategoryAmount = topCategory?.spent ?: 0.0,
            healthScore = state.healthScore.overallScore,
            healthLabel = state.healthScore.label,
            insights = state.insights.map { "${it.title}: ${it.message}" },
            budgetAdherenceRate = adherenceRate
        )
    }
}

class PaisaWiseViewModelFactory(
    private val repository: PaisaWiseRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PaisaWiseViewModel::class.java)) {
            return PaisaWiseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
