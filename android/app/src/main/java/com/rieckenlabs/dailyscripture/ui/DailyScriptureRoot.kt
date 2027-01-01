package com.rieckenlabs.dailyscripture.ui

import android.app.Activity
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rieckenlabs.dailyscripture.data.CompareTheme
import com.rieckenlabs.dailyscripture.data.ScriptureChoice
import com.rieckenlabs.dailyscripture.data.Tradition
import com.rieckenlabs.dailyscripture.data.Verse
import com.rieckenlabs.dailyscripture.domain.PremiumLimits
import com.rieckenlabs.dailyscripture.share.VerseShare
import com.rieckenlabs.dailyscripture.ui.theme.Muted
import com.rieckenlabs.dailyscripture.ui.theme.traditionColor
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class Tab(val route: String, val label: String) {
    Today("today", "Today"),
    Browse("browse", "Browse"),
    Compare("compare", "Compare"),
    Saved("saved", "Saved"),
    Settings("settings", "Settings"),
}

@Composable
fun DailyScriptureRoot(viewModel: AppViewModel) {
    val state by viewModel.state.collectAsState()
    val billingMessage by viewModel.billing.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val nav = rememberNavController()
    var tab by remember { mutableStateOf(Tab.Today) }

    LaunchedEffect(state.message, billingMessage) {
        val text = state.message ?: billingMessage
        if (text != null) {
            snackbar.showSnackbar(text)
            viewModel.clearMessage()
        }
    }

    val motionOff = reduceMotion()
    Box(Modifier.fillMaxSize()) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = {
                            tab = item
                            nav.navigate(item.route) {
                                popUpTo(Tab.Today.route)
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = when (item) {
                                    Tab.Today -> Icons.Filled.WbSunny
                                    Tab.Browse -> Icons.Filled.GridView
                                    Tab.Compare -> Icons.Filled.AutoStories
                                    Tab.Saved -> Icons.Filled.Favorite
                                    Tab.Settings -> Icons.Filled.Settings
                                },
                                contentDescription = item.label,
                            )
                        },
                        label = { Text(item.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Tab.Today.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(Tab.Today.route) { TodayScreen(state, viewModel) }
            composable(Tab.Browse.route) {
                BrowseScreen(state, viewModel) { verse ->
                    nav.navigate("verse/${verse.id}")
                }
            }
            composable(Tab.Compare.route) {
                CompareScreen(state) { themeId -> nav.navigate("compare/$themeId") }
            }
            composable(
                "compare/{themeId}",
                arguments = listOf(navArgument("themeId") { type = NavType.StringType }),
            ) { entry ->
                CompareDetailScreen(
                    state = state,
                    themeId = entry.arguments?.getString("themeId").orEmpty(),
                    onBack = { nav.popBackStack() },
                    onPremium = { tab = Tab.Settings; nav.navigate(Tab.Settings.route) },
                )
            }
            composable(Tab.Saved.route) {
                SavedScreen(state, viewModel) { verse -> nav.navigate("verse/${verse.id}") }
            }
            composable(Tab.Settings.route) {
                SettingsScreen(
                    state,
                    viewModel,
                    onReplayQuickstart = viewModel::replayQuickstart,
                    onOpenSourceLicenses = { nav.navigate("licenses") },
                )
            }
            composable("licenses") {
                OpenSourceLicensesScreen(onBack = { nav.popBackStack() })
            }
            composable(
                "verse/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val verse = state.library.verse(entry.arguments?.getString("id").orEmpty())
                if (verse != null) {
                    VerseDetailScreen(verse, state, viewModel) { nav.popBackStack() }
                }
            }
        }
    }
        AnimatedVisibility(
            visible = state.showQuickstart,
            enter = if (motionOff) fadeIn() else fadeIn() + slideInVertically { it / 14 },
            exit = if (motionOff) fadeOut() else fadeOut() + slideOutVertically { it / 18 },
        ) {
            QuickstartGuideScreen(
                reduceMotion = motionOff,
                onFinished = viewModel::completeQuickstart,
            )
        }
    }
}

