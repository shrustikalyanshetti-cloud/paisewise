package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.FamilyBudgetEntity
import com.example.data.model.FamilyExpenseEntity
import com.example.data.model.FamilyGoalEntity
import com.example.data.model.FamilyMemberEntity
import com.example.data.model.FamilyProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyDao {

    // Family Profile
    @Query("SELECT * FROM family_profiles WHERE userId = :userId LIMIT 1")
    fun getFamilyProfile(userId: String): Flow<FamilyProfileEntity?>

    @Query("SELECT * FROM family_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getFamilyProfileOnce(userId: String): FamilyProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFamilyProfile(profile: FamilyProfileEntity)

    @Query("DELETE FROM family_profiles WHERE userId = :userId")
    suspend fun clearFamilyProfile(userId: String)

    // Members
    @Query("SELECT * FROM family_members WHERE userId = :userId")
    fun getAllMembers(userId: String): Flow<List<FamilyMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: FamilyMemberEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<FamilyMemberEntity>)

    @Update
    suspend fun updateMember(member: FamilyMemberEntity)

    @Delete
    suspend fun deleteMember(member: FamilyMemberEntity)

    @Query("DELETE FROM family_members WHERE id = :id AND userId = :userId")
    suspend fun deleteMemberById(id: Long, userId: String)

    @Query("DELETE FROM family_members WHERE userId = :userId")
    suspend fun clearMembers(userId: String)

    // Expenses
    @Query("SELECT * FROM family_expenses WHERE userId = :userId ORDER BY date DESC, id DESC")
    fun getAllExpenses(userId: String): Flow<List<FamilyExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: FamilyExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<FamilyExpenseEntity>)

    @Update
    suspend fun updateExpense(expense: FamilyExpenseEntity)

    @Delete
    suspend fun deleteExpense(expense: FamilyExpenseEntity)

    @Query("DELETE FROM family_expenses WHERE id = :id AND userId = :userId")
    suspend fun deleteExpenseById(id: Long, userId: String)

    @Query("DELETE FROM family_expenses WHERE userId = :userId")
    suspend fun clearExpenses(userId: String)

    // Budgets
    @Query("SELECT * FROM family_budgets WHERE userId = :userId")
    fun getAllBudgets(userId: String): Flow<List<FamilyBudgetEntity>>

    @Query("SELECT * FROM family_budgets WHERE userId = :userId AND category = :category LIMIT 1")
    suspend fun getBudgetForCategory(userId: String, category: String): FamilyBudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: FamilyBudgetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudgets(budgets: List<FamilyBudgetEntity>)

    @Update
    suspend fun updateBudget(budget: FamilyBudgetEntity)

    @Delete
    suspend fun deleteBudget(budget: FamilyBudgetEntity)

    @Query("DELETE FROM family_budgets WHERE id = :id AND userId = :userId")
    suspend fun deleteBudgetById(id: Long, userId: String)

    @Query("DELETE FROM family_budgets WHERE userId = :userId")
    suspend fun clearBudgets(userId: String)

    // Goals
    @Query("SELECT * FROM family_goals WHERE userId = :userId")
    fun getAllGoals(userId: String): Flow<List<FamilyGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: FamilyGoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<FamilyGoalEntity>)

    @Update
    suspend fun updateGoal(goal: FamilyGoalEntity)

    @Delete
    suspend fun deleteGoal(goal: FamilyGoalEntity)

    @Query("DELETE FROM family_goals WHERE id = :id AND userId = :userId")
    suspend fun deleteGoalById(id: Long, userId: String)

    @Query("DELETE FROM family_goals WHERE userId = :userId")
    suspend fun clearGoals(userId: String)
}
