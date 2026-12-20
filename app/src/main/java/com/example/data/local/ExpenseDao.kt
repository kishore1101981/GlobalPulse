package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ExpenseEntity
import kotlinx.coroutines.flow.Flow

/**
 * Reactive Room DAO for local-first expenses across personal & friend group trackers.
 */
@Dao
interface ExpenseDao {

    @Query("SELECT * FROM expenses WHERE isArchived = 0 ORDER BY createdAt DESC")
    fun observeActiveExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY createdAt DESC")
    fun observeAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT COALESCE(SUM(homeAmount), 0.0) FROM expenses WHERE createdAt >= :startOfDayMillis")
    fun observeDailyTotal(startOfDayMillis: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(homeAmount), 0.0) FROM expenses WHERE createdAt >= :startOfDayMillis")
    suspend fun getDailyTotalOnce(startOfDayMillis: Long): Double

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(expenses: List<ExpenseEntity>)

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Query("UPDATE expenses SET isArchived = :archived WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean)

    @Query("UPDATE expenses SET isSplit = :isSplit, splitWithCsv = :splitWithCsv WHERE id = :id")
    suspend fun updateSplit(id: Long, isSplit: Boolean, splitWithCsv: String)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM expenses WHERE groupId = :groupId")
    suspend fun deleteByGroupId(groupId: Long)

    @Query("SELECT COUNT(*) FROM expenses")
    suspend fun countAll(): Int
}
