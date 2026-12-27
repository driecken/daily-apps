package com.rieckenlabs.dailyscripture.domain

import com.rieckenlabs.dailyscripture.data.ScriptureChoice
import com.rieckenlabs.dailyscripture.data.ScriptureLibrary
import com.rieckenlabs.dailyscripture.data.Tradition
import com.rieckenlabs.dailyscripture.data.Verse
import java.time.LocalDate

/**
 * Each calendar date maps to one passage per tradition in a fixed rotation,
 * so everyone sees the same passage on the same date. The verse changes at
 * midnight in the device time zone.
 */
object VerseSelector {
    fun indexFor(date: LocalDate, size: Int): Int {
        require(size > 0) { "Verse list must not be empty" }
        return Math.floorMod(date.toEpochDay(), size.toLong()).toInt()
    }

    fun verseFor(library: ScriptureLibrary, tradition: Tradition, date: LocalDate): Verse {
        val verses = library.versesFor(tradition)
        return verses[indexFor(date, verses.size)]
    }

    fun versesForDay(
        library: ScriptureLibrary,
        choice: ScriptureChoice,
        date: LocalDate,
    ): List<Verse> = choice.traditions.map { verseFor(library, it, date) }

    fun widgetVerse(
        library: ScriptureLibrary,
        choice: ScriptureChoice,
        date: LocalDate,
    ): Verse {
        val verses = versesForDay(library, choice, date)
        return verses.first()
    }
}
