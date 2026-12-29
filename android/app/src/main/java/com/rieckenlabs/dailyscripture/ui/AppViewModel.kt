package com.rieckenlabs.dailyscripture.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rieckenlabs.dailyscripture.billing.BillingRepository
import com.rieckenlabs.dailyscripture.data.AppRepository
import com.rieckenlabs.dailyscripture.data.AppSettings
import com.rieckenlabs.dailyscripture.data.Favorite
import com.rieckenlabs.dailyscripture.data.JournalEntry
import com.rieckenlabs.dailyscripture.data.ScriptureChoice
import com.rieckenlabs.dailyscripture.data.ScriptureLibrary
import com.rieckenlabs.dailyscripture.data.ScriptureLibraryLoader
import com.rieckenlabs.dailyscripture.data.Verse
import com.rieckenlabs.dailyscripture.domain.QuickstartGuide
import com.rieckenlabs.dailyscripture.domain.StreakCalculator
import com.rieckenlabs.dailyscripture.domain.VerseSelector
import com.rieckenlabs.dailyscripture.notify.ReminderWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

data class UiState(
    val library: ScriptureLibrary,
    val settings: AppSettings = AppSettings(),
    val favorites: List<Favorite> = emptyList(),
    val journal: List<JournalEntry> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val query: String = "",
    val message: String? = null,
    val settingsReady: Boolean = false,
    val replayQuickstart: Boolean = false,
) {
    val showQuickstart: Boolean
        get() = replayQuickstart || QuickstartGuide.shouldAutoShow(settingsReady, settings.quickstartCompleted)

    val todayVerses: List<Verse>
        get() = VerseSelector.versesForDay(library, settings.scriptureChoice, today)

    val streak: Int
        get() = StreakCalculator.currentStreak(
            journal.map { LocalDate.parse(it.dateIso) },
            today,
        )

    fun isFavorite(verseId: String) = favorites.any { it.verseId == verseId }

    fun favoriteVerses(): List<Verse> = favorites.mapNotNull { library.verse(it.verseId) }

    fun searchResults(): List<Verse> = library.search(query, settings.scriptureChoice)

    fun todayJournal(): JournalEntry? = journal.firstOrNull { it.dateIso == today.toString() }
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AppRepository(application)
    val billing = BillingRepository(application, repo)
    private val library = ScriptureLibraryLoader.load(application)
    private val query = MutableStateFlow("")
    private val message = MutableStateFlow<String?>(null)
    private val replayQuickstart = MutableStateFlow(false)

    val state: StateFlow<UiState> = combine(
        repo.settings,
        repo.favorites,
        repo.journal,
        query,
        message,
    ) { settings, favorites, journal, q, msg ->
        UiState(
            library = library,
            settings = settings,
            favorites = favorites,
            journal = journal,
            today = LocalDate.now(),
            query = q,
            message = msg,
            settingsReady = true,
        )
    }.combine(replayQuickstart) { ui, replay ->
        ui.copy(replayQuickstart = replay)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState(library))

    init {
        billing.start()
        viewModelScope.launch {
            repo.markOpened(LocalDate.now().toString())
            val settings = repo.currentSettings()
            if (settings.reminderEnabled) {
                ReminderWorker.schedule(application, settings.reminderHour, settings.reminderMinute)
            }
        }
    }

    fun setQuery(value: String) {
        query.value = value
    }

    fun setChoice(choice: ScriptureChoice) {
        viewModelScope.launch { repo.setChoice(choice) }
    }

    fun toggleFavorite(verseId: String) {
        viewModelScope.launch {
            val premium = repo.currentSettings().premiumUnlocked
            val ok = repo.toggleFavorite(verseId, System.currentTimeMillis(), premium)
            if (!ok) message.value = "Premium unlocks unlimited favorites."
        }
    }

    fun saveJournal(body: String) {
        viewModelScope.launch {
            val settings = repo.currentSettings()
            val today = LocalDate.now().toString()
            val existing = repo.currentJournal().firstOrNull { it.dateIso == today }
            val verseId = VerseSelector.versesForDay(library, settings.scriptureChoice, LocalDate.now()).first().id
            val entry = JournalEntry(
                id = existing?.id ?: UUID.randomUUID().toString(),
                dateIso = today,
                verseId = verseId,
                body = body.trim(),
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            val ok = repo.upsertJournal(entry, settings.premiumUnlocked)
            message.value = if (ok) "Reflection saved." else "Premium unlocks unlimited journal entries."
        }
    }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repo.setReminder(enabled, hour, minute)
            val app = getApplication<Application>()
            if (enabled) ReminderWorker.schedule(app, hour, minute) else ReminderWorker.cancel(app)
        }
    }

    fun setShowBadge(enabled: Boolean) {
        viewModelScope.launch { repo.setShowBadge(enabled) }
    }

    fun completeQuickstart() {
        replayQuickstart.value = false
        viewModelScope.launch { repo.setQuickstartCompleted(true) }
    }

    fun replayQuickstart() {
        replayQuickstart.value = true
    }

    fun restorePurchases() {
        billing.restorePurchases()
        message.value = "Checking Google Play for Premium…"
    }

    fun clearMessage() {
        message.value = null
        billing.clearMessage()
    }
}
