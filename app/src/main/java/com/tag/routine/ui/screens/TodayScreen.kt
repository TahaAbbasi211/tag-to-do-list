package com.tag.routine.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tag.routine.R
import com.tag.routine.data.CalendarType
import com.tag.routine.data.Dates
import com.tag.routine.data.Groups
import com.tag.routine.data.RoutineColors
import com.tag.routine.data.RoutineEmojis
import com.tag.routine.data.RoutineEntity
import com.tag.routine.ui.DueState
import com.tag.routine.ui.TaskRow
import com.tag.routine.ui.TodayRoutine
import com.tag.routine.ui.UiState
import com.tag.routine.ui.components.AppButton
import com.tag.routine.ui.components.AppButtonVariant
import com.tag.routine.ui.components.AppCard
import com.tag.routine.ui.components.AppChip
import com.tag.routine.ui.components.DayAdherenceStrip
import com.tag.routine.ui.components.SwipeToDelete
import com.tag.routine.ui.editors.CopyToDayDialog
import com.tag.routine.ui.i18n.ProvideAppLocale
import com.tag.routine.ui.motion.AnimationLevel
import com.tag.routine.ui.motion.ConfettiBurst
import com.tag.routine.ui.motion.HapticKind
import com.tag.routine.ui.motion.LocalAnimationLevel
import com.tag.routine.ui.motion.SparkleBurst
import com.tag.routine.ui.motion.StreakFlame
import com.tag.routine.ui.motion.TagMotion
import com.tag.routine.ui.motion.pressScale
import com.tag.routine.ui.motion.rememberTagHaptics
import com.tag.routine.ui.theme.TagMetrics
import com.tag.routine.ui.theme.spacing
import com.tag.routine.ui.theme.tabularNumbers
import com.tag.routine.ui.theme.tagBrand
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

/** Streaks worth celebrating with a banner. */
private val STREAK_MILESTONES = listOf(7, 14, 30, 60, 100, 180, 365)

/**
 * Today — the v2.4 redesign.
 *
 * The screen is a calm, single-column canvas: a greeting/date header with quick actions,
 * a seven-day adherence strip, a week summary line, and then white cards that answer one
 * question each — *what is due now*, *what is waiting*, and *what is already done*.
 */
