package com.rieckenlabs.dailyscripture

import com.google.common.truth.Truth.assertThat
import com.rieckenlabs.dailyscripture.data.ScriptureChoice
import com.rieckenlabs.dailyscripture.data.ScriptureLibraryLoader
import com.rieckenlabs.dailyscripture.domain.ReminderScheduler
import com.rieckenlabs.dailyscripture.domain.WidgetPayloadFactory
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class WidgetAndNotificationTest {
    private val library = ScriptureLibraryLoader.parse(
        checkNotNull(javaClass.classLoader).getResource("scripture_library.json")!!.readText(),
    )

    @Test
    fun widgetPayloadUsesTodaysVerseForTheChosenScripture() {
        val date = LocalDate.of(2026, 10, 30)
        val payload = WidgetPayloadFactory.create(library, ScriptureChoice.BIBLE, date)
        assertThat(payload.dateIso).isEqualTo("2026-10-30")
        assertThat(payload.traditionLabel).isEqualTo("Bible")
        assertThat(payload.reference).isEqualTo("Matthew 6:26")
        assertThat(payload.text).contains("birds of the sky")
    }

    @Test
    fun widgetPayloadForAllThreeIncludesEachTradition() {
        val payload = WidgetPayloadFactory.create(
            library,
            ScriptureChoice.ALL,
            LocalDate.of(2026, 10, 30),
        )
        assertThat(payload.traditionLabel).contains("Bible")
        assertThat(payload.traditionLabel).contains("Quran")
        assertThat(payload.traditionLabel).contains("Tanakh")
        assertThat(payload.text).contains("Quran:")
    }

    @Test
    fun reminderSchedulesLaterTodayOrTomorrow() {
        val morning = LocalDateTime.of(2026, 12, 26, 6, 0)
        assertThat(ReminderScheduler.nextTrigger(morning, 7, 0))
            .isEqualTo(LocalDateTime.of(2026, 12, 26, 7, 0))
        val evening = LocalDateTime.of(2026, 12, 26, 21, 0)
        assertThat(ReminderScheduler.nextTrigger(evening, 7, 0))
            .isEqualTo(LocalDateTime.of(2026, 12, 27, 7, 0))
    }

    @Test
    fun notificationBodyIncludesReferenceAndSnippet() {
        val body = ReminderScheduler.notificationBody("Matthew 6:26", "See the birds of the sky")
        assertThat(body).startsWith("Matthew 6:26")
        assertThat(body).contains("birds of the sky")
    }
}
