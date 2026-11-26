package com.example.data.repository

import com.example.data.local.BudgetDao
import com.example.data.local.FamilyDao
import com.example.data.local.SavingsGoalDao
import com.example.data.local.TransactionDao
import com.example.data.model.BudgetEntity
import com.example.data.model.Category
import com.example.data.model.FamilyBudgetEntity
import com.example.data.model.FamilyExpenseEntity
import com.example.data.model.FamilyGoalEntity
import com.example.data.model.FamilyMemberEntity
import com.example.data.model.FamilyProfile
import com.example.data.model.PaymentMethod
import com.example.data.model.ProfessionType
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

class PaisaWiseRepository(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val savingsGoalDao: SavingsGoalDao,
    private val familyDao: FamilyDao
) {
    private val _userProfile = MutableStateFlow(
        UserProfile(
            name = "Shrusti Kalyanshetti",
            email = "shrusti@example.com",
            monthlyIncome = 25000.0,
            typicalExpenses = 16400.0,
            currentSavings = 12000.0,
            financialGoal = "Save money & Build Emergency Fund",
            usualSavings = 5000.0,
            preferredCurrency = "INR (₹)",
            profession = ProfessionType.GENERAL,
            hasFamilyProfile = true,
            isDemoUser = true,
            isOnboarded = true
        )
    )
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _familyProfile = MutableStateFlow(
        FamilyProfile(
            familyName = "Sharma Family",
            memberCount = 4,
            primaryGoal = "Children's Higher Education",
            targetMonthlySavings = 10000.0,
            emergencyFundMonths = 6,
            emergencyFundTarget = 150000.0,
            currentEmergencyFund = 65000.0
        )
    )
    val familyProfile: StateFlow<FamilyProfile> = _familyProfile.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Personal Room Streams
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    val allBudgets: Flow<List<BudgetEntity>> = budgetDao.getAllBudgets()
    val allGoals: Flow<List<SavingsGoalEntity>> = savingsGoalDao.getAllGoals()

    // Family Room Streams
    val allFamilyMembers: Flow<List<FamilyMemberEntity>> = familyDao.getAllMembers()
    val allFamilyExpenses: Flow<List<FamilyExpenseEntity>> = familyDao.getAllExpenses()
    val allFamilyBudgets: Flow<List<FamilyBudgetEntity>> = familyDao.getAllBudgets()
    val allFamilyGoals: Flow<List<FamilyGoalEntity>> = familyDao.getAllGoals()

    fun toggleDarkTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun setDarkTheme(enabled: Boolean) {
        _isDarkTheme.value = enabled
    }

    fun setAuthenticated(auth: Boolean) {
        _isAuthenticated.value = auth
    }

    fun updateProfile(profile: UserProfile) {
        _userProfile.value = profile
    }

    fun updateProfession(profession: ProfessionType) {
        _userProfile.value = _userProfile.value.copy(profession = profession)
    }

    fun updateFamilyProfile(family: FamilyProfile) {
        _familyProfile.value = family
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
        _userProfile.value = _userProfile.value.copy(
            financialGoal = goal,
            monthlyIncome = income,
            usualSavings = savings,
            typicalExpenses = typicalExpenses,
            currentSavings = currentSavings,
            profession = profession,
            hasFamilyProfile = createFamily,
            isOnboarded = true
        )
        _isAuthenticated.value = true
    }

    fun login(email: String, name: String = "Student User") {
        _userProfile.value = _userProfile.value.copy(
            email = email,
            name = name,
            isDemoUser = false,
            isOnboarded = true
        )
        _isAuthenticated.value = true
    }

    fun register(name: String, email: String, income: Double, goal: String) {
        _userProfile.value = _userProfile.value.copy(
            name = name,
            email = email,
            monthlyIncome = income,
            financialGoal = goal,
            isDemoUser = false,
            isOnboarded = false // proceed to onboarding
        )
        _isAuthenticated.value = true
    }

    fun logout() {
        _isAuthenticated.value = false
    }

    // === PERSONAL TRANSACTIONS ===
    suspend fun addTransaction(
        amount: Double,
        type: TransactionType,
        category: Category,
        description: String,
        paymentMethod: PaymentMethod,
        date: Long = System.currentTimeMillis()
    ): Long {
        return transactionDao.insertTransaction(
            TransactionEntity(
                amount = amount,
                type = type.name,
                category = category.displayName,
                description = description,
                paymentMethod = paymentMethod.displayName,
                date = date
            )
        )
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        transactionDao.deleteTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Long) {
        transactionDao.deleteById(id)
    }

    // === PERSONAL BUDGETS ===
    suspend fun setBudget(category: Category, limit: Double) {
        budgetDao.insertBudget(
            BudgetEntity(
                category = category.displayName,
                monthlyLimit = limit
            )
        )
    }

    suspend fun updateBudget(budget: BudgetEntity) {
        budgetDao.updateBudget(budget)
    }

    suspend fun deleteBudget(budget: BudgetEntity) {
        budgetDao.deleteBudget(budget)
    }

    // === PERSONAL GOALS ===
    suspend fun addSavingsGoal(
        name: String,
        targetAmount: Double,
        currentAmount: Double,
        targetDate: String,
        category: String = "Gadget",
        iconEmoji: String = "💻"
    ): Long {
        return savingsGoalDao.insertGoal(
            SavingsGoalEntity(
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
        val updated = goal.copy(
            currentAmount = (goal.currentAmount + amountToAdd).coerceAtMost(goal.targetAmount)
        )
        savingsGoalDao.updateGoal(updated)
    }

    suspend fun updateSavingsGoal(goal: SavingsGoalEntity) {
        savingsGoalDao.updateGoal(goal)
    }

    suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        savingsGoalDao.deleteGoal(goal)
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
        return familyDao.insertMember(
            FamilyMemberEntity(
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
        familyDao.updateMember(member)
    }

    suspend fun deleteFamilyMember(member: FamilyMemberEntity) {
        familyDao.deleteMember(member)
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
        return familyDao.insertExpense(
            FamilyExpenseEntity(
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

    suspend fun updateFamilyExpense(expense: FamilyExpenseEntity) {
        familyDao.updateExpense(expense)
    }

    suspend fun deleteFamilyExpense(expense: FamilyExpenseEntity) {
        familyDao.deleteExpense(expense)
    }

    // === FAMILY BUDGETS CRUD ===
    suspend fun setFamilyBudget(category: String, limit: Double) {
        familyDao.insertBudget(
            FamilyBudgetEntity(
                category = category,
                monthlyLimit = limit
            )
        )
    }

    suspend fun updateFamilyBudget(budget: FamilyBudgetEntity) {
        familyDao.updateBudget(budget)
    }

    suspend fun deleteFamilyBudget(budget: FamilyBudgetEntity) {
        familyDao.deleteBudget(budget)
    }

    // === FAMILY GOALS CRUD ===
    suspend fun addFamilyGoal(
        name: String,
        targetAmount: Double,
        currentAmount: Double,
        targetDate: String,
        monthlyContribution: Double,
        iconEmoji: String = "🎓"
    ): Long {
        return familyDao.insertGoal(
            FamilyGoalEntity(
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
        val updated = goal.copy(
            currentAmount = (goal.currentAmount + amountToAdd).coerceAtMost(goal.targetAmount)
        )
        familyDao.updateGoal(updated)
    }

    suspend fun deleteFamilyGoal(goal: FamilyGoalEntity) {
        familyDao.deleteGoal(goal)
    }

    // === SEED COMPREHENSIVE DEMO DATA ===
    suspend fun seedDemoData() {
        // Clear old demo data
        transactionDao.clearAll()
        budgetDao.clearAll()
        savingsGoalDao.clearAll()
        familyDao.clearMembers()
        familyDao.clearExpenses()
        familyDao.clearBudgets()
        familyDao.clearGoals()

        val cal = Calendar.getInstance()
        val currentMonth = cal.get(Calendar.MONTH)
        val currentYear = cal.get(Calendar.YEAR)

        fun getDate(day: Int): Long {
            val c = Calendar.getInstance()
            c.set(currentYear, currentMonth, day.coerceIn(1, 28), 14, 30)
            return c.timeInMillis
        }

        // 1. Personal Demo User Profile
        _userProfile.value = UserProfile(
            name = "Shrusti",
            email = "shrusti@example.com",
            monthlyIncome = 25000.0,
            typicalExpenses = 16400.0,
            currentSavings = 12000.0,
            financialGoal = "Save money & Build Emergency Fund",
            usualSavings = 5000.0,
            preferredCurrency = "INR (₹)",
            profession = ProfessionType.GENERAL,
            hasFamilyProfile = true,
            isDemoUser = true,
            isOnboarded = true
        )
        _isAuthenticated.value = true

        // 2. Personal Demo Transactions: ₹25k income, ₹16,400 expenses
        val demoTransactions = listOf(
            TransactionEntity(
                amount = 20000.0,
                type = TransactionType.INCOME.name,
                category = Category.SALARY.displayName,
                description = "Monthly College Stipend / Internship Salary",
                paymentMethod = PaymentMethod.BANK_TRANSFER.displayName,
                date = getDate(1)
            ),
            TransactionEntity(
                amount = 5000.0,
                type = TransactionType.INCOME.name,
                category = Category.FREELANCE.displayName,
                description = "Web/AI Development Project Milestone",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(8)
            ),
            // Food ₹3,200
            TransactionEntity(
                amount = 1800.0,
                type = TransactionType.EXPENSE.name,
                category = Category.FOOD.displayName,
                description = "Monthly Groceries & Hostel Mess Stash",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(3)
            ),
            TransactionEntity(
                amount = 850.0,
                type = TransactionType.EXPENSE.name,
                category = Category.FOOD.displayName,
                description = "Campus Cafeteria & Coffee with Friends",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(7)
            ),
            TransactionEntity(
                amount = 550.0,
                type = TransactionType.EXPENSE.name,
                category = Category.FOOD.displayName,
                description = "Weekend Dinner on Swiggy",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(12)
            ),
            // Transport ₹1,500
            TransactionEntity(
                amount = 1000.0,
                type = TransactionType.EXPENSE.name,
                category = Category.TRANSPORT.displayName,
                description = "Metro Smart Card Monthly Pass Recharge",
                paymentMethod = PaymentMethod.CARD.displayName,
                date = getDate(2)
            ),
            TransactionEntity(
                amount = 500.0,
                type = TransactionType.EXPENSE.name,
                category = Category.TRANSPORT.displayName,
                description = "Auto Rickshaw Travel to Campus Lab",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(9)
            ),
            // Education ₹2,500
            TransactionEntity(
                amount = 1500.0,
                type = TransactionType.EXPENSE.name,
                category = Category.EDUCATION.displayName,
                description = "Semester 3 CSE Core Textbooks & Lab Kits",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(4)
            ),
            TransactionEntity(
                amount = 1000.0,
                type = TransactionType.EXPENSE.name,
                category = Category.EDUCATION.displayName,
                description = "AI/ML Online Certification Access",
                paymentMethod = PaymentMethod.CARD.displayName,
                date = getDate(11)
            ),
            // Shopping ₹2,000
            TransactionEntity(
                amount = 1450.0,
                type = TransactionType.EXPENSE.name,
                category = Category.SHOPPING.displayName,
                description = "College Casuals & Sneakers at Zudio",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(6)
            ),
            TransactionEntity(
                amount = 550.0,
                type = TransactionType.EXPENSE.name,
                category = Category.SHOPPING.displayName,
                description = "USB-C Hub & Coding Notebooks",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(14)
            ),
            // Bills ₹2,200
            TransactionEntity(
                amount = 1200.0,
                type = TransactionType.EXPENSE.name,
                category = Category.BILLS.displayName,
                description = "Airtel Fiber Broadband & Mobile Recharge",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(5)
            ),
            TransactionEntity(
                amount = 1000.0,
                type = TransactionType.EXPENSE.name,
                category = Category.BILLS.displayName,
                description = "Hostel Electricity & Maintenance Share",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(10)
            ),
            // Entertainment ₹1,200
            TransactionEntity(
                amount = 750.0,
                type = TransactionType.EXPENSE.name,
                category = Category.ENTERTAINMENT.displayName,
                description = "IMAX Movie Night with Batchmates",
                paymentMethod = PaymentMethod.UPI.displayName,
                date = getDate(13)
            ),
            TransactionEntity(
                amount = 450.0,
                type = TransactionType.EXPENSE.name,
                category = Category.ENTERTAINMENT.displayName,
                description = "Spotify Student & YouTube Premium Subscription",
                paymentMethod = PaymentMethod.CARD.displayName,
                date = getDate(15)
            )
        )
        transactionDao.insertAll(demoTransactions)

        // 3. Personal Category Budgets
        val demoBudgets = listOf(
            BudgetEntity(category = Category.FOOD.displayName, monthlyLimit = 4000.0),
            BudgetEntity(category = Category.TRANSPORT.displayName, monthlyLimit = 2000.0),
            BudgetEntity(category = Category.EDUCATION.displayName, monthlyLimit = 3000.0),
            BudgetEntity(category = Category.SHOPPING.displayName, monthlyLimit = 2500.0),
            BudgetEntity(category = Category.BILLS.displayName, monthlyLimit = 2500.0),
            BudgetEntity(category = Category.ENTERTAINMENT.displayName, monthlyLimit = 1500.0)
        )
        budgetDao.insertAll(demoBudgets)

        // 4. Personal Savings Goals
        val demoGoals = listOf(
            SavingsGoalEntity(
                name = "New Coding Laptop (M-Series / RTX)",
                targetAmount = 70000.0,
                currentAmount = 25000.0,
                targetDate = "June 2027",
                category = "Gadget",
                iconEmoji = "💻"
            ),
            SavingsGoalEntity(
                name = "Emergency Buffer Fund",
                targetAmount = 30000.0,
                currentAmount = 12000.0,
                targetDate = "December 2026",
                category = "Security",
                iconEmoji = "🛡️"
            )
        )
        savingsGoalDao.insertAll(demoGoals)

        // 5. Family Profile: Sharma Family (₹50k income, 4 members)
        _familyProfile.value = FamilyProfile(
            familyName = "Sharma Family",
            memberCount = 4,
            primaryGoal = "Children's Higher Education",
            targetMonthlySavings = 10000.0,
            emergencyFundMonths = 6,
            emergencyFundTarget = 150000.0,
            currentEmergencyFund = 65000.0
        )

        // 6. Family Members
        val demoFamilyMembers = listOf(
            FamilyMemberEntity(
                name = "Rajesh Sharma",
                relationship = "Father / Primary Earner",
                ageGroup = "Adult (44)",
                monthlyIncome = 30000.0,
                contribution = 25000.0,
                responsibility = "Housing Rent, Electricity, Transportation"
            ),
            FamilyMemberEntity(
                name = "Pooja Sharma",
                relationship = "Mother / Co-Earner",
                ageGroup = "Adult (41)",
                monthlyIncome = 15000.0,
                contribution = 12000.0,
                responsibility = "Groceries, Children's Education & Healthcare"
            ),
            FamilyMemberEntity(
                name = "Aarav Sharma",
                relationship = "Elder Son (College)",
                ageGroup = "Young Adult (19)",
                monthlyIncome = 5000.0,
                contribution = 3000.0,
                responsibility = "Internet/Broadband & Academic Books"
            ),
            FamilyMemberEntity(
                name = "Ananya Sharma",
                relationship = "Daughter (School)",
                ageGroup = "Child (14)",
                monthlyIncome = 0.0,
                contribution = 0.0,
                responsibility = "Schooling & Savings Habit"
            )
        )
        familyDao.insertMembers(demoFamilyMembers)

        // 7. Family Expenses (Total ~ ₹30,000)
        val demoFamilyExpenses = listOf(
            FamilyExpenseEntity(
                amount = 10000.0,
                category = "Housing / Rent",
                paidBy = "Rajesh Sharma",
                familyMember = "All Household",
                paymentMethod = "Bank Transfer",
                isEssential = true,
                note = "Monthly apartment rent paid to landlord",
                date = getDate(1)
            ),
            FamilyExpenseEntity(
                amount = 5800.0,
                category = "Groceries",
                paidBy = "Pooja Sharma",
                familyMember = "All Household",
                paymentMethod = "UPI",
                isEssential = true,
                note = "Monthly grains, pulses, dairy & vegetables from DMart",
                date = getDate(4)
            ),
            FamilyExpenseEntity(
                amount = 2200.0,
                category = "Electricity & Water",
                paidBy = "Rajesh Sharma",
                familyMember = "All Household",
                paymentMethod = "UPI",
                isEssential = true,
                note = "BESCOM state electricity bill & water dues",
                date = getDate(7)
            ),
            FamilyExpenseEntity(
                amount = 4500.0,
                category = "Education",
                paidBy = "Pooja Sharma",
                familyMember = "Ananya & Aarav",
                paymentMethod = "UPI",
                isEssential = true,
                note = "Quarterly tuition fee & exam coaching materials",
                date = getDate(10)
            ),
            FamilyExpenseEntity(
                amount = 1800.0,
                category = "Healthcare",
                paidBy = "Pooja Sharma",
                familyMember = "Grandparents & Family",
                paymentMethod = "Card",
                isEssential = true,
                note = "Monthly routine diabetic medicines & health check",
                date = getDate(12)
            ),
            FamilyExpenseEntity(
                amount = 2500.0,
                category = "Transportation",
                paidBy = "Rajesh Sharma",
                familyMember = "Rajesh",
                paymentMethod = "UPI",
                isEssential = true,
                note = "Two-wheeler fuel & metro smart card recharges",
                date = getDate(14)
            ),
            FamilyExpenseEntity(
                amount = 1200.0,
                category = "Communication",
                paidBy = "Aarav Sharma",
                familyMember = "All Household",
                paymentMethod = "UPI",
                isEssential = true,
                note = "Fiber broadband unlimited connection for family study",
                date = getDate(16)
            ),
            FamilyExpenseEntity(
                amount = 2000.0,
                category = "Family Events & Dining",
                paidBy = "Rajesh Sharma",
                familyMember = "All Household",
                paymentMethod = "UPI",
                isEssential = false,
                note = "Weekend family dinner celebration & sweets",
                date = getDate(18)
            )
        )
        familyDao.insertExpenses(demoFamilyExpenses)

        // 8. Family Budgets (with Groceries reaching 83% warning state as prompt specifies)
        val demoFamilyBudgets = listOf(
            FamilyBudgetEntity(category = "Housing / Rent", monthlyLimit = 10000.0),
            FamilyBudgetEntity(category = "Groceries", monthlyLimit = 7000.0), // ₹5,800 spent -> 83% warning!
            FamilyBudgetEntity(category = "Education", monthlyLimit = 5000.0), // ₹4,500 spent -> 90%
            FamilyBudgetEntity(category = "Electricity & Water", monthlyLimit = 3000.0),
            FamilyBudgetEntity(category = "Healthcare", monthlyLimit = 2500.0),
            FamilyBudgetEntity(category = "Transportation", monthlyLimit = 3000.0),
            FamilyBudgetEntity(category = "Communication", monthlyLimit = 1500.0),
            FamilyBudgetEntity(category = "Family Events & Dining", monthlyLimit = 3000.0)
        )
        familyDao.insertBudgets(demoFamilyBudgets)

        // 9. Family Savings Goals (Children's Education ₹2L / ₹5L as prompt specifies)
        val demoFamilyGoals = listOf(
            FamilyGoalEntity(
                name = "Children's Higher Education",
                targetAmount = 500000.0,
                currentAmount = 200000.0, // 40% complete
                targetDate = "May 2028",
                monthlyContribution = 5000.0,
                iconEmoji = "🎓"
            ),
            FamilyGoalEntity(
                name = "Family Emergency Shield",
                targetAmount = 150000.0,
                currentAmount = 65000.0, // 43% complete
                targetDate = "December 2027",
                monthlyContribution = 3000.0,
                iconEmoji = "🛡️"
            ),
            FamilyGoalEntity(
                name = "Home Renovation & Solar System",
                targetAmount = 100000.0,
                currentAmount = 30000.0,
                targetDate = "October 2027",
                monthlyContribution = 2000.0,
                iconEmoji = "🏠"
            )
        )
        familyDao.insertGoals(demoFamilyGoals)
    }
}
