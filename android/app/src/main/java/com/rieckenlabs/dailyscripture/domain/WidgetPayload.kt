package com.rieckenlabs.dailyscripture.domain

import com.rieckenlabs.dailyscripture.data.ScriptureChoice
import com.rieckenlabs.dailyscripture.data.ScriptureLibrary
import com.rieckenlabs.dailyscripture.data.Verse
import java.time.LocalDate

data class WidgetPayload(
    val dateIso: String,
    val traditionLabel: String,
    val reference: String,
    val text: String,
    val hebrew: String?,
    val theme: String,
)

object WidgetPayloadFactory {
    fun create(
        library: ScriptureLibrary,
        choice: ScriptureChoice,
        date: LocalDate,
    ): WidgetPayload {
        val verses = VerseSelector.versesForDay(library, choice, date)
        val primary: Verse = verses.first()
        val label = if (choice == ScriptureChoice.ALL) {
            verses.joinToString(" · ") { it.traditionEnum.displayName }
        } else {
            primary.traditionEnum.displayName
        }
        val text = if (choice == ScriptureChoice.ALL && verses.size > 1) {
            verses.joinToString("\n\n") { "${it.traditionEnum.displayName}: ${it.text}" }
        } else {
            primary.text
        }
        return WidgetPayload(
            dateIso = date.toString(),
            traditionLabel = label,
            reference = if (choice == ScriptureChoice.ALL) {
                verses.joinToString(" · ") { it.reference }
            } else {
                primary.reference
            },
            text = text,
            hebrew = primary.hebrew,
            theme = primary.theme,
        )
    }
}