@Composable
fun TodayScreen(
    state: UiState,
    onToggleRoutine: (String, Boolean) -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onAddRoutine: () -> Unit,
    onEditRoutine: (RoutineEntity) -> Unit,
    onDeleteRoutine: (RoutineEntity) -> Unit,
    onStartFocus: () -> Unit,
    onStartFocusForRoutine: (RoutineEntity) -> Unit = {},
    onMoveRoutine: (String, Boolean) -> Unit,
    onOpenTemplates: () -> Unit = {},
    onDismissTemplatesCard: () -> Unit = {},
    onCopyPreviousDay: () -> Unit = {},
    onCopyRoutineToDays: (String, List<LocalDate>) -> Unit = { _, _ -> },
    onOpenTasks: () -> Unit = {},
) {
    val brand = tagBrand()
    val spacing = MaterialTheme.spacing
    val level = LocalAnimationLevel.current
    val haptics = rememberTagHaptics()
    val appLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val calendarType = state.settings.calendarType
    val today = state.today
    val selected = state.selectedDate
    val isToday = selected == today
    val selectedIso = Dates.iso(selected)

    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var copyTarget by remember { mutableStateOf<RoutineEntity?>(null) }
    var completedExpanded by rememberSaveable { mutableStateOf(true) }
    var dismissedMilestone by rememberSaveable { mutableIntStateOf(0) }
    var dueNowSkipped by rememberSaveable(selectedIso) { mutableStateOf(false) }
    var celebrate by remember { mutableStateOf(false) }
    var celebrateSeed by remember { mutableLongStateOf(0L) }
    var sawIncomplete by rememberSaveable(selectedIso) { mutableStateOf(false) }

    // "Due now" depends on the wall clock, so refresh the minute window periodically.
    var nowMinutes by remember { mutableIntStateOf(LocalTime.now().let { it.hour * 60 + it.minute }) }
    LaunchedEffect(isToday) {
        while (isToday) {
            delay(30_000L)
            val now = LocalTime.now()
            nowMinutes = now.hour * 60 + now.minute
        }
    }

    val allItems = state.groups.flatMap { it.items }
    val trimmedQuery = query.trim()
    val visibleItems = if (trimmedQuery.isBlank()) {
        allItems
    } else {
        allItems.filter { it.routine.title.contains(trimmedQuery, ignoreCase = true) }
    }
    val pendingItems = visibleItems.filter { !it.done }
    val doneItems = visibleItems.filter { it.done }
    val plannedItems = filteredPlannedItems(allItems, trimmedQuery)

    val dueCandidates = if (isToday) {
        pendingItems.filter { item -> item.routine.timeMinutes?.let { it <= nowMinutes } == true }
    } else {
        emptyList()
    }
    val dueNowItems = if (dueNowSkipped) emptyList() else dueCandidates
    val dueNowIds = dueNowItems.map { it.routine.id }.toSet()
    val laterItems = pendingItems.filterNot { it.routine.id in dueNowIds }
    val lastDone = doneItems
        .filter { it.routine.timeMinutes != null }
        .maxByOrNull { it.routine.timeMinutes ?: 0 }

    val overdueTasks = remember(state.tasks) { state.tasks.filter { it.dueState == DueState.OVERDUE } }
    val allDoneToday = isToday && plannedItems.isNotEmpty() && plannedItems.all { it.done }

    LaunchedEffect(allDoneToday) {
        if (!allDoneToday) {
            sawIncomplete = true
        } else if (sawIncomplete) {
            sawIncomplete = false
            celebrateSeed += 1L
            celebrate = true
            delay(1500L)
            celebrate = false
        }
    }

    // Weekly adherence, derived from the same daily stats Insights already trusts.
    val firstDayOfWeek = remember(calendarType, appLocale) { Dates.firstDayOfWeek(calendarType, appLocale) }
    val weekStart = remember(selected, firstDayOfWeek) { selected.with(TemporalAdjusters.previousOrSame(firstDayOfWeek)) }
    val weekDates = remember(weekStart) { (0L..6L).map { weekStart.plusDays(it) } }
    val insightDays = state.insights?.days.orEmpty()
    val weekStats = weekDates
        .filter { !it.isAfter(today) }
        .mapNotNull { date -> insightDays.firstOrNull { it.date == date } }
    val weekScheduled = weekStats.sumOf { it.scheduled }
    val weekCompleted = weekStats.sumOf { it.completed }
    val weekPercent = if (weekScheduled == 0) 0 else ((weekCompleted * 100f) / weekScheduled).roundToInt()

    val streak = state.insights?.currentStreak ?: 0
    val activeMilestone = if (isToday && streak in STREAK_MILESTONES) streak else 0

    val hasAnyRoutine = state.allRoutines.isNotEmpty() || state.groups.isNotEmpty() || state.routineCount > 0
    val showTemplatesCard = !state.settings.templatesCardDismissed &&
        !hasAnyRoutine &&
        (state.settings.firstLaunchDate.isBlank() || state.settings.firstLaunchDate == Dates.iso(today))

    val headerOverline = if (isToday) {
        Dates.greetingWithName(state.settings.userName, LocalContext.current.resources)
    } else {
        Dates.full(selected, appLocale, calendarType)
    }
    val headerTitle = Dates.relativeDayLabel(
        date = selected,
        today = today,
        resources = LocalContext.current.resources,
        locale = appLocale,
        calendarType = calendarType,
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = spacing.xs, bottom = 132.dp),
        ) {
            item(key = "today-header") {
                TodayHeader(
                    overline = headerOverline,
                    title = headerTitle,
                    searchOpen = searchOpen,
                    onToggleSearch = {
                        searchOpen = !searchOpen
                        if (!searchOpen) query = ""
                    },
                    onAdd = {
                        haptics(HapticKind.TICK)
                        onAddRoutine()
                    },
                )
            }

            item(key = "today-week-strip") {
                DayAdherenceStrip(
                    selected = selected,
                    today = today,
                    ratioFor = { date -> state.dayRatios[Dates.iso(date)] ?: 0f },
                    hasItemsFor = { date -> Dates.iso(date) in state.scheduledDates },
                    onSelect = onSelectDate,
                    calendarType = calendarType,
                    firstDayOfWeek = { date -> date.with(TemporalAdjusters.previousOrSame(firstDayOfWeek)) },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }

            item(key = "today-week-summary") {
                WeekSummaryRow(
                    summary = if (weekScheduled == 0) {
                        stringResource(R.string.today_week_empty)
                    } else {
                        stringResource(
                            R.string.today_week_summary,
                            Dates.formatPercent(weekPercent, appLocale),
                            weekCompleted,
                            weekScheduled,
                        )
                    },
                    streak = streak,
                    modifier = Modifier.padding(horizontal = TagMetrics.gutter, vertical = 6.dp),
                )
            }

            if (searchOpen) {
                item(key = "today-search") {
                    TodaySearchField(
                        query = query,
                        onQueryChange = { query = it },
                        modifier = Modifier.padding(horizontal = TagMetrics.gutter, vertical = 6.dp),
                    )
                }
            }

            if (activeMilestone != 0 && dismissedMilestone != activeMilestone) {
                item(key = "today-milestone-$activeMilestone") {
                    MilestoneBanner(
                        streak = activeMilestone,
                        onDismiss = { dismissedMilestone = activeMilestone },
                        modifier = Modifier.padding(horizontal = TagMetrics.gutter, vertical = 6.dp),
                    )
                }
            }

            if (lastDone != null && dueNowItems.isNotEmpty()) {
                item(key = "today-last-done") {
                    LastDoneLine(
                        item = lastDone,
                        appLocale = appLocale,
                        modifier = Modifier.padding(horizontal = TagMetrics.gutter, vertical = 4.dp),
                    )
                }
            }

            if (dueNowItems.isNotEmpty()) {
                item(key = "today-due-now") {
                    DueNowCard(
                        items = dueNowItems,
                        appLocale = appLocale,
                        onToggle = { item -> onToggleRoutine(item.routine.id, !item.done) },
                        onRowAction = RowActions(
                            onEdit = onEditRoutine,
                            onDelete = onDeleteRoutine,
                            onMove = onMoveRoutine,
                            onCopy = { copyTarget = it },
                            onFocus = onStartFocusForRoutine,
                        ),
                        onSkip = {
                            haptics(HapticKind.TICK)
                            dueNowSkipped = true
                        },
                        onCompleteAll = {
                            haptics(HapticKind.CONFIRM)
                            dueNowItems.forEach { item ->
                                if (!item.done) onToggleRoutine(item.routine.id, true)
                            }
                        },
                        modifier = Modifier.padding(horizontal = TagMetrics.gutter, vertical = 6.dp),
                    )
                }
            }

            if (isToday && overdueTasks.isNotEmpty() && !searchOpen) {
                item(key = "today-overdue") {
                    OverdueCard(
                        tasks = overdueTasks,
                        onReview = onOpenTasks,
                        modifier = Modifier.padding(horizontal = TagMetrics.gutter, vertical = 6.dp),
                    )
                }
            }

            if (state.copyFromPreviousDay.isNotEmpty() && trimmedQuery.isBlank() && state.groups.isNotEmpty()) {
                item(key = "today-copy-yesterday") {
                    CopyYesterdayRow(
                        count = state.copyFromPreviousDay.size,
                        onCopy = onCopyPreviousDay,
                        modifier = Modifier.padding(horizontal = TagMetrics.gutter, vertical = 6.dp),
                    )
                }
            }

            if (laterItems.isNotEmpty()) {
                item(key = "today-later-header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = TagMetrics.gutter, end = TagMetrics.gutter, top = 14.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.today_later_today),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { heading() },
                        )
                        if (isToday) {
                            AppChip(
                                text = stringResource(R.string.today_focus_start),
                                onClick = onStartFocus,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                    )
                                },
                            )
                        }
                    }
                }
                item(key = "today-later-card") {
                    RoutineListCard(
                        items = laterItems,
                        appLocale = appLocale,
                        showTime = true,
                        showCheck = false,
                        onToggle = { item -> onToggleRoutine(item.routine.id, !item.done) },
                        onRowAction = RowActions(
                            onEdit = onEditRoutine,
                            onDelete = onDeleteRoutine,
                            onMove = onMoveRoutine,
                            onCopy = { copyTarget = it },
                            onFocus = onStartFocusForRoutine,
                        ),
                        modifier = Modifier.padding(horizontal = TagMetrics.gutter, vertical = 6.dp),
                    )
                }
            }

            if (doneItems.isNotEmpty()) {
                item(key = "today-completed-header") {
                    CompletedHeader(
                        count = doneItems.size,
                        expanded = completedExpanded,
                        onToggle = { completedExpanded = !completedExpanded },
                        modifier = Modifier.padding(horizontal = TagMetrics.gutter, vertical = 8.dp),
                    )
                }
                if (completedExpanded) {
                    item(key = "today-completed-card") {
                        RoutineListCard(
                            items = doneItems,
                            appLocale = appLocale,
                            showTime = false,
                            showCheck = true,
                            onToggle = { item -> onToggleRoutine(item.routine.id, !item.done) },
                            onRowAction = RowActions(
                                onEdit = onEditRoutine,
                                onDelete = onDeleteRoutine,
                                onMove = onMoveRoutine,
                                onCopy = { copyTarget = it },
                                onFocus = onStartFocusForRoutine,
                            ),
                            modifier = Modifier.padding(horizontal = TagMetrics.gutter, vertical = 2.dp),
                        )
                    }
                }
            }

            if (allItems.isEmpty() && trimmedQuery.isBlank()) {
                item(key = "today-empty") {
                    EmptyTodayCard(
                        showTemplates = showTemplatesCard,
                        onAddRoutine = onAddRoutine,
                        onOpenTemplates = onOpenTemplates,
                        copyYesterdayCount = state.copyFromPreviousDay.size,
                        onCopyYesterday = onCopyPreviousDay,
                        modifier = Modifier.padding(horizontal = TagMetrics.gutter, vertical = 18.dp),
                    )
                }
            } else if (visibleItems.isEmpty() && trimmedQuery.isNotBlank()) {
                item(key = "today-no-matches") {
                    Text(
                        text = stringResource(R.string.today_no_matches, trimmedQuery),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = TagMetrics.gutter, vertical = 28.dp),
                    )
                }
            }

        }

        val confettiCount = if (level == AnimationLevel.REDUCED) 16 else 44
        val sparkleCount = if (level == AnimationLevel.REDUCED) 8 else 16
        SparkleBurst(trigger = celebrate, seed = celebrateSeed + 1L, requestedCount = sparkleCount)
        ConfettiBurst(trigger = celebrate, seed = celebrateSeed, requestedCount = confettiCount)
    }

    val target = copyTarget
    if (target != null) {
        CopyToDayDialog(
            routineTitle = target.title,
            today = today,
            localizedContext = LocalContext.current,
            calendarType = calendarType,
            onDismiss = { copyTarget = null },
            onConfirm = { days -> onCopyRoutineToDays(target.id, days) },
        )
    }
}

