package com.rieckenlabs.dailyscripture.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "daily_scripture")

class AppRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val choice = stringPreferencesKey("scripture_choice")
        val reminderEnabled = booleanPreferencesKey("reminder_enabled")
        val reminderHour = intPreferencesKey("reminder_hour")
        val reminderMinute = intPreferencesKey("reminder_minute")
        val showBadge = booleanPreferencesKey("show_badge")
        val premium = booleanPreferencesKey("premium_unlocked")
        val lastOpened = stringPreferencesKey("last_opened")
        val favorites = stringPreferencesKey("favorites_json")
        val journal = stringPreferencesKey("journal_json")
        val quickstartCompleted = booleanPreferencesKey("quickstart_completed")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            scriptureChoice = prefs[Keys.choice]?.let { runCatching { ScriptureChoice.valueOf(it) }.getOrNull() }
                ?: ScriptureChoice.ALL,
            reminderEnabled = prefs[Keys.reminderEnabled] ?: false,
            reminderHour = prefs[Keys.reminderHour] ?: 7,
            reminderMinute = prefs[Keys.reminderMinute] ?: 0,
            showBadge = prefs[Keys.showBadge] ?: true,
            premiumUnlocked = prefs[Keys.premium] ?: false,
            lastOpenedDateIso = prefs[Keys.lastOpened],
            quickstartCompleted = prefs[Keys.quickstartCompleted] ?: false,
        )
    }

    val favorites: Flow<List<Favorite>> = context.dataStore.data.map { prefs ->
        decodeList(prefs[Keys.favorites], Favorite.serializer())
    }

    val journal: Flow<List<JournalEntry>> = context.dataStore.data.map { prefs ->
        decodeList(prefs[Keys.journal], JournalEntry.serializer())
    }

    suspend fun currentSettings(): AppSettings = settings.first()
    suspend fun currentFavorites(): List<Favorite> = favorites.first()
    suspend fun currentJournal(): List<JournalEntry> = journal.first()

    suspend fun setChoice(choice: ScriptureChoice) {
        context.dataStore.edit { it[Keys.choice] = choice.name }
    }

    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.reminderEnabled] = enabled
            it[Keys.reminderHour] = hour
            it[Keys.reminderMinute] = minute
        }
    }

    suspend fun setShowBadge(enabled: Boolean) {
        context.dataStore.edit { it[Keys.showBadge] = enabled }
    }

    suspend fun setPremium(unlocked: Boolean) {
        context.dataStore.edit { it[Keys.premium] = unlocked }
    }

    suspend fun markOpened(dateIso: String) {
        context.dataStore.edit { it[Keys.lastOpened] = dateIso }
    }

    suspend fun setQuickstartCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.quickstartCompleted] = completed }
    }

    suspend fun toggleFavorite(verseId: String, nowMs: Long, premium: Boolean): Boolean {
        val current = currentFavorites().toMutableList()
        val existing = current.indexOfFirst { it.verseId == verseId }
        if (existing >= 0) {
            current.removeAt(existing)
            persistFavorites(current)
            return true
        }
        if (!com.rieckenlabs.dailyscripture.domain.PremiumLimits.canAddFavorite(current.size, premium)) {
            return false
        }
        current.add(0, Favorite(verseId, nowMs))
        persistFavorites(current)
        return true
    }

    suspend fun upsertJournal(entry: JournalEntry, premium: Boolean): Boolean {
        val current = currentJournal().toMutableList()
        val index = current.indexOfFirst { it.id == entry.id || it.dateIso == entry.dateIso }
        val editing = index >= 0
        if (!com.rieckenlabs.dailyscripture.domain.PremiumLimits.canAddJournal(current.size, premium, editing)) {
            return false
        }
        if (editing) current[index] = entry else current.add(0, entry)
        persistJournal(current)
        return true
    }

    suspend fun deleteJournal(id: String) {
        persistJournal(currentJournal().filterNot { it.id == id })
    }

    private suspend fun persistFavorites(items: List<Favorite>) {
        context.dataStore.edit { it[Keys.favorites] = json.encodeToString(items) }
    }

    private suspend fun persistJournal(items: List<JournalEntry>) {
        context.dataStore.edit { it[Keys.journal] = json.encodeToString(items) }
    }

    private fun <T> decodeList(raw: String?, serializer: kotlinx.serialization.KSerializer<T>): List<T> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            json.decodeFromString(kotlinx.serialization.builtins.ListSerializer(serializer), raw)
        }.getOrDefault(emptyList())
    }
}
