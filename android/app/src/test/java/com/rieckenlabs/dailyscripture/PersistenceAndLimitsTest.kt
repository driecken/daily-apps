package com.rieckenlabs.dailyscripture

import com.google.common.truth.Truth.assertThat
import com.rieckenlabs.dailyscripture.data.Favorite
import com.rieckenlabs.dailyscripture.data.JournalEntry
import com.rieckenlabs.dailyscripture.domain.PremiumLimits
import com.rieckenlabs.dailyscripture.domain.StreakCalculator
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Test
import java.time.LocalDate

class PersistenceAndLimitsTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun favoritesRoundTripThroughJson() {
        val original = listOf(
            Favorite("bible-matt-6-26", 1_700_000_000_000),
            Favorite("quran-49-11", 1_700_000_100_000),
        )
        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<List<Favorite>>(encoded)
        assertThat(decoded).isEqualTo(original)
    }

    @Test
    fun journalRoundTripThroughJson() {
        val original = listOf(
            JournalEntry("1", "2026-12-26", "bible-matt-6-26", "Grateful for today.", 10L),
        )
        val decoded = json.decodeFromString<List<JournalEntry>>(json.encodeToString(original))
        assertThat(decoded.single().body).isEqualTo("Grateful for today.")
    }

    @Test
    fun paidDownloadBuyersKeepCoreAccessWhilePremiumRaisesLimits() {
        assertThat(PremiumLimits.canAddFavorite(0, premium = false)).isTrue()
        assertThat(PremiumLimits.canAddFavorite(PremiumLimits.FREE_FAVORITE_LIMIT, premium = false)).isFalse()
        assertThat(PremiumLimits.canAddFavorite(100, premium = true)).isTrue()
        assertThat(PremiumLimits.canAddJournal(PremiumLimits.FREE_JOURNAL_LIMIT, premium = false, editingExisting = false)).isFalse()
        assertThat(PremiumLimits.canAddJournal(PremiumLimits.FREE_JOURNAL_LIMIT, premium = false, editingExisting = true)).isTrue()
        assertThat(PremiumLimits.visibleCompareCount(premium = false)).isEqualTo(1)
        assertThat(PremiumLimits.visibleCompareCount(premium = true)).isEqualTo(5)
        assertThat(PremiumLimits.lockedCompareCount(5, premium = false)).isEqualTo(4)
    }

    @Test
    fun streakCountsConsecutiveJournalDays() {
        val today = LocalDate.of(2026, 12, 26)
        val dates = listOf(today, today.minusDays(1), today.minusDays(2), today.minusDays(4))
        assertThat(StreakCalculator.currentStreak(dates, today)).isEqualTo(3)
        assertThat(StreakCalculator.currentStreak(emptyList(), today)).isEqualTo(0)
    }
}