/** Items that count toward "today's plan", before search narrows the visible list. */
private fun filteredPlannedItems(all: List<TodayRoutine>, query: String): List<TodayRoutine> =
    if (query.isBlank()) all else all.filter { it.routine.title.contains(query, ignoreCase = true) }

/** Bundles the row overflow actions so the card composables stay readable. */
internal data class RowActions(
    val onEdit: (RoutineEntity) -> Unit,
    val onDelete: (RoutineEntity) -> Unit,
    val onMove: (String, Boolean) -> Unit,
    val onCopy: (RoutineEntity) -> Unit,
    val onFocus: (RoutineEntity) -> Unit,
)

// ----------------------------------------------------------------------------- header

@Composable
private fun TodayHeader(
    overline: String,
    title: String,
    searchOpen: Boolean,
    onToggleSearch: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = TagMetrics.gutter, end = TagMetrics.gutter - 6.dp, top = 12.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = overline,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
        }
        HeaderIconButton(
            icon = if (searchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
            contentDescription = stringResource(
                if (searchOpen) R.string.cd_clear_search else R.string.today_search_hint,
            ),
            onClick = onToggleSearch,
            active = searchOpen,
        )
        Spacer(Modifier.width(4.dp))
        HeaderIconButton(
            icon = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.today_add_routine),
            onClick = onAdd,
            accent = true,
        )
    }
}

