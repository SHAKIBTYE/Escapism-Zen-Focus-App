package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "journals")
data class JournalEntity(
    @PrimaryKey
    val date: String, // YYYY-MM-DD
    val text: String,
    val rating: Int = 5, // 1-5 stars
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface JournalDao {
    @Query("SELECT * FROM journals ORDER BY date DESC")
    fun getAllJournalsFlow(): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journals WHERE date = :date LIMIT 1")
    suspend fun getJournalForDate(date: String): JournalEntity?

    @Query("SELECT * FROM journals WHERE date = :date LIMIT 1")
    fun getJournalForDateFlow(date: String): Flow<JournalEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveJournal(journal: JournalEntity)
}
