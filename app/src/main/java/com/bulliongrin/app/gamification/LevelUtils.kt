package com.bulliongrin.app.gamification

/**
 * Central leveling logic for the single-player progression system.
 * Every 100 XP earns the player a new level; each level band has its own rank title.
 */
object LevelUtils {

    private const val XP_PER_LEVEL = 100

    fun levelForXp(xp: Int): Int = (xp / XP_PER_LEVEL) + 1

    /** XP already earned inside the current (not-yet-completed) level, 0..99 */
    fun xpIntoCurrentLevel(xp: Int): Int = xp % XP_PER_LEVEL

    fun xpNeededForNextLevel(): Int = XP_PER_LEVEL

    fun progressPercent(xp: Int): Int = ((xpIntoCurrentLevel(xp).toDouble() / XP_PER_LEVEL) * 100).toInt()

    fun rankTitle(level: Int): String = when {
        level >= 40 -> "Legendary Grinmaster"
        level >= 25 -> "Bullion Baron"
        level >= 15 -> "Diamond Hoarder"
        level >= 10 -> "Platinum Vaultkeeper"
        level >= 6 -> "Gold Guardian"
        level >= 3 -> "Silver Saver"
        else -> "Copper Novice"
    }
}