@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    accent: Boolean = false,
    active: Boolean = false,
) {
    val background = when {
        accent -> MaterialTheme.colorScheme.primary
        active -> MaterialTheme.colorScheme.surface
        else -> Color.Transparent
    }
    val tint = when {
        accent -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurface
    }
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(background)
            .pressScale(pressedScale = 0.92f)
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(21.dp),
        )
    }
}

@Composable
private fun WeekSummaryRow(
    summary: String,
    streak: Int,
    modifier: Modifier = Modifier,
) {
    val brand = tagBrand()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            modifier = Modifier.weight(1f),
        )
        if (streak > 0) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(brand.warningSoft)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                StreakFlame(
                    modifier = Modifier.size(13.dp),
                    outerColor = brand.streak,
                    innerColor = Color(0xFFFDE68A),
                )
                Text(
                    text = LocalConfiguration.current.locales[0].let { locale ->
                        Dates.formatDigits(streak.toString(), locale ?: Locale.getDefault())
                    },
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    fontWeight = FontWeight.Bold,
                    color = brand.warning,
                )
            }
        }
    }
}

@Composable
private fun TodaySearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = stringResource(R.string.today_search_hint),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(TagMetrics.controlRadius),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.Transparent,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

// ----------------------------------------------------------------------------- cards

