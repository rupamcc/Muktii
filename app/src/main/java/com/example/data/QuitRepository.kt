package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class QuitRepository(context: Context) {
    private val quitDao: QuitDao

    init {
        val database = AppDatabase.getDatabase(context)
        quitDao = database.quitDao()
    }

    val preferences = PreferencesManager(context)

    // Cravings operations
    val allCravings: Flow<List<Craving>> = quitDao.getAllCravings()

    suspend fun logCraving(intensity: Int, trigger: String, notes: String) {
        val craving = Craving(
            intensity = intensity,
            triggerType = trigger,
            notes = notes
        )
        quitDao.insertCraving(craving)
    }

    suspend fun deleteCraving(id: Int) {
        quitDao.deleteCraving(id)
    }

    suspend fun clearCravings() {
        quitDao.clearAllCravings()
    }

    // Sessions operations
    val allQuitSessions: Flow<List<QuitSession>> = quitDao.getAllQuitSessions()

    suspend fun recordRelapse(startDate: Long, notes: String) {
        val now = System.currentTimeMillis()
        val session = QuitSession(
            startDate = startDate,
            endDate = now,
            durationMs = now - startDate,
            notes = notes
        )
        quitDao.insertQuitSession(session)
    }

    suspend fun clearSessions() {
        quitDao.clearAllQuitSessions()
    }
}
