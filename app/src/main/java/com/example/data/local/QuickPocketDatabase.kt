package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ExpenseEntity
import com.example.data.model.GroupEntity

/**
 * Singleton offline SQLite database storing QuickPocket multi-group trackers and expenses.
 */
@Database(
    entities = [GroupEntity::class, ExpenseEntity::class],
    version = 2,
    exportSchema = false
)
abstract class QuickPocketDatabase : RoomDatabase() {
    abstract fun groupDao(): GroupDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var instance: QuickPocketDatabase? = null

        fun getInstance(context: Context): QuickPocketDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuickPocketDatabase::class.java,
                    "quickpocket.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