@Composable
private fun LastDoneLine(
    item: TodayRoutine,
    appLocale: Locale,
    modifier: Modifier = Modifier,
) {
    val brand = tagBrand()
    val timeLabel = item.routine.timeMinutes?.let { Dates.formatDigits(Dates.timeLabel(it, appLocale), appLocale) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(brand.success.copy(alpha = 0.16f))
                .clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = brand.success,
                modifier = Modifier.size(12.dp),
            )
        }
        Text(
            text = if (timeLabel != null) {
                stringResource(R.string.today_done_line, item.routine.title, timeLabel)
            } else {
                stringResource(R.string.today_done_line, item.routine.title, "")
            },
            style = MaterialTheme.typography.bodySmall,
            color = brand.success,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DueNowCard(
    items: List<TodayRoutine>,
    appLocale: Locale,
    onToggle: (TodayRoutine) -> Unit,
    onRowAction: RowActions,
    onSkip: () -> Unit,
    onCompleteAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val brand = tagBrand()
    AppCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TagMetrics.cardRadius),
        elevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(brand.warning),
                )
                Text(
                    text = stringResource(R.string.today_due_now),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = brand.warning,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.today_left_count, items.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(2.dp))
            items.forEachIndexed { index, item ->
                TodayItemRow(
                    item = item,
                    appLocale = appLocale,
                    showTime = false,
                    showCheck = true,
                    showDivider = index != items.lastIndex,
                    onToggle = { onToggle(item) },
                    onRowAction = onRowAction,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppButton(
                    text = stringResource(R.string.today_skip),
                    onClick = onSkip,
                    variant = AppButtonVariant.Tonal,
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    text = stringResource(R.string.action_done),
                    onClick = onCompleteAll,
                    variant = AppButtonVariant.Primary,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun OverdueCard(
    tasks: List<TaskRow>,
    onReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val brand = tagBrand()
    AppCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TagMetrics.cardRadius),
        elevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(brand.warningSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccessTime,
                    contentDescription = null,
                    tint = brand.warning,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.today_overdue_title, tasks.size),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = tasks.take(2).joinToString(" · ") { it.task.title },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.today_review),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onReview)
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                        .semantics { role = Role.Button },
                )
            }
        }
    }
}

@Composable
private fun CopyYesterdayRow(
    count: Int,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TagMetrics.cardRadius),
        elevation = 0.dp,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = Dates.formatDigits(
                    stringResource(R.string.copy_yesterday_to_today_count, count),
                    LocalConfiguration.current.locales[0] ?: Locale.getDefault(),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                modifier = Modifier.weight(1f),
            )
            AppButton(
                text = stringResource(R.string.action_add),
                onClick = onCopy,
                variant = AppButtonVariant.Text,
            )
        }
    }
}

