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
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyDao {

    // Members
    @Query("SELECT * FROM family_members")
    fun getAllMembers(): Flow<List<FamilyMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: FamilyMemberEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<FamilyMemberEntity>)

    @Update
    suspend fun updateMember(member: FamilyMemberEntity)

    @Delete
    suspend fun deleteMember(member: FamilyMemberEntity)

    @Query("DELETE FROM family_members WHERE id = :id")
    suspend fun deleteMemberById(id: Long)

    @Query("DELETE FROM family_members")
    suspend fun clearMembers()

    // Expenses
    @Query("SELECT * FROM family_expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<FamilyExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: FamilyExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<FamilyExpenseEntity>)

    @Update
    suspend fun updateExpense(expense: FamilyExpenseEntity)

    @Delete
    suspend fun deleteExpense(expense: FamilyExpenseEntity)

    @Query("DELETE FROM family_expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: Long)

    @Query("DELETE FROM family_expenses")
    suspend fun clearExpenses()

    // Budgets
    @Query("SELECT * FROM family_budgets")
    fun getAllBudgets(): Flow<List<FamilyBudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: FamilyBudgetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudgets(budgets: List<FamilyBudgetEntity>)

    @Update
    suspend fun updateBudget(budget: FamilyBudgetEntity)

    @Delete
    suspend fun deleteBudget(budget: FamilyBudgetEntity)

    @Query("DELETE FROM family_budgets WHERE id = :id")
    suspend fun deleteBudgetById(id: Long)

    @Query("DELETE FROM family_budgets")
    suspend fun clearBudgets()

    // Goals
    @Query("SELECT * FROM family_goals")
    fun getAllGoals(): Flow<List<FamilyGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: FamilyGoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<FamilyGoalEntity>)

    @Update
    suspend fun updateGoal(goal: FamilyGoalEntity)

    @Delete
    suspend fun deleteGoal(goal: FamilyGoalEntity)

    @Query("DELETE FROM family_goals WHERE id = :id")
    suspend fun deleteGoalById(id: Long)

    @Query("DELETE FROM family_goals")
    suspend fun clearGoals()
}
