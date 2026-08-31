package com.bulliongrin.app.gamification

/**
 * Central leveling logic for the single-player progression system.
 *
 * XP requirements grow with each level: the higher you climb, the more XP the
 * next level costs. Level 1 needs [XP_PER_LEVEL_BASE] XP, and every level after
 * adds [XP_PER_LEVEL_INCREMENT] more (100 → 110 → 120 → 130 …).
 */
object LevelUtils {

    private const val XP_PER_LEVEL_BASE = 100
    private const val XP_PER_LEVEL_INCREMENT = 10

    /** XP required to advance from [level] to the next level. */
    fun xpRequiredForLevel(level: Int): Int =
        XP_PER_LEVEL_BASE + (level - 1) * XP_PER_LEVEL_INCREMENT

    /** The level a player is on given their total [xp]. */
    fun levelForXp(xp: Int): Int {
        var level = 1
        var remaining = xp
        while (remaining >= xpRequiredForLevel(level)) {
            remaining -= xpRequiredForLevel(level)
            level++
        }
        return level
    }

    /** XP already earned inside the current (not-yet-completed) level. */
    fun xpIntoCurrentLevel(xp: Int): Int {
        val level = levelForXp(xp)
        var remaining = xp
        var current = 1
        while (current < level) {
            remaining -= xpRequiredForLevel(current)
            current++
        }
        return remaining
    }

    /** XP required to advance out of [level] into the next one. */
    fun xpNeededForNextLevel(level: Int): Int = xpRequiredForLevel(level)

    fun progressPercent(xp: Int): Int {
        val level = levelForXp(xp)
        val into = xpIntoCurrentLevel(xp)
        val needed = xpRequiredForLevel(level)
        return ((into.toDouble() / needed) * 100).toInt()
    }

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