@Composable
private fun reduceMotion(): Boolean {
    val context = LocalContext.current
    val scale = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    )
    return scale == 0f
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TodayScreen(state: UiState, viewModel: AppViewModel) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val motionOff = reduceMotion()
    var journal by remember(state.todayJournal()?.body) {
        mutableStateOf(state.todayJournal()?.body.orEmpty())
    }
    val dateLabel = state.today.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()))

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Today") },
            actions = {
                IconButton(onClick = {
                    if (!motionOff) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    VerseShare.shareText(context, state.todayVerses)
                }) {
                    Icon(Icons.Filled.Share, contentDescription = "Share today's verses")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        )
        val content: @Composable () -> Unit = {
            LazyColumn(
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Text(dateLabel, color = Muted, style = MaterialTheme.typography.bodyMedium)
                    Text("Your scriptures for today", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ScriptureChoice.entries.filter { it != ScriptureChoice.ALL }.forEach { choice ->
                            val selected = state.settings.scriptureChoice == choice ||
                                state.settings.scriptureChoice == ScriptureChoice.ALL
                            FilterChip(
                                selected = selected && (
                                    state.settings.scriptureChoice == ScriptureChoice.ALL ||
                                        state.settings.scriptureChoice == choice
                                    ),
                                onClick = { viewModel.setChoice(choice) },
                                label = { Text(choice.name.lowercase().replaceFirstChar { it.titlecase() }) },
                            )
                        }
                        FilterChip(
                            selected = state.settings.scriptureChoice == ScriptureChoice.ALL,
                            onClick = { viewModel.setChoice(ScriptureChoice.ALL) },
                            label = { Text("All") },
                        )
                    }
                }
                items(state.todayVerses, key = { it.id }) { verse ->
                    VerseCard(
                        verse = verse,
                        favorite = state.isFavorite(verse.id),
                        onFavorite = {
                            if (!motionOff) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleFavorite(verse.id)
                        },
                        onShare = { VerseShare.shareCard(context, verse) },
                    )
                }
                item {
                    Text("Reflection journal", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Streak: ${state.streak} day${if (state.streak == 1) "" else "s"}",
                        color = Muted,
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = journal,
                        onValueChange = { journal = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        placeholder = { Text("Write a few lines about today's verse") },
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { viewModel.saveJournal(journal) }) {
                        Text("Save reflection")
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
        if (motionOff) content() else AnimatedContent(
            targetState = state.todayVerses.map { it.id },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "today",
        ) { content() }
    }
}

@Composable
private fun VerseCard(
    verse: Verse,
    favorite: Boolean,
    onFavorite: () -> Unit,
    onShare: () -> Unit,
) {
    val accent = traditionColor(verse.traditionEnum)
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(
                Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(accent),
            )
            Column(Modifier.padding(16.dp).weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(verse.traditionEnum.displayName, color = accent, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.weight(1f))
                    Text(
                        verse.theme,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Spacer(Modifier.height(8.dp))
                verse.hebrew?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            textAlign = TextAlign.Right,
                            textDirection = TextDirection.Rtl,
                            fontSize = 20.sp,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Text(verse.text, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                Text(verse.reference, color = Muted, style = MaterialTheme.typography.bodyMedium)
                Row {
                    IconButton(onClick = onFavorite) {
                        Icon(
                            if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = accent,
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Filled.Share, contentDescription = "Share card")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BrowseScreen(state: UiState, viewModel: AppViewModel, onOpen: (Verse) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Browse") })
        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::setQuery,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search verses, books, or themes") },
            singleLine = true,
        )
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(state.searchResults(), key = { it.id }) { verse ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(verse) },
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(verse.traditionEnum.displayName, color = traditionColor(verse.traditionEnum))
                        Text(verse.text, maxLines = 3, style = MaterialTheme.typography.bodyLarge)
                        Text(verse.reference, color = Muted)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompareScreen(state: UiState, onOpen: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Compare") })
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    "Side-by-side themes across the Bible, Quran, and Tanakh — curated mappings you can read together.",
                    color = Muted,
                )
                if (!state.settings.premiumUnlocked) {
                    Spacer(Modifier.height(12.dp))
                    Card(Modifier.fillMaxWidth()) {
                        Text(
                            "Premium unlocks the full Compare library",
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
            items(state.library.compareThemes, key = { it.id }) { theme ->
                ThemeRow(theme) { onOpen(theme.id) }
            }
        }
    }
}

@Composable
private fun ThemeRow(theme: CompareTheme, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = when (theme.icon) {
                    "volunteer" -> Icons.Filled.VolunteerActivism
                    "hourglass" -> Icons.Filled.HourglassBottom
                    "balance" -> Icons.Filled.Balance
                    "public" -> Icons.Filled.Public
                    "replay" -> Icons.Filled.Replay
                    "wb_twilight" -> Icons.Filled.WbTwilight
                    "auto_stories" -> Icons.Filled.AutoStories
                    else -> Icons.Filled.Favorite
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(theme.title, style = MaterialTheme.typography.titleLarge)
                Text(theme.subtitle, color = Muted)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompareDetailScreen(
    state: UiState,
    themeId: String,
    onBack: () -> Unit,
    onPremium: () -> Unit,
) {
    val theme = state.library.compareThemes.firstOrNull { it.id == themeId }
    val visible = PremiumLimits.visibleCompareCount(state.settings.premiumUnlocked)
    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(theme?.title ?: "Compare") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
        )
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Text(theme?.subtitle.orEmpty(), color = Muted) }
            Tradition.entries.forEach { tradition ->
                val verses = state.library.compareVerses(themeId, tradition)
                item {
                    Text(tradition.displayName, color = traditionColor(tradition), style = MaterialTheme.typography.titleLarge)
                }
                items(verses.take(visible), key = { it.id }) { verse ->
                    VerseCard(verse, favorite = state.isFavorite(verse.id), onFavorite = {}, onShare = {})
                }
                val locked = PremiumLimits.lockedCompareCount(verses.size, state.settings.premiumUnlocked)
                if (locked > 0) {
                    item {
                        TextButton(onClick = onPremium) {
                            Text("Unlock $locked more ${tradition.displayName} passages")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavedScreen(state: UiState, viewModel: AppViewModel, onOpen: (Verse) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Saved") })
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { Text("Favorites", style = MaterialTheme.typography.titleLarge) }
            if (state.favoriteVerses().isEmpty()) {
                item { Text("Saved verses will appear here.", color = Muted) }
            }
            items(state.favoriteVerses(), key = { it.id }) { verse ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(verse) },
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(verse.reference, color = traditionColor(verse.traditionEnum))
                        Text(verse.text, maxLines = 3)
                    }
                }
            }
            item {
                Spacer(Modifier.height(12.dp))
                Text("Journal", style = MaterialTheme.typography.titleLarge)
                Text("Streak: ${state.streak}", color = Muted)
            }
            items(state.journal, key = { it.id }) { entry ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(entry.dateIso, color = Muted)
                        Text(entry.body)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(
    state: UiState,
    viewModel: AppViewModel,
    onReplayQuickstart: () -> Unit,
    onOpenSourceLicenses: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val haptics = LocalHapticFeedback.current
    var hour by remember(state.settings.reminderHour) { mutableIntStateOf(state.settings.reminderHour) }
    var minute by remember(state.settings.reminderMinute) { mutableIntStateOf(state.settings.reminderMinute) }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Quickstart Guide", style = MaterialTheme.typography.titleLarge)
                Text("Replay the short introduction to daily reading, saved verses, reminders, and offline access.", color = Muted)
                Button(onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onReplayQuickstart()
                }) {
                    Text("Quickstart Guide")
                }
            }
        }
        Text("Scripture", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ScriptureChoice.entries.forEach { choice ->
                FilterChip(
                    selected = state.settings.scriptureChoice == choice,
                    onClick = { viewModel.setChoice(choice) },
                    label = {
                        Text(
                            if (choice == ScriptureChoice.ALL) "All three" else choice.name.lowercase()
                                .replaceFirstChar { it.titlecase() },
                        )
                    },
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Daily reminder")
                Text("A gentle reminder at the time you choose", color = Muted)
            }
            Switch(
                checked = state.settings.reminderEnabled,
                onCheckedChange = { viewModel.setReminder(it, hour, minute) },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Time")
            TextButton(onClick = {
                hour = (hour + 23) % 24
                if (state.settings.reminderEnabled) viewModel.setReminder(true, hour, minute)
            }) { Text("−") }
            Text("%02d:%02d".format(hour, minute))
            TextButton(onClick = {
                hour = (hour + 1) % 24
                if (state.settings.reminderEnabled) viewModel.setReminder(true, hour, minute)
            }) { Text("+") }
            TextButton(onClick = {
                minute = if (minute == 0) 30 else 0
                if (state.settings.reminderEnabled) viewModel.setReminder(true, hour, minute)
            }) { Text(if (minute == 0) "Half hour" else "On the hour") }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Show badge on app icon")
                Text("Opening the app clears the badge", color = Muted)
            }
            Switch(checked = state.settings.showBadge, onCheckedChange = viewModel::setShowBadge)
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Premium Lifetime", style = MaterialTheme.typography.titleLarge)
                Text("One-time unlock for the full Compare library, unlimited favorites, and unlimited journal entries. \$26.99. No subscription.")
                if (state.settings.premiumUnlocked) {
                    Text("Premium is active on this device.")
                } else {
                    Button(onClick = { activity?.let { viewModel.billing.launchPurchase(it) } }) {
                        Text("Unlock Premium")
                    }
                }
                TextButton(onClick = viewModel::restorePurchases) { Text("Restore Purchases") }
            }
        }
        Text("About", style = MaterialTheme.typography.titleLarge)
        Text("Daily Scripture: Verse of Day 2.0.2")
        Text("© 2026 Riecken Labs LLC")
        Text("Support: help@rieckenlabs.com")
        Text("Privacy: https://rieckenlabs.com/privacy")
        TextButton(onClick = onOpenSourceLicenses) { Text("Open Source Licenses") }
        Text("Sources", style = MaterialTheme.typography.titleLarge)
        state.library.sources.forEach { source ->
            Text("${source.name} — ${source.note}")
        }
        Text(
            "An English translation of the Quran is not the Quran itself; it is an attempt to present its meaning.",
            color = Muted,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VerseDetailScreen(
    verse: Verse,
    state: UiState,
    viewModel: AppViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(verse.reference) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
        )
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            VerseCard(
                verse = verse,
                favorite = state.isFavorite(verse.id),
                onFavorite = { viewModel.toggleFavorite(verse.id) },
                onShare = { VerseShare.shareCard(context, verse) },
            )
            Text(verse.translation, color = Muted)
        }
    }
}
