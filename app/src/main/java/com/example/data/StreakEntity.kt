package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "streaks")
data class StreakEntity(
    @PrimaryKey
    val date: String, // YYYY-MM-DD
    val currentStreakDays: Int = 1,
    val bestStreakDays: Int = 1,
    val totalFocusMin: Int = 0,
    val tasksCompleted: Int = 0,
    val readingSessionsCompleted: Int = 0,
    val isStreakActive: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Dao
interface StreakDao {
    @Query("SELECT * FROM streaks ORDER BY date DESC")
    fun getAllStreaksFlow(): Flow<List<StreakEntity>>

    @Query("SELECT * FROM streaks ORDER BY date DESC LIMIT 1")
    fun getLatestStreakFlow(): Flow<StreakEntity?>

    @Query("SELECT * FROM streaks WHERE date = :date LIMIT 1")
    suspend fun getStreakForDate(date: String): StreakEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStreak(streak: StreakEntity)

    @Update
    suspend fun updateStreak(streak: StreakEntity)

    @Delete
    suspend fun deleteStreak(streak: StreakEntity)
}
