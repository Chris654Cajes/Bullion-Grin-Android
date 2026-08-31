package com.bulliongrin.app.data.repository

import androidx.lifecycle.LiveData
import com.bulliongrin.app.data.dao.SavingsDao
import com.bulliongrin.app.data.entity.SavingsRecord
import com.bulliongrin.app.data.entity.UserStats
import com.bulliongrin.app.gamification.AchievementCatalog
import com.bulliongrin.app.gamification.LevelUtils

/** Result of logging a new deposit — lets the UI know if it should celebrate. */
data class DepositResult(
    val updatedStats: UserStats,
    val leveledUp: Boolean,
    val newlyUnlocked: List<String>,
)

class SavingsRepository(private val dao: SavingsDao) {

    val allRecords: LiveData<List<SavingsRecord>> = dao.getAllRecords()
    val totalSaved: LiveData<Double> = dao.getTotalSaved()
    val userStats: LiveData<UserStats> = dao.getUserStats()

    suspend fun insertRecord(record: SavingsRecord): DepositResult {
        dao.insertRecord(record)
        return updateUserStats(record.amount)
    }

    suspend fun getTotalSavedInRange(start: Long, end: Long): Double =
        dao.getTotalSavedInRangeSync(start, end) ?: 0.0

    suspend fun getRecordsInRange(start: Long, end: Long): List<SavingsRecord> =
        dao.getRecordsInRangeSync(start, end)

    /**
     * Re-evaluates the full set of unlocked achievements against the current database
     * state (record count + live stats) and persists any change.
     *
     * This runs lazily (e.g. when opening the Achievements screen) so players who already
     * have records or XP ahead of the stored achievement string get their badges corrected
     * without needing to make a brand-new deposit.
     */
    suspend fun reconcileAchievements(): Set<String> {
        val stats = dao.getUserStatsSync() ?: UserStats()
        val totalDeposits = dao.getRecordCountSync()
        val previouslyUnlocked = stats.achievements
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
        val evaluated = AchievementCatalog.evaluate(previouslyUnlocked, stats, totalDeposits)
        if (evaluated != previouslyUnlocked) {
            dao.insertOrUpdateStats(stats.copy(achievements = evaluated.joinToString(",")))
        }
        return evaluated
    }

    private suspend fun updateUserStats(amount: Double): DepositResult {
        val currentStats = dao.getUserStatsSync() ?: UserStats()

        // ----- Streak logic (resets after 48h of inactivity) -----
        val currentTime = System.currentTimeMillis()
        val oneDayMillis = 24 * 60 * 60 * 1000L

        var newStreak = currentStats.streak
        if (currentStats.lastSaveDate > 0) {
            val diff = currentTime - currentStats.lastSaveDate
            if (diff <= (oneDayMillis * 2)) {
                if (diff >= oneDayMillis) newStreak++
            } else {
                newStreak = 1
            }
        } else {
            newStreak = 1
        }

        // ----- XP + Level -----
        val newXp = currentStats.xp + 10 + (amount / 10).toInt()
        val oldLevel = LevelUtils.levelForXp(currentStats.xp)
        val newLevel = LevelUtils.levelForXp(newXp)
        val leveledUp = newLevel > oldLevel

        val newTotalSaved = currentStats.totalSaved + amount
        val totalDeposits = dao.getRecordCountSync()

        // ----- Achievements -----
        val previouslyUnlocked = currentStats.achievements
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

        val statsForEvaluation = currentStats.copy(streak = newStreak, xp = newXp, totalSaved = newTotalSaved)
        val newlyUnlockedSet = AchievementCatalog.evaluate(previouslyUnlocked, statsForEvaluation, totalDeposits)
        val newlyUnlocked = (newlyUnlockedSet - previouslyUnlocked).toList()

        val updatedStats = currentStats.copy(
            xp = newXp,
            level = newLevel,
            streak = newStreak,
            lastSaveDate = currentTime,
            totalSaved = newTotalSaved,
            achievements = newlyUnlockedSet.joinToString(","),
        )

        dao.insertOrUpdateStats(updatedStats)
        return DepositResult(updatedStats, leveledUp, newlyUnlocked)
    }
}