@Composable
private fun RoutineListCard(
    items: List<TodayRoutine>,
    appLocale: Locale,
    showTime: Boolean,
    showCheck: Boolean,
    onToggle: (TodayRoutine) -> Unit,
    onRowAction: RowActions,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TagMetrics.cardRadius),
        elevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            items.forEachIndexed { index, item ->
                TodayItemRow(
                    item = item,
                    appLocale = appLocale,
                    showTime = showTime,
                    showCheck = showCheck,
                    showDivider = index != items.lastIndex,
                    onToggle = { onToggle(item) },
                    onRowAction = onRowAction,
                )
            }
        }
    }
}

@Composable
private fun CompletedHeader(
    count: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onToggle)
            .semantics { role = Role.Button }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.today_completed),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
            Text(
                text = Dates.formatDigits(
                    count.toString(),
                    LocalConfiguration.current.locales[0] ?: Locale.getDefault(),
                ),
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.weight(1f))
        Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun EmptyTodayCard(
    showTemplates: Boolean,
    onAddRoutine: () -> Unit,
    onOpenTemplates: () -> Unit,
    copyYesterdayCount: Int,
    onCopyYesterday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TagMetrics.cardRadius),
        elevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "✨", fontSize = 26.sp)
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.today_empty_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.today_empty_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            AppButton(
                text = stringResource(R.string.today_add_routine),
                onClick = onAddRoutine,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
            if (showTemplates) {
                Spacer(Modifier.height(10.dp))
                AppButton(
                    text = stringResource(R.string.templates_card_title),
                    onClick = onOpenTemplates,
                    variant = AppButtonVariant.Tonal,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (copyYesterdayCount > 0) {
                Spacer(Modifier.height(10.dp))
                AppButton(
                    text = Dates.formatDigits(
                        stringResource(R.string.copy_yesterday_to_today_count, copyYesterdayCount),
                        LocalConfiguration.current.locales[0] ?: Locale.getDefault(),
                    ),
                    onClick = onCopyYesterday,
                    variant = AppButtonVariant.Text,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun MilestoneBanner(
    streak: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val brand = tagBrand()
    AppCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TagMetrics.cardRadius),
        elevation = 0.dp,
        containerColor = brand.successSoft,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StreakFlame(
                modifier = Modifier.size(24.dp),
                outerColor = brand.streak,
                innerColor = Color(0xFFFDE68A),
            )
            Text(
                text = Dates.formatDigits(
                    stringResource(R.string.today_streak_days, streak),
                    LocalConfiguration.current.locales[0] ?: Locale.getDefault(),
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_close),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

// ----------------------------------------------------------------------------- rows

@Composable
private fun TodayItemRow(
    item: TodayRoutine,
    appLocale: Locale,
    showTime: Boolean,
    showCheck: Boolean,
    showDivider: Boolean,
    onToggle: () -> Unit,
    onRowAction: RowActions,
) {
    val routine = item.routine
    val done = item.done
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val accent = Color(RoutineColors.hexFor(routine.colorId, isDark))
    val emoji = remember(routine.icon) { RoutineEmojis.resolve(routine.icon) }
    val timeLabel = routine.timeMinutes?.let { Dates.formatDigits(Dates.timeLabel(it, appLocale), appLocale) }
    val groupLabel = groupLabelOf(routine.groupName)
    val doneLabel = stringResource(R.string.a11y_status_done)
    val notDoneLabel = stringResource(R.string.a11y_status_not_done)
    // Semantics lambdas are not composable, so resolve the localized action labels first.
    val editLabel = stringResource(R.string.action_edit)
    val copyLabel = stringResource(R.string.copy_to_other_day)
    val moveUpLabel = stringResource(R.string.action_move_up)
    val moveDownLabel = stringResource(R.string.action_move_down)
    val deleteLabel = stringResource(R.string.action_delete)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SwipeToDelete(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                onDelete = { onRowAction.onDelete(routine) },
            ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onToggle() }
                    .semantics(mergeDescendants = true) {
                        this.contentDescription = buildString {
                            append(routine.title)
                            append(", ")
                            append(groupLabel)
                            if (timeLabel != null) {
                                append(", ")
                                append(timeLabel)
                            }
                            append(", ")
                            append(if (done) doneLabel else notDoneLabel)
                        }
                        role = Role.Button
                        onClick(label = if (done) notDoneLabel else doneLabel) {
                            onToggle()
                            true
                        }
                        customActions = buildList {
                            add(
                                CustomAccessibilityAction(editLabel) {
                                    onRowAction.onEdit(routine)
                                    true
                                },
                            )
                            add(
                                CustomAccessibilityAction(copyLabel) {
                                    onRowAction.onCopy(routine)
                                    true
                                },
                            )
                            add(
                                CustomAccessibilityAction(moveUpLabel) {
                                    onRowAction.onMove(routine.id, true)
                                    true
                                },
                            )
                            add(
                                CustomAccessibilityAction(moveDownLabel) {
                                    onRowAction.onMove(routine.id, false)
                                    true
                                },
                            )
                            add(
                                CustomAccessibilityAction(deleteLabel) {
                                    onRowAction.onDelete(routine)
                                    true
                                },
                            )
                        }
                    }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = if (done) 0.10f else 0.14f))
                        .clearAndSetSemantics {},
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = emoji,
                        fontSize = 19.sp,
                        modifier = if (done) Modifier.alpha(0.6f) else Modifier,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = routine.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (done) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textDecoration = if (done) TextDecoration.LineThrough else null,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (timeLabel != null) "$timeLabel · $groupLabel" else groupLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (done) 0.7f else 1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (showTime && !done && timeLabel != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (showCheck) {
                    Spacer(Modifier.width(10.dp))
                    CheckCircle(done = done)
                }
            }
            }
            RowMenu(
                routine = routine,
                canMoveUp = true,
                canMoveDown = true,
                onRowAction = onRowAction,
            )
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 54.dp)
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
            )
        }
    }
}

