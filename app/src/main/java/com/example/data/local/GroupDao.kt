package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.GroupEntity
import kotlinx.coroutines.flow.Flow

/**
 * Reactive Room DAO for Personal (Self) and shared Friends expense tracker groups.
 */
@Dao
interface GroupDao {

    @Query("SELECT * FROM expense_groups ORDER BY isPersonal DESC, createdAt DESC")
    fun observeAllGroups(): Flow<List<GroupEntity>>

    @Query("SELECT * FROM expense_groups WHERE id = :id LIMIT 1")
    suspend fun getGroupById(id: Long): GroupEntity?

    @Query("SELECT * FROM expense_groups WHERE joinCode = :joinCode LIMIT 1")
    suspend fun findByJoinCode(joinCode: String): GroupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: GroupEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(groups: List<GroupEntity>)

    @Update
    suspend fun updateGroup(group: GroupEntity)

    @Query("UPDATE expense_groups SET membersCsv = :membersCsv WHERE id = :id")
    suspend fun updateMembers(id: Long, membersCsv: String)

    @Query("UPDATE expense_groups SET membersCsv = :membersCsv, memberContactsJson = :memberContactsJson WHERE id = :id")
    suspend fun updateMemberContacts(id: Long, membersCsv: String, memberContactsJson: String)

    @Query("UPDATE expense_groups SET currency = :currency WHERE id = :id")
    suspend fun updateCurrency(id: Long, currency: String)

    @Query("DELETE FROM expense_groups WHERE id = :id")
    suspend fun deleteGroupById(id: Long)

    @Query("SELECT COUNT(*) FROM expense_groups")
    suspend fun countGroups(): Int
}
