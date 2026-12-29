package com.rieckenlabs.dailyscripture.data

import kotlinx.serialization.Serializable

enum class Tradition {
    BIBLE, QURAN, TANAKH;

    val displayName: String
        get() = when (this) {
            BIBLE -> "Bible"
            QURAN -> "Quran"
            TANAKH -> "Tanakh"
        }
}

enum class ScriptureChoice {
    BIBLE, QURAN, TANAKH, ALL;

    val traditions: List<Tradition>
        get() = when (this) {
            BIBLE -> listOf(Tradition.BIBLE)
            QURAN -> listOf(Tradition.QURAN)
            TANAKH -> listOf(Tradition.TANAKH)
            ALL -> listOf(Tradition.BIBLE, Tradition.QURAN, Tradition.TANAKH)
        }
}

@Serializable
data class Verse(
    val id: String,
    val tradition: String,
    val book: String,
    val chapter: Int,
    val verse: Int,
    val reference: String,
    val text: String,
    val hebrew: String? = null,
    val theme: String,
    val translation: String,
) {
    val traditionEnum: Tradition
        get() = Tradition.valueOf(tradition)
}

@Serializable
data class ScriptureSource(
    val tradition: String,
    val name: String,
    val note: String,
)

@Serializable
data class CompareTheme(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: String,
)

@Serializable
data class ScriptureLibrary(
    val sources: List<ScriptureSource>,
    val verses: List<Verse>,
    val dailyOrder: Map<String, List<String>>,
    val compareThemes: List<CompareTheme>,
    val compare: Map<String, Map<String, List<String>>>,
) {
    private val byId: Map<String, Verse> by lazy { verses.associateBy { it.id } }

    fun verse(id: String): Verse? = byId[id]

    fun versesFor(tradition: Tradition): List<Verse> =
        dailyOrder[tradition.name].orEmpty().mapNotNull { byId[it] }

    fun search(query: String, choice: ScriptureChoice): List<Verse> {
        val needle = query.trim().lowercase()
        val allowed = choice.traditions.map { it.name }.toSet()
        return verses.filter { verse ->
            verse.tradition in allowed && (
                needle.isEmpty() ||
                    verse.text.lowercase().contains(needle) ||
                    verse.reference.lowercase().contains(needle) ||
                    verse.theme.lowercase().contains(needle) ||
                    verse.book.lowercase().contains(needle) ||
                    (verse.hebrew?.contains(query.trim()) == true)
                )
        }
    }

    fun compareVerses(themeId: String, tradition: Tradition): List<Verse> =
        compare[themeId]?.get(tradition.name).orEmpty().mapNotNull { byId[it] }
}

@Serializable
data class Favorite(
    val verseId: String,
    val savedAtEpochMs: Long,
)

@Serializable
data class JournalEntry(
    val id: String,
    val dateIso: String,
    val verseId: String,
    val body: String,
    val updatedAtEpochMs: Long,
)

data class AppSettings(
    val scriptureChoice: ScriptureChoice = ScriptureChoice.ALL,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 7,
    val reminderMinute: Int = 0,
    val showBadge: Boolean = true,
    val premiumUnlocked: Boolean = false,
    val lastOpenedDateIso: String? = null,
    val quickstartCompleted: Boolean = false,
)
