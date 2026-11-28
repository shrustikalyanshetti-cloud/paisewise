package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.Category
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionType
import com.example.data.repository.AuthResult
import com.example.data.repository.OnboardingMemberDraft
import com.example.data.repository.PaisaWiseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repository: PaisaWiseRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        val prefs = context.getSharedPreferences("paisawise_test_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = PaisaWiseRepository(
            transactionDao = db.transactionDao(),
            budgetDao = db.budgetDao(),
            savingsGoalDao = db.savingsGoalDao(),
            familyDao = db.familyDao(),
            userDao = db.userDao(),
            prefs = prefs
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun testNewUserHasZeroHardcodedDataAndPersistsOwnDataAcrossUsers() = runBlocking {
        // 1. Register User A -> starts completely empty with zero Sharma Family or demo records
        val regA = repository.register(
            name = "Aarav Kalyanshetti",
            email = "aarav@example.com",
            password = "password123"
        )
        assertTrue(regA is AuthResult.Success)
        assertEquals(0, repository.allTransactions.first().size)
        assertEquals(0, repository.allBudgets.first().size)
        assertEquals(0, repository.allGoals.first().size)
        assertEquals(0, repository.allFamilyMembers.first().size)
        assertEquals(0, repository.allFamilyExpenses.first().size)
        val initialFamily = repository.familyProfile.first()
        assertFalse(initialFamily.isCreated)
        assertEquals("", initialFamily.familyName)

        // 2. Complete onboarding with custom Family Name & members
        repository.completeOnboarding(
            fullName = "Aarav Kalyanshetti",
            goal = "Build emergency fund",
            income = 40000.0,
            monthlyBudget = 25000.0,
            emergencyTarget = 120000.0,
            familyName = "Kalyanshetti Family",
            initialMembers = listOf(
                OnboardingMemberDraft("Aarav", "Self", 40000.0),
                OnboardingMemberDraft("Meera", "Spouse", 30000.0)
            )
        )

        val onboardedUser = repository.userProfile.first()
        assertTrue(onboardedUser.isOnboarded)
        assertEquals("Aarav Kalyanshetti", onboardedUser.name)
        assertEquals(40000.0, onboardedUser.monthlyIncome, 0.01)

        val onboardedFamily = repository.familyProfile.first()
        assertTrue(onboardedFamily.isCreated)
        assertEquals("Kalyanshetti Family", onboardedFamily.familyName)
        assertEquals(2, repository.allFamilyMembers.first().size)

        // 3. Add user-created transaction & budget
        repository.addTransaction(
            amount = 850.0,
            type = TransactionType.EXPENSE,
            category = Category.FOOD,
            description = "Groceries",
            paymentMethod = PaymentMethod.UPI,
            isEssential = true,
            note = "Weekly veggies"
        )
        repository.setBudget(Category.FOOD, 5000.0)
        repository.addSavingsGoal(
            name = "Emergency Reserve",
            targetAmount = 100000.0,
            currentAmount = 10000.0,
            targetDate = "Dec 2027"
        )

        val txsA = repository.allTransactions.first()
        assertEquals(1, txsA.size)
        assertEquals(850.0, txsA.first().amount, 0.01)
        assertEquals("Weekly veggies", txsA.first().note)
        assertEquals(1, repository.allBudgets.first().size)
        assertEquals(1, repository.allGoals.first().size)

        // 4. Logout & register User B -> strict isolation (zero User A data)
        repository.logout()
        val regB = repository.register(
            name = "Priya Nair",
            email = "priya@example.com",
            password = "secret99"
        )
        assertTrue(regB is AuthResult.Success)
        assertEquals(0, repository.allTransactions.first().size)
        assertEquals(0, repository.allBudgets.first().size)
        assertEquals(0, repository.allGoals.first().size)
        assertEquals(0, repository.allFamilyMembers.first().size)
        assertFalse(repository.familyProfile.first().isCreated)
        assertEquals("", repository.familyProfile.first().familyName)

        // 5. Enter explicit Demo Mode -> loads isolated Sample Household (Demo)
        repository.seedDemoData()
        val demoProfile = repository.userProfile.first()
        assertTrue(demoProfile.isDemoUser)
        assertEquals("Sample Household (Demo)", repository.familyProfile.first().familyName)
        assertTrue(repository.allTransactions.first().isNotEmpty())

        // 6. Wrong password check & re-login User A -> User A data remains intact
        repository.logout()
        val badLogin = repository.login("aarav@example.com", "wrongpass")
        assertTrue(badLogin is AuthResult.Error)

        val reloginA = repository.login("aarav@example.com", "password123")
        assertTrue(reloginA is AuthResult.Success)
        val restoredUserA = repository.userProfile.first()
        assertFalse(restoredUserA.isDemoUser)
        assertEquals("Kalyanshetti Family", repository.familyProfile.first().familyName)
        assertEquals(1, repository.allTransactions.first().size)
        assertEquals(850.0, repository.allTransactions.first().first().amount, 0.01)
        assertNotNull(repository.restoreSession())
    }
}
