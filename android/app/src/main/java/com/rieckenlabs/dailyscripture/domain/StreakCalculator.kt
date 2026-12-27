package com.rieckenlabs.dailyscripture.domain

import java.time.LocalDate

object StreakCalculator {
    fun currentStreak(entryDates: Collection<LocalDate>, today: LocalDate): Int {
        if (entryDates.isEmpty()) return 0
        val dates = entryDates.toSet()
        var cursor = if (today in dates) today else today.minusDays(1)
        if (cursor !in dates) return 0
        var streak = 0
        while (cursor in dates) {
            streak += 1
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}
