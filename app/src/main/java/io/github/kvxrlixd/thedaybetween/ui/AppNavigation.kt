package io.github.kvxrlixd.thedaybetween.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.kvxrlixd.thedaybetween.DayBetweenApp
import io.github.kvxrlixd.thedaybetween.R
import io.github.kvxrlixd.thedaybetween.ui.components.AppIcons
import io.github.kvxrlixd.thedaybetween.ui.components.SkyMode
import io.github.kvxrlixd.thedaybetween.ui.entry.EntryScreen
import io.github.kvxrlixd.thedaybetween.ui.entry.EntryViewModel
import io.github.kvxrlixd.thedaybetween.ui.history.HistoryScreen
import io.github.kvxrlixd.thedaybetween.ui.insights.InsightsScreen
import io.github.kvxrlixd.thedaybetween.ui.settings.SettingsScreen
import io.github.kvxrlixd.thedaybetween.ui.today.TodayScreen
import io.github.kvxrlixd.thedaybetween.util.DayClock
import io.github.kvxrlixd.thedaybetween.util.ReminderScheduler
import kotlinx.coroutines.launch

private enum class AppTab { TODAY, HISTORY, INSIGHTS, SETTINGS }

@Composable
fun AppNavigation(viewModel: EntryViewModel = viewModel()) {
    val context = LocalContext.current
    val app = context.applicationContext as DayBetweenApp
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by rememberSaveable { mutableStateOf(AppTab.TODAY) }
    var editingOpen by rememberSaveable { mutableStateOf(false) }
    var askedNotifOnce by rememberSaveable { mutableStateOf(false) }

    val settings by viewModel.settings.collectAsState()
    val allEntries by viewModel.allEntries.collectAsState()
    val starredEntries by viewModel.starredEntries.collectAsState()
    val insights by viewModel.insights.collectAsState()
    val taskReminders by viewModel.taskReminders.collectAsState()

    val entriesByDate = remember(allEntries) { allEntries.associateBy { it.date } }
    val savedDates = remember(allEntries) { allEntries.map { it.date }.toSet() }
    val streak = remember(savedDates, settings.dayCutoffHour) { DayClock.calculateStreak(savedDates) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            ReminderScheduler.syncWithSettings(context, settings)
        }
    }

    LaunchedEffect(Unit) {
        if (!askedNotifOnce && settings.reminderEnabled &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            askedNotifOnce = true
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        DayClock.dayStartsAtHour = settings.dayCutoffHour.toLong()
        viewModel.refresh()
        ReminderScheduler.syncWithSettings(context, settings)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!editingOpen) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    )
                    NavigationBarItem(
                        selected = activeTab == AppTab.TODAY,
                        onClick = { activeTab = AppTab.TODAY },
                        icon = { Icon(AppIcons.Home, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_today)) },
                        colors = itemColors,
                    )
                    NavigationBarItem(
                        selected = activeTab == AppTab.HISTORY,
                        onClick = { activeTab = AppTab.HISTORY },
                        icon = { Icon(AppIcons.History, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_history)) },
                        colors = itemColors,
                    )
                    NavigationBarItem(
                        selected = activeTab == AppTab.INSIGHTS,
                        onClick = { activeTab = AppTab.INSIGHTS },
                        icon = { Icon(AppIcons.Chart, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_insights)) },
                        colors = itemColors,
                    )
                    NavigationBarItem(
                        selected = activeTab == AppTab.SETTINGS,
                        onClick = { activeTab = AppTab.SETTINGS },
                        icon = { Icon(AppIcons.Settings, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_settings)) },
                        colors = itemColors,
                    )
                }
            }
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
        ) {
            val todayEntry = viewModel.entry ?: return@Box
            val featuredMemory = remember(starredEntries, todayEntry.date) {
                starredEntries.firstOrNull { it.date != todayEntry.date }
            }

            if (editingOpen) {
                BackHandler { editingOpen = false }
                val editing = viewModel.editingEntry ?: return@Box
                EntryScreen(
                    entry = editing,
                    onChange = viewModel::updateEditingEntry,
                    onDelete = {
                        val deleted = viewModel.deleteEditingEntry()
                        editingOpen = false
                        if (deleted != null) {
                            scope.launch {
                                val res = snackbarHostState.showSnackbar(
                                    message = "Entry deleted",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Long,
                                )
                                if (res == SnackbarResult.ActionPerformed) {
                                    viewModel.undoDelete()
                                }
                            }
                        }
                    },
                    onDone = { editingOpen = false },
                )
            } else {
                // Keep all 4 tabs composed for zero-lag, silky-smooth transitions.
                TabLayer(visible = activeTab == AppTab.TODAY) {
                    TodayScreen(
                        entry = todayEntry,
                        entriesByDate = entriesByDate,
                        totalDays = allEntries.size,
                        streak = streak,
                        featuredMemory = featuredMemory,
                        skyMode = SkyMode.entries.firstOrNull { it.name == settings.skyMode } ?: SkyMode.AUTO,
                        use24HourTime = settings.use24HourTime,
                        taskReminders = taskReminders,
                        showDailyPrompt = settings.showDailyPrompt,
                        showWeekStrip = settings.showWeekStrip,
                        onSkyModeChange = { mode -> viewModel.updateSettings { it.copy(skyMode = mode.name) } },
                        onSaveReminder = viewModel::saveTaskReminder,
                        onChange = viewModel::updateToday,
                        onAddMore = {
                            viewModel.openEntryForEditing(todayEntry.date)
                            editingOpen = true
                        },
                        onOpenDate = { date ->
                            viewModel.openEntryForEditing(date)
                            editingOpen = true
                        },
                    )
                }

                TabLayer(visible = activeTab == AppTab.HISTORY) {
                    HistoryScreen(
                        entries = allEntries,
                        starredEntries = starredEntries,
                        streak = streak,
                        onSelectEntry = { date ->
                            viewModel.openEntryForEditing(date)
                            editingOpen = true
                        },
                    )
                }

                TabLayer(visible = activeTab == AppTab.INSIGHTS) {
                    InsightsScreen(
                        insights = insights,
                        entriesByDate = entriesByDate,
                    )
                }

                TabLayer(visible = activeTab == AppTab.SETTINGS) {
                    SettingsScreen(
                        settings = settings,
                        entries = allEntries,
                        taskReminders = taskReminders,
                        lockManager = app.lockManager,
                        onSaveTaskReminder = viewModel::saveTaskReminder,
                        onToggleTaskReminder = viewModel::toggleTaskReminder,
                        onDeleteTaskReminder = viewModel::deleteTaskReminder,
                        onUpdateSettings = viewModel::updateSettings,
                        onImportEntries = viewModel::importEntries,
                    )
                }
            }
        }
    }
}

@Composable
private fun TabLayer(
    visible: Boolean,
    content: @Composable () -> Unit,
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
        label = "tabAlpha",
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 18f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "tabOffset",
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(if (visible) 1f else 0f)
            .graphicsLayer {
                this.alpha = alpha
                translationY = offsetY
            },
    ) {
        if (visible || alpha > 0.01f) {
            content()
        }
    }
}
