package io.github.kvxrlixd.thedaybetween.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.kvxrlixd.thedaybetween.ui.entry.EntryScreen
import io.github.kvxrlixd.thedaybetween.ui.entry.EntryViewModel
import io.github.kvxrlixd.thedaybetween.ui.history.HistoryScreen
import io.github.kvxrlixd.thedaybetween.ui.today.TodayScreen
import io.github.kvxrlixd.thedaybetween.util.DayClock

private enum class AppRoute { TODAY, ENTRY, HISTORY }

@Composable
fun AppNavigation(viewModel: EntryViewModel = viewModel()) {
    var route by rememberSaveable { mutableStateOf(AppRoute.TODAY) }
    var previousRoute by rememberSaveable { mutableStateOf(AppRoute.TODAY) }

    val allEntries by viewModel.allEntries.collectAsState()
    val starredEntries by viewModel.starredEntries.collectAsState()

    val savedDates = remember(allEntries) { allEntries.map { it.date }.toSet() }
    val streak = remember(savedDates) { DayClock.calculateStreak(savedDates) }

    // Picks up the new date if the app was left open overnight.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    Scaffold { padding ->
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

            AnimatedContent(
                targetState = route,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    if (forward) {
                        (slideInHorizontally(tween(260)) { it / 8 } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(tween(220)) { -it / 10 } + fadeOut(tween(180)))
                    } else {
                        (slideInHorizontally(tween(260)) { -it / 10 } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(tween(220)) { it / 8 } + fadeOut(tween(180)))
                    }
                },
                label = "screenTransition",
            ) { screen ->
                when (screen) {
                    AppRoute.TODAY -> {
                        TodayScreen(
                            entry = todayEntry,
                            totalDays = allEntries.size,
                            streak = streak,
                            featuredMemory = featuredMemory,
                            onChange = viewModel::updateToday,
                            onAddMore = {
                                previousRoute = AppRoute.TODAY
                                viewModel.openEntryForEditing(todayEntry.date)
                                route = AppRoute.ENTRY
                            },
                            onOpenHistory = { route = AppRoute.HISTORY },
                            onOpenMemory = { date ->
                                previousRoute = AppRoute.TODAY
                                viewModel.openEntryForEditing(date)
                                route = AppRoute.ENTRY
                            },
                        )
                    }

                    AppRoute.ENTRY -> {
                        BackHandler { route = previousRoute }
                        val editing = viewModel.editingEntry ?: return@AnimatedContent
                        EntryScreen(
                            entry = editing,
                            onChange = viewModel::updateEditingEntry,
                            onDone = { route = previousRoute },
                        )
                    }

                    AppRoute.HISTORY -> {
                        BackHandler { route = AppRoute.TODAY }
                        HistoryScreen(
                            entries = allEntries,
                            starredEntries = starredEntries,
                            streak = streak,
                            onBack = { route = AppRoute.TODAY },
                            onSelectEntry = { date ->
                                previousRoute = AppRoute.HISTORY
                                viewModel.openEntryForEditing(date)
                                route = AppRoute.ENTRY
                            },
                        )
                    }
                }
            }
        }
    }
}
