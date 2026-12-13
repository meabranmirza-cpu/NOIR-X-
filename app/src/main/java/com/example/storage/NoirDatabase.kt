package com.example.storage

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "notification_history")
data class NotificationHistoryEntity(
    @PrimaryKey val notificationKey: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val body: String,
    val timestampMs: Long
)

@Entity(tableName = "assistant_messages")
data class AssistantMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val role: String,
    val text: String,
    val timestampMs: Long
)

@Dao
interface NotificationHistoryDao {
    @Query("SELECT * FROM notification_history ORDER BY timestampMs DESC LIMIT 200")
    fun observeAll(): Flow<List<NotificationHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<NotificationHistoryEntity>)

    @Query("DELETE FROM notification_history WHERE notificationKey = :key")
    suspend fun deleteByKey(key: String)

    @Query("DELETE FROM notification_history")
    suspend fun clearAll()
}

@Dao
interface AssistantMessageDao {
    @Query("SELECT * FROM assistant_messages ORDER BY timestampMs ASC, id ASC")
    fun observeMessages(): Flow<List<AssistantMessageEntity>>

    @Insert
    suspend fun insert(message: AssistantMessageEntity): Long

    @Query("DELETE FROM assistant_messages")
    suspend fun clearAll()
}

@Database(
    entities = [NotificationHistoryEntity::class, AssistantMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NoirDatabase : RoomDatabase() {
    abstract fun notificationHistoryDao(): NotificationHistoryDao
    abstract fun assistantMessageDao(): AssistantMessageDao

    companion object {
        @Volatile
        private var INSTANCE: NoirDatabase? = null

        fun getInstance(context: Context): NoirDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoirDatabase::class.java,
                    "noirx_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
