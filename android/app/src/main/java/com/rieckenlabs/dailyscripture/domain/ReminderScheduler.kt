package com.rieckenlabs.dailyscripture.domain

import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime

object ReminderScheduler {
    fun nextTrigger(now: LocalDateTime, hour: Int, minute: Int): LocalDateTime {
        val todayAt = now.toLocalDate().atTime(LocalTime.of(hour, minute))
        return if (now.isBefore(todayAt)) todayAt else todayAt.plusDays(1)
    }

    fun delayUntilNext(now: LocalDateTime, hour: Int, minute: Int): Duration {
        val next = nextTrigger(now, hour, minute)
        return Duration.between(now, next)
    }

    fun notificationBody(reference: String, text: String): String {
        val snippet = if (text.length <= 120) text else text.take(117).trimEnd() + "…"
        return "$reference — $snippet"
    }
}
