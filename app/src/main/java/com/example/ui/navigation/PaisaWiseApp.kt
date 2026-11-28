package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SpaceDashboard
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.PaisaWiseBrandLogo
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BlindSpotsScreen
import com.example.ui.screens.BudgetScreen
import com.example.ui.screens.ChallengesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FamilyFinanceScreen
import com.example.ui.screens.FutureSimulatorScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.LearnMoneyScreen
import com.example.ui.screens.MonthlyReportDialog
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SavingsGoalsScreen
import com.example.ui.screens.StressTestScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Navy900
import com.example.ui.theme.NavyPrimary
import com.example.ui.viewmodel.NavGroup
import com.example.ui.viewmodel.PaisaWiseViewModel
import com.example.ui.viewmodel.Screen
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class AppNavItem(
    val screen: Screen,
    val icon: ImageVector,
    val label: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaisaWiseApp(
    viewModel: PaisaWiseViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val filteredTransactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedTypeFilter by viewModel.selectedTypeFilter.collectAsStateWithLifecycle()
    val selectedCatFilter by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val selectedPayFilter by viewModel.selectedPaymentFilter.collectAsStateWithLifecycle()
    val allBudgets by viewModel.allBudgets.collectAsStateWithLifecycle()
    val allGoals by viewModel.allGoals.collectAsStateWithLifecycle()

    // Family states
    val familyDashboardState by viewModel.familyDashboardState.collectAsStateWithLifecycle()

    // Future Simulator states
    val futureProjection by viewModel.futureProjection.collectAsStateWithLifecycle()
    val simulatorHorizon by viewModel.simulatorHorizon.collectAsStateWithLifecycle()
    val simulatorAge by viewModel.simulatorAge.collectAsStateWithLifecycle()
    val simulatorMonthlySavings by viewModel.simulatorMonthlySavings.collectAsStateWithLifecycle()
    val whatIfScenarios by viewModel.whatIfScenarios.collectAsStateWithLifecycle()
    val selectedWhatIf by viewModel.selectedWhatIf.collectAsStateWithLifecycle()

    // Blind spots and Invisible money
    val blindSpots by viewModel.blindSpots.collectAsStateWithLifecycle()
    val invisibleMoneyReport by viewModel.invisibleMoneyReport.collectAsStateWithLifecycle()

    // Emergency stress test & domino
    val stressTestResult by viewModel.stressTestResult.collectAsStateWithLifecycle()
    val selectedStressScenario by viewModel.selectedStressScenario.collectAsStateWithLifecycle()
    val dominoScenarios by viewModel.dominoScenarios.collectAsStateWithLifecycle()
    val selectedDominoIndex by viewModel.selectedDominoIndex.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()

    // Challenges
    val familyChallenges = viewModel.familyChallenges
    val selectedChallengeOptionId by viewModel.selectedChallengeOptionId.collectAsStateWithLifecycle()

    // Quiz states
    val quizIndex by viewModel.currentQuizIndex.collectAsStateWithLifecycle()
    val quizSelectedAnswer by viewModel.selectedQuizAnswer.collectAsStateWithLifecycle()
    val isQuizAnswerSubmitted by viewModel.isQuizAnswerSubmitted.collectAsStateWithLifecycle()
    val quizScore by viewModel.quizScore.collectAsStateWithLifecycle()
    val isQuizCompleted by viewModel.isQuizCompleted.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var showMonthlyReportModal by remember { mutableStateOf(false) }

    // Listen for ViewModel snackbar events
    LaunchedEffect(Unit) {
        viewModel.messageEvent.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Android System BackHandler: When in a sub-screen, return to Dashboard!
    BackHandler(enabled = currentScreen != Screen.DASHBOARD && currentScreen != Screen.LANDING) {
        if (!viewModel.navigateBack()) {
            viewModel.navigateTo(Screen.DASHBOARD)
        }
    }

    // Unauthenticated landing / auth / onboarding screens
    when (currentScreen) {
        Screen.LANDING -> {
            LandingScreen(
                onGetStarted = { viewModel.navigateTo(Screen.AUTH) },
                onExploreDemo = { viewModel.continueAsDemoUser() }
            )
            return
        }
        Screen.AUTH -> {
            AuthScreen(
                onLogin = { email, password -> viewModel.login(email, password) },
                onRegister = { name, email, password, income, goal ->
                    viewModel.register(name, email, password, income, goal)
                },
                onContinueAsDemo = { viewModel.continueAsDemoUser() },
                authError = authError,
                onClearError = { viewModel.clearAuthError() }
            )
            return
        }
        Screen.ONBOARDING -> {
            OnboardingScreen(
                initialName = userProfile.name,
                initialIncome = userProfile.monthlyIncome,
                initialGoal = userProfile.financialGoal,
                onComplete = { fullName, goal, inc, monthlyBudget, emergencyTarget, familyName, members ->
                    viewModel.completeOnboarding(
                        fullName = fullName,
                        goal = goal,
                        income = inc,
                        monthlyBudget = monthlyBudget,
                        emergencyTarget = emergencyTarget,
                        familyName = familyName,
                        initialMembers = members
                    )
                },
                onSkip = { viewModel.skipOnboarding() }
            )
            return
        }
        else -> {
            // Main app flow
        }
    }

    // Mobile bottom navigation bar items (5 primary tabs)
    val bottomBarItems = listOf(
        AppNavItem(Screen.DASHBOARD, Icons.Default.SpaceDashboard, "Home"),
        AppNavItem(Screen.TRANSACTIONS, Icons.Default.ReceiptLong, "Transactions"),
        AppNavItem(Screen.FAMILY_FINANCE, Icons.Default.Diversity3, "Family"),
        AppNavItem(Screen.FUTURE_SIMULATOR, Icons.Default.Timeline, "Future"),
        AppNavItem(Screen.LEARN_MONEY, Icons.Default.MenuBook, "Learn")
    )

    // Wide screen rail items
    val railNavItems = listOf(
        AppNavItem(Screen.DASHBOARD, Icons.Default.SpaceDashboard, "Home"),
        AppNavItem(Screen.TRANSACTIONS, Icons.Default.ReceiptLong, "Transactions"),
        AppNavItem(Screen.FAMILY_FINANCE, Icons.Default.Diversity3, "Family"),
        AppNavItem(Screen.FUTURE_SIMULATOR, Icons.Default.Timeline, "Future"),
        AppNavItem(Screen.BLIND_SPOTS, Icons.Default.Visibility, "Blind Spots"),
        AppNavItem(Screen.STRESS_TEST, Icons.Default.CrisisAlert, "Stress Test"),
        AppNavItem(Screen.BUDGET, Icons.Default.AccountBalanceWallet, "Budget"),
        AppNavItem(Screen.SAVINGS_GOALS, Icons.Default.Savings, "Goals"),
        AppNavItem(Screen.ANALYTICS, Icons.Default.Analytics, "Analytics"),
        AppNavItem(Screen.CHALLENGES, Icons.Default.Casino, "Challenges"),
        AppNavItem(Screen.LEARN_MONEY, Icons.Default.MenuBook, "Learn"),
        AppNavItem(Screen.PROFILE, Icons.Default.Person, "Profile")
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .width(320.dp)
                    .testTag("app_navigation_drawer")
            ) {
                val drawerScroll = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(drawerScroll)
                        .padding(16.dp)
                ) {
                    // Drawer Header
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = NavyPrimary
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            PaisaWiseBrandLogo(showTagline = true)
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Indigo600),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = userProfile.name.take(1).uppercase(),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = userProfile.name,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = if (userProfile.isDemoUser) {
                                            "Sample Data – Demo Mode"
                                        } else if (dashboardState.healthScore.hasEnoughData) {
                                            "Health Score: ${dashboardState.healthScore.overallScore}/100"
                                        } else {
                                            "Personal Space"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(color = EmeraldGreen)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Group 1: MAIN
                    Text(
                        text = "MAIN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                    listOf(
                        Screen.DASHBOARD,
                        Screen.TRANSACTIONS,
                        Screen.FAMILY_FINANCE,
                        Screen.BUDGET,
                        Screen.SAVINGS_GOALS,
                        Screen.ANALYTICS
                    ).forEach { scr ->
                        val isSelected = currentScreen == scr
                        NavigationDrawerItem(
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(scr.icon, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(scr.title, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                }
                            },
                            selected = isSelected,
                            onClick = {
                                viewModel.navigateTo(scr)
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier
                                .padding(vertical = 2.dp)
                                .testTag("drawer_item_${scr.name}"),
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    // Group 2: INTELLIGENCE
                    Text(
                        text = "INTELLIGENCE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                    listOf(
                        Screen.FUTURE_SIMULATOR,
                        Screen.BLIND_SPOTS,
                        Screen.STRESS_TEST
                    ).forEach { scr ->
                        val isSelected = currentScreen == scr
                        NavigationDrawerItem(
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(scr.icon, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(scr.title, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                }
                            },
                            selected = isSelected,
                            onClick = {
                                viewModel.navigateTo(scr)
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier
                                .padding(vertical = 2.dp)
                                .testTag("drawer_item_${scr.name}"),
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    // Group 3: LEARN
                    Text(
                        text = "LEARN & PRACTICE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                    listOf(
                        Screen.LEARN_MONEY,
                        Screen.CHALLENGES,
                        Screen.QUIZ
                    ).forEach { scr ->
                        val isSelected = currentScreen == scr
                        NavigationDrawerItem(
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(scr.icon, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(scr.title, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                }
                            },
                            selected = isSelected,
                            onClick = {
                                viewModel.navigateTo(scr)
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier
                                .padding(vertical = 2.dp)
                                .testTag("drawer_item_${scr.name}"),
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    // Group 4: ACCOUNT
                    NavigationDrawerItem(
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(Screen.PROFILE.icon, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(Screen.PROFILE.title, fontWeight = if (currentScreen == Screen.PROFILE) FontWeight.Bold else FontWeight.Normal)
                            }
                        },
                        selected = currentScreen == Screen.PROFILE,
                        onClick = {
                            viewModel.navigateTo(Screen.PROFILE)
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .testTag("drawer_item_PROFILE")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Drawer footer
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleTheme() }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isDarkTheme) "Dark Mode" else "Light Mode",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                            )
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = "Toggle Theme",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 760.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("topbar_menu_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Open Navigation Menu",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        },
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PaisaWiseBrandLogo(showTagline = false)
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = currentScreen.title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        },
                        actions = {
                            // Quick button for Quiz
                            if (currentScreen != Screen.QUIZ) {
                                IconButton(
                                    onClick = { viewModel.navigateTo(Screen.QUIZ) },
                                    modifier = Modifier.testTag("topbar_quiz_btn")
                                ) {
                                    Text("🏆", fontSize = 18.sp)
                                }
                            }

                            // Theme Toggle
                            IconButton(
                                onClick = { viewModel.toggleTheme() },
                                modifier = Modifier.testTag("topbar_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = "Toggle Theme",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Profile Avatar
                            IconButton(
                                onClick = { viewModel.navigateTo(Screen.PROFILE) },
                                modifier = Modifier.testTag("topbar_profile_avatar")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(NavyPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = userProfile.name.take(1).uppercase(),
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                },
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .testTag("bottom_nav_bar")
                        ) {
                            bottomBarItems.forEach { item ->
                                val isSelected = currentScreen == item.screen
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { viewModel.navigateTo(item.screen) },
                                    icon = {
                                        Icon(item.icon, contentDescription = item.label)
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = NavyPrimary,
                                        selectedTextColor = NavyPrimary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    // Wide Screen Navigation Rail
                    if (isWideScreen) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .testTag("nav_rail")
                        ) {
                            railNavItems.forEach { item ->
                                val isSelected = currentScreen == item.screen
                                NavigationRailItem(
                                    selected = isSelected,
                                    onClick = { viewModel.navigateTo(item.screen) },
                                    icon = {
                                        Icon(item.icon, contentDescription = item.label)
                                    },
                                    label = { Text(item.label, fontSize = 10.sp) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = NavyPrimary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                        }
                    }

                    // Main Content Screen Router
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        if (userProfile.isDemoUser) {
                            Surface(
                                color = Color(0xFFFEF3C7),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("demo_mode_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Sample Data – Demo Mode",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF92400E)
                                        )
                                    )
                                    Text(
                                        text = "Exit Demo",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB45309)
                                        ),
                                        modifier = Modifier
                                            .clickable { viewModel.exitDemoMode() }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                            .testTag("exit_demo_banner_btn")
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                        when (currentScreen) {
                            Screen.DASHBOARD -> {
                                DashboardScreen(
                                    state = dashboardState,
                                    profile = userProfile,
                                    onNavigateToTransactions = { viewModel.navigateTo(Screen.TRANSACTIONS) },
                                    onNavigateToBudgets = { viewModel.navigateTo(Screen.BUDGET) },
                                    onNavigateToGoals = { viewModel.navigateTo(Screen.SAVINGS_GOALS) },
                                    onOpenMonthlyReport = { showMonthlyReportModal = true },
                                    onAddTransaction = { amount, type, cat, desc, pay, date, isEssential, note ->
                                        viewModel.addTransaction(amount, type, cat, desc, pay, date, isEssential, note)
                                    },
                                    onAddMoneyToGoal = { goal, amt ->
                                        viewModel.addMoneyToGoal(goal, amt)
                                    },
                                    onNavigateToFamilyFinance = { viewModel.navigateTo(Screen.FAMILY_FINANCE) },
                                    onNavigateToFutureSimulator = { viewModel.navigateTo(Screen.FUTURE_SIMULATOR) },
                                    onNavigateToBlindSpots = { viewModel.navigateTo(Screen.BLIND_SPOTS) },
                                    onNavigateToStressTest = { viewModel.navigateTo(Screen.STRESS_TEST) },
                                    onNavigateToChallenges = { viewModel.navigateTo(Screen.CHALLENGES) }
                                )
                            }

                            Screen.TRANSACTIONS -> {
                                TransactionsScreen(
                                    transactions = filteredTransactions,
                                    searchQuery = searchQuery,
                                    selectedType = selectedTypeFilter,
                                    selectedCategory = selectedCatFilter,
                                    selectedPayment = selectedPayFilter,
                                    onSearchChange = { viewModel.setSearchQuery(it) },
                                    onTypeFilterChange = { viewModel.setTypeFilter(it) },
                                    onCategoryFilterChange = { viewModel.setCategoryFilter(it) },
                                    onPaymentFilterChange = { viewModel.setPaymentFilter(it) },
                                    onClearFilters = { viewModel.clearFilters() },
                                    onAddTransaction = { amt, type, cat, desc, pay, date, isEssential, note ->
                                        viewModel.addTransaction(amt, type, cat, desc, pay, date, isEssential, note)
                                    },
                                    onUpdateTransaction = { viewModel.updateTransaction(it) },
                                    onDeleteTransaction = { viewModel.deleteTransaction(it) }
                                )
                            }

                            Screen.FAMILY_FINANCE -> {
                                FamilyFinanceScreen(
                                    state = familyDashboardState,
                                    onUpdateFamilyProfile = { viewModel.updateFamilyProfile(it) },
                                    onAddMember = { name, relation, ageGroup, income, contrib, resp ->
                                        viewModel.addFamilyMember(name, relation, ageGroup, income, contrib, resp)
                                    },
                                    onDeleteMember = { viewModel.deleteFamilyMember(it) },
                                    onAddExpense = { amt, cat, paidBy, member, payment, essential, note ->
                                        viewModel.addFamilyExpense(amt, cat, paidBy, member, payment, essential, note)
                                    },
                                    onDeleteExpense = { viewModel.deleteFamilyExpense(it) },
                                    onSetBudget = { cat, limit ->
                                        viewModel.setFamilyBudget(cat, limit)
                                    },
                                    onDeleteBudget = { viewModel.deleteFamilyBudget(it) },
                                    onAddGoal = { name, target, current, date, monthly, emoji ->
                                        viewModel.addFamilyGoal(name, target, current, date, monthly, emoji)
                                    },
                                    onAddMoneyToGoal = { goal, amt ->
                                        viewModel.addMoneyToFamilyGoal(goal, amt)
                                    },
                                    onDeleteGoal = { viewModel.deleteFamilyGoal(it) }
                                )
                            }

                            Screen.FUTURE_SIMULATOR -> {
                                FutureSimulatorScreen(
                                    projection = futureProjection,
                                    selectedHorizonYears = simulatorHorizon,
                                    currentAge = simulatorAge,
                                    monthlySavings = simulatorMonthlySavings,
                                    whatIfScenarios = whatIfScenarios,
                                    selectedWhatIf = selectedWhatIf,
                                    onHorizonSelected = { viewModel.setSimulatorHorizon(it) },
                                    onAgeChanged = { viewModel.setSimulatorAge(it) },
                                    onMonthlySavingsChanged = { viewModel.setSimulatorMonthlySavings(it) },
                                    onWhatIfSelected = { viewModel.selectWhatIfScenario(it) }
                                )
                            }

                            Screen.BLIND_SPOTS -> {
                                BlindSpotsScreen(
                                    blindSpots = blindSpots,
                                    invisibleMoney = invisibleMoneyReport,
                                    hasUserData = dashboardState.totalIncome > 0.0 ||
                                        dashboardState.totalExpenses > 0.0 ||
                                        filteredTransactions.isNotEmpty()
                                )
                            }

                            Screen.STRESS_TEST -> {
                                StressTestScreen(
                                    stressResult = stressTestResult,
                                    selectedScenario = selectedStressScenario,
                                    dominoScenarios = dominoScenarios,
                                    selectedDominoIndex = selectedDominoIndex,
                                    onSelectScenario = { viewModel.selectStressScenario(it) },
                                    onSelectDominoIndex = { viewModel.selectDominoScenario(it) }
                                )
                            }

                            Screen.BUDGET -> {
                                BudgetScreen(
                                    budgetsWithSpent = dashboardState.budgetsWithSpent,
                                    monthlyIncome = dashboardState.totalIncome,
                                    onSetBudget = { cat, limit ->
                                        viewModel.setBudget(cat, limit)
                                    },
                                    onDeleteBudget = { viewModel.deleteBudget(it) }
                                )
                            }

                            Screen.SAVINGS_GOALS -> {
                                SavingsGoalsScreen(
                                    goals = allGoals,
                                    onAddGoal = { name, target, current, date, cat, emoji ->
                                        viewModel.addSavingsGoal(name, target, current, date, cat, emoji)
                                    },
                                    onAddMoneyToGoal = { goal, amt ->
                                        viewModel.addMoneyToGoal(goal, amt)
                                    },
                                    onDeleteGoal = { viewModel.deleteSavingsGoal(it) }
                                )
                            }

                            Screen.ANALYTICS -> {
                                AnalyticsScreen(
                                    transactions = filteredTransactions,
                                    monthlyIncome = dashboardState.totalIncome
                                )
                            }

                            Screen.LEARN_MONEY -> {
                                LearnMoneyScreen(
                                    onNavigateToQuiz = { viewModel.navigateTo(Screen.QUIZ) }
                                )
                            }

                            Screen.CHALLENGES -> {
                                ChallengesScreen(
                                    challenges = familyChallenges,
                                    selectedOptionId = selectedChallengeOptionId,
                                    onSelectOption = { viewModel.selectChallengeOption(it) }
                                )
                            }

                            Screen.QUIZ -> {
                                QuizScreen(
                                    currentIndex = quizIndex,
                                    selectedIndex = quizSelectedAnswer,
                                    isSubmitted = isQuizAnswerSubmitted,
                                    score = quizScore,
                                    isCompleted = isQuizCompleted,
                                    onSelectOption = { viewModel.selectQuizAnswer(it) },
                                    onSubmitAnswer = { viewModel.submitQuizAnswer() },
                                    onNextQuestion = { viewModel.nextQuizQuestion() },
                                    onRetakeQuiz = { viewModel.retakeQuiz() }
                                )
                            }

                            Screen.PROFILE -> {
                                ProfileScreen(
                                    profile = userProfile,
                                    isDarkTheme = isDarkTheme,
                                    onToggleTheme = { viewModel.toggleTheme() },
                                    onUpdateProfile = { viewModel.updateProfile(it) },
                                    onResetDemoData = { viewModel.resetDemoData() },
                                    onEnterDemoMode = { viewModel.continueAsDemoUser() },
                                    onExitDemoMode = { viewModel.exitDemoMode() },
                                    onLogout = { viewModel.logout() },
                                    onUpdateProfession = { viewModel.updateProfession(it) }
                                )
                            }

                            else -> {}
                        }
                        }
                    }
                }
            }
        }
    }

    // Monthly Report Modal
    if (showMonthlyReportModal) {
        val report = remember(dashboardState) { viewModel.generateMonthlyReport() }
        MonthlyReportDialog(
            report = report,
            onDismiss = { showMonthlyReportModal = false }
        )
    }
}
