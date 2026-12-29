package com.rieckenlabs.dailyscripture

import com.google.common.truth.Truth.assertThat
import com.rieckenlabs.dailyscripture.data.AppSettings
import com.rieckenlabs.dailyscripture.data.ScriptureLibrary
import com.rieckenlabs.dailyscripture.domain.QuickstartGuide
import com.rieckenlabs.dailyscripture.domain.QuickstartIcon
import com.rieckenlabs.dailyscripture.ui.UiState
import org.junit.Test

class QuickstartGuideTest {
    private val emptyLibrary = ScriptureLibrary(
        sources = emptyList(),
        verses = emptyList(),
        dailyOrder = emptyMap(),
        compareThemes = emptyList(),
        compare = emptyMap(),
    )

    @Test
    fun guideHasFourFeatureStepsInOrder() {
        assertThat(QuickstartGuide.steps).hasSize(4)
        assertThat(QuickstartGuide.steps.map { it.id }).containsExactly(
            "daily-verse",
            "bookmarks-reflections",
            "reminders",
            "offline",
        ).inOrder()
        assertThat(QuickstartGuide.steps.map { it.icon }).containsExactly(
            QuickstartIcon.TODAY,
            QuickstartIcon.SAVED,
            QuickstartIcon.REMINDER,
            QuickstartIcon.OFFLINE,
        ).inOrder()
    }

    @Test
    fun stepCopyCoversDailyReadingBookmarksRemindersAndOffline() {
        val copy = QuickstartGuide.steps.joinToString(" ") { "${it.title} ${it.body} ${it.hint}" }.lowercase()
        assertThat(copy).contains("today")
        assertThat(copy).contains("verse")
        assertThat(copy).contains("heart")
        assertThat(copy).contains("reflection")
        assertThat(copy).contains("reminder")
        assertThat(copy).contains("offline")
    }

    @Test
    fun autoShowOnlyAfterSettingsLoadAndBeforeCompletion() {
        assertThat(QuickstartGuide.shouldAutoShow(settingsReady = false, completed = false)).isFalse()
        assertThat(QuickstartGuide.shouldAutoShow(settingsReady = true, completed = false)).isTrue()
        assertThat(QuickstartGuide.shouldAutoShow(settingsReady = true, completed = true)).isFalse()
        assertThat(AppSettings().quickstartCompleted).isFalse()
    }

    @Test
    fun lastStepUsesGetStartedAndReplayOverridesCompletion() {
        assertThat(QuickstartGuide.primaryActionLabel(0)).isEqualTo("Next")
        assertThat(QuickstartGuide.primaryActionLabel(QuickstartGuide.steps.lastIndex)).isEqualTo("Get Started")

        val completed = UiState(
            library = emptyLibrary,
            settings = AppSettings(quickstartCompleted = true),
            settingsReady = true,
        )
        assertThat(completed.showQuickstart).isFalse()
        assertThat(completed.copy(replayQuickstart = true).showQuickstart).isTrue()
        assertThat(
            UiState(library = emptyLibrary, settingsReady = true).showQuickstart,
        ).isTrue()
        assertThat(UiState(library = emptyLibrary).showQuickstart).isFalse()
    }
}
