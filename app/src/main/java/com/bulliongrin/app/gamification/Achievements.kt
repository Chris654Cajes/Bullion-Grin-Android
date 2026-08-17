package com.bulliongrin.app.gamification

import com.bulliongrin.app.data.entity.SavingsRecord
import com.bulliongrin.app.data.entity.UserStats

/** A single unlockable badge in the achievement gallery. */
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val iconRes: Int,
)

object AchievementCatalog {

    fun all(): List<Achievement> = listOf(
        Achievement("first_save", "First Deposit", "Made your very first deposit into the vault.", com.bulliongrin.app.R.drawable.ic_coin),
        Achievement("streak_3", "3-Day Streak", "Kept the flame alive for 3 days in a row.", com.bulliongrin.app.R.drawable.ic_flame),
        Achievement("streak_7", "7-Day Streak", "A full week of consistent saving.", com.bulliongrin.app.R.drawable.ic_flame),
        Achievement("streak_30", "30-Day Streak", "An entire month without missing a beat.", com.bulliongrin.app.R.drawable.ic_flame),
        Achievement("deposits_10", "Frequent Depositor", "Logged 10 total deposits.", com.bulliongrin.app.R.drawable.ic_target),
        Achievement("deposits_50", "Vault Regular", "Logged 50 total deposits.", com.bulliongrin.app.R.drawable.ic_target),
        Achievement("milestone_100", "Bronze Stash", "Reached $100 saved.", com.bulliongrin.app.R.drawable.ic_shield),
        Achievement("milestone_500", "Silver Stash", "Reached $500 saved.", com.bulliongrin.app.R.drawable.ic_shield),
        Achievement("milestone_1000", "Gold Stash", "Reached $1,000 saved.", com.bulliongrin.app.R.drawable.ic_trophy),
        Achievement("milestone_5000", "Platinum Stash", "Reached $5,000 saved.", com.bulliongrin.app.R.drawable.ic_gem),
        Achievement("level_5", "Rising Saver", "Reached level 5.", com.bulliongrin.app.R.drawable.ic_star),
        Achievement("level_10", "Vault Elite", "Reached level 10.", com.bulliongrin.app.R.drawable.ic_crown),
    )

    fun byId(id: String): Achievement? = all().firstOrNull { it.id == id }

    /**
     * Re-evaluates every achievement against the latest stats/records and returns
     * the full set of achievement IDs that should now be unlocked (existing + new).
     */
    fun evaluate(
        currentUnlocked: Set<String>,
        stats: UserStats,
        totalDeposits: Int,
    ): Set<String> {
        val unlocked = currentUnlocked.toMutableSet()
        if (totalDeposits >= 1) unlocked.add("first_save")
        if (stats.streak >= 3) unlocked.add("streak_3")
        if (stats.streak >= 7) unlocked.add("streak_7")
        if (stats.streak >= 30) unlocked.add("streak_30")
        if (totalDeposits >= 10) unlocked.add("deposits_10")
        if (totalDeposits >= 50) unlocked.add("deposits_50")
        if (stats.totalSaved >= 100) unlocked.add("milestone_100")
        if (stats.totalSaved >= 500) unlocked.add("milestone_500")
        if (stats.totalSaved >= 1000) unlocked.add("milestone_1000")
        if (stats.totalSaved >= 5000) unlocked.add("milestone_5000")
        if (LevelUtils.levelForXp(stats.xp) >= 5) unlocked.add("level_5")
        if (LevelUtils.levelForXp(stats.xp) >= 10) unlocked.add("level_10")
        return unlocked
    }
}

/** A lightweight single-player quest evaluated live from existing records — nothing persisted. */
data class Quest(
    val title: String,
    val description: String,
    val progress: Int,
    val target: Int,
    val completed: Boolean = progress >= target,
)

object QuestEngine {

    fun buildQuests(records: List<SavingsRecord>): List<Quest> {
        val now = System.currentTimeMillis()
        val day = 24L * 60 * 60 * 1000
        val todayCount = records.count { now - it.date < day }
        val weekCount = records.count { now - it.date < day * 7 }
        val monthCount = records.count { now - it.date < day * 30 }

        return listOf(
            Quest(
                title = "Daily Deposit",
                description = "Make 1 deposit today",
                progress = todayCount.coerceAtMost(1),
                target = 1,
            ),
            Quest(
                title = "Weekly Grind",
                description = "Make 3 deposits this week",
                progress = weekCount.coerceAtMost(3),
                target = 3,
            ),
            Quest(
                title = "Monthly Momentum",
                description = "Make 10 deposits this month",
                progress = monthCount.coerceAtMost(10),
                target = 10,
            ),
        )
    }
}
