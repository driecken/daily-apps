package com.rieckenlabs.dailyscripture.domain

enum class QuickstartIcon {
    TODAY,
    SAVED,
    REMINDER,
    OFFLINE,
}

data class QuickstartStep(
    val id: String,
    val title: String,
    val body: String,
    val hint: String,
    val icon: QuickstartIcon,
)

object QuickstartGuide {
    val steps: List<QuickstartStep> = listOf(
        QuickstartStep(
            id = "daily-verse",
            title = "Today's verse, every day",
            body = "Open Today to read the day's passage from the Bible, Quran, Tanakh, or all three. Use the scripture chips to focus on one tradition.",
            hint = "Start on the Today tab",
            icon = QuickstartIcon.TODAY,
        ),
        QuickstartStep(
            id = "bookmarks-reflections",
            title = "Bookmark and reflect",
            body = "Tap the heart to save a verse to Saved. Write a short reflection in the journal and keep a daily streak.",
            hint = "Find favorites and journal entries in Saved",
            icon = QuickstartIcon.SAVED,
        ),
        QuickstartStep(
            id = "reminders",
            title = "A gentle daily reminder",
            body = "Turn on Daily reminder in Settings and choose a time. Daily Scripture can notify you when today's verse is ready.",
            hint = "Set the reminder in Settings",
            icon = QuickstartIcon.REMINDER,
        ),
        QuickstartStep(
            id = "offline",
            title = "Read anywhere, even offline",
            body = "The full verse library lives on this device. Browse, search, compare, and journal without a network connection.",
            hint = "No connection required after install",
            icon = QuickstartIcon.OFFLINE,
        ),
    )

    fun shouldAutoShow(settingsReady: Boolean, completed: Boolean): Boolean =
        settingsReady && !completed

    fun isLastStep(index: Int): Boolean = index >= steps.lastIndex

    fun primaryActionLabel(index: Int): String =
        if (isLastStep(index)) "Get Started" else "Next"
}
