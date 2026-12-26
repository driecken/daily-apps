package com.rieckenlabs.dailyscripture

import com.google.common.truth.Truth.assertThat
import com.rieckenlabs.dailyscripture.data.ScriptureChoice
import com.rieckenlabs.dailyscripture.data.ScriptureLibraryLoader
import com.rieckenlabs.dailyscripture.data.Tradition
import com.rieckenlabs.dailyscripture.domain.VerseSelector
import org.junit.Test
import java.time.LocalDate

class VerseSelectorTest {
    private val library = ScriptureLibraryLoader.parse(
        checkNotNull(javaClass.classLoader).getResource("scripture_library.json")!!.readText(),
    )

    @Test
    fun sameDateAlwaysMapsToTheSameVerse() {
        val date = LocalDate.of(2026, 10, 30)
        val first = VerseSelector.verseFor(library, Tradition.BIBLE, date)
        val second = VerseSelector.verseFor(library, Tradition.BIBLE, date)
        assertThat(first.id).isEqualTo(second.id)
        assertThat(first.reference).isEqualTo("Matthew 6:26")
    }

    @Test
    fun consecutiveDatesRotateThroughTheLibrary() {
        val day = LocalDate.of(2026, 1, 1)
        val a = VerseSelector.verseFor(library, Tradition.QURAN, day)
        val b = VerseSelector.verseFor(library, Tradition.QURAN, day.plusDays(1))
        assertThat(a.id).isNotEqualTo(b.id)
    }

    @Test
    fun allChoiceReturnsOneVersePerTradition() {
        val verses = VerseSelector.versesForDay(
            library,
            ScriptureChoice.ALL,
            LocalDate.of(2026, 12, 26),
        )
        assertThat(verses.map { it.traditionEnum })
            .containsExactly(Tradition.BIBLE, Tradition.QURAN, Tradition.TANAKH)
            .inOrder()
    }

    @Test
    fun tanakhVersesIncludeHebrew() {
        val verse = VerseSelector.verseFor(library, Tradition.TANAKH, LocalDate.of(2026, 10, 30))
        assertThat(verse.hebrew).isNotEmpty()
    }

    @Test
    fun libraryContainsAllThreeTraditionsAndEightCompareThemes() {
        assertThat(library.versesFor(Tradition.BIBLE)).isNotEmpty()
        assertThat(library.versesFor(Tradition.QURAN)).isNotEmpty()
        assertThat(library.versesFor(Tradition.TANAKH)).isNotEmpty()
        assertThat(library.compareThemes).hasSize(8)
        library.compareThemes.forEach { theme ->
            Tradition.entries.forEach { tradition ->
                assertThat(library.compareVerses(theme.id, tradition)).hasSize(5)
            }
        }
    }
}
