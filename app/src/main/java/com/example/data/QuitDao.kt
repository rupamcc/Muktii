package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuitDao {
    // Craving Queries
    @Query("SELECT * FROM cravings ORDER BY timestamp DESC")
    fun getAllCravings(): Flow<List<Craving>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCraving(craving: Craving)

    @Query("DELETE FROM cravings WHERE id = :id")
    suspend fun deleteCraving(id: Int)

    @Query("DELETE FROM cravings")
    suspend fun clearAllCravings()

    // Quit Session Queries
    @Query("SELECT * FROM quit_sessions ORDER BY endDate DESC")
    fun getAllQuitSessions(): Flow<List<QuitSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuitSession(session: QuitSession)

    @Query("DELETE FROM quit_sessions")
    suspend fun clearAllQuitSessions()
}
