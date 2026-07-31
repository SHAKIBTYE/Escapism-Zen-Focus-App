package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.TypeConverter
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val time: String, // HH:MM 24-hour
    val durationMin: Int, // custom or presets: 15, 30, 45, 60, 90, 120
    val priority: String = "medium", // high, medium, low
    val date: String, // YYYY-MM-DD
    val completed: Boolean = false,
    val skipped: Boolean = false,
    val skipReason: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long = 0L,
    val isOnline: Boolean = false,
    val onlineAllowedApps: Set<String> = emptySet(),
    val recurrenceRule: String? = null // nullable for future recurrence support
)

class SetStringConverter {
    @TypeConverter
    fun fromSet(set: Set<String>?): String {
        return set?.joinToString(",") ?: ""
    }

    @TypeConverter
    fun toSet(str: String?): Set<String> {
        if (str.isNullOrBlank()) return emptySet()
        return str.split(",").filter { it.isNotBlank() }.toSet()
    }
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY date ASC, time ASC")
    fun getAllTasksFlow(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY time ASC")
    fun getTasksForDateFlow(date: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC, time ASC")
    fun getTasksBetweenDatesFlow(startDate: String, endDate: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: String): TaskEntity?

    @Query("SELECT * FROM tasks WHERE completed = 1")
    fun getCompletedTasksFlow(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE completed = 0 AND skipped = 0")
    suspend fun getActiveTasks(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)
}