@Composable
private fun CheckCircle(done: Boolean) {
    val brand = tagBrand()
    val level = LocalAnimationLevel.current
    val spec = if (level.isOff) TagMotion.instantTween<Color>(0) else TagMotion.quickTween()
    val fill by animateColorAsState(
        targetValue = if (done) brand.success else Color.Transparent,
        animationSpec = spec,
        label = "check-fill",
    )
    val ring by animateColorAsState(
        targetValue = if (done) brand.success else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = spec,
        label = "check-ring",
    )
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(fill)
            .border(width = 2.dp, color = ring, shape = CircleShape)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        if (done) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun RowMenu(
    routine: RoutineEntity,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onRowAction: RowActions,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Box {
        IconButton(
            onClick = { menuOpen = true },
            modifier = Modifier.size(34.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = stringResource(R.string.cd_more),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(17.dp),
            )
        }
        // Popups swap LocalContext for the system locale, so capture the app-language
        // context here and re-provide it so menu items follow the chosen language.
        val localizedContext = LocalContext.current
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            ProvideAppLocale(localizedContext) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.today_focus_start)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    onClick = {
                        menuOpen = false
                        onRowAction.onFocus(routine)
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.copy_to_other_day)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    onClick = {
                        menuOpen = false
                        onRowAction.onCopy(routine)
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_move_up)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    enabled = canMoveUp,
                    onClick = {
                        menuOpen = false
                        onRowAction.onMove(routine.id, true)
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_move_down)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    enabled = canMoveDown,
                    onClick = {
                        menuOpen = false
                        onRowAction.onMove(routine.id, false)
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_edit)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    onClick = {
                        menuOpen = false
                        onRowAction.onEdit(routine)
                    },
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.action_delete),
                            color = MaterialTheme.colorScheme.error,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    },
                    onClick = {
                        menuOpen = false
                        onRowAction.onDelete(routine)
                    },
                )
            }
        }
    }
}

@Composable
private fun groupLabelOf(name: String): String = when (name) {
    Groups.MORNING -> stringResource(R.string.group_morning)
    Groups.AFTERNOON -> stringResource(R.string.group_afternoon)
    Groups.EVENING -> stringResource(R.string.group_evening)
    Groups.ANYTIME -> stringResource(R.string.group_anytime)
    else -> name
}
