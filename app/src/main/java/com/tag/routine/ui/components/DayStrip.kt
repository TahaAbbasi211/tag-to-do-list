package com.tag.routine.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tag.routine.data.CalendarType
import com.tag.routine.data.Dates
import com.tag.routine.ui.motion.HapticKind
import com.tag.routine.ui.motion.LocalAnimationLevel
import com.tag.routine.ui.motion.TagMotion
import com.tag.routine.ui.motion.pressScale
import com.tag.routine.ui.motion.rememberTagHaptics
import com.tag.routine.ui.theme.tabularNumbers
import com.tag.routine.ui.theme.tagBrand
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

/**
 * The v2.4 week selector: seven letters over seven progress rings, exactly like the
 * redesign sheet. A day's ring fills with its completion ratio — green for a perfect
 * day, amber for a past day that fell short, teal for today — while future days keep an
 * empty track. Tapping a day selects it; the selected day lifts onto a white pill.
 *
 * The strip always shows the calendar week that contains [selected], so navigating to
 * another day (or another week) keeps the selected day visible.
 */
@Composable
fun DayAdherenceStrip(
    selected: LocalDate,
    today: LocalDate,
    ratioFor: (LocalDate) -> Float,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    calendarType: CalendarType = CalendarType.GREGORIAN,
    firstDayOfWeek: (LocalDate) -> LocalDate = { date ->
        date.minusDays(((date.dayOfWeek.value - 1).toLong()))
    },
    hasItemsFor: (LocalDate) -> Boolean = { ratioFor(it) > 0f },
) {
    val brand = tagBrand()
    val level = LocalAnimationLevel.current
    val haptics = rememberTagHaptics()
    val appLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val fontScale = LocalDensity.current.fontScale
    val scrollable = fontScale > 1.3f
    val todayLabel = androidx.compose.ui.res.stringResource(com.tag.routine.R.string.day_today)

    val weekStart = remember(selected, firstDayOfWeek) { firstDayOfWeek(selected) }
    val dates = remember(weekStart) { (0L until 7L).map { weekStart.plusDays(it) } }

    Row(
        modifier = if (scrollable) {
            modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
        } else {
            modifier.fillMaxWidth()
        },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Top,
    ) {
        dates.forEach { date ->
            val isSelected = date == selected
            val isToday = date == today
            val isFuture = date.isAfter(today)
            val hasItems = hasItemsFor(date)
            val ratio = ratioFor(date).coerceIn(0f, 1f)
            val ringColor = when {
                isToday -> MaterialTheme.colorScheme.primary
                isFuture -> brand.ringTrack
                ratio >= 0.999f -> brand.success
                ratio > 0f -> brand.warning
                else -> brand.ringTrack
            }
            val animatedRatio by animateFloatAsState(
                targetValue = if (isFuture) 0f else ratio,
                animationSpec = if (level.allowsMotion) TagMotion.standardTween() else TagMotion.instantTween(0),
                label = "day-ring-$date",
            )

            Column(
                modifier = (if (scrollable) Modifier.width(52.dp) else Modifier.weight(1f))
                    .pressScale(pressedScale = 0.92f)
                    .clip(RoundedCornerShape(18.dp))
                    .then(
                        if (isSelected) {
                            Modifier
                                .shadow(
                                    elevation = 2.dp,
                                    shape = RoundedCornerShape(18.dp),
                                    clip = false,
                                )
                                .background(MaterialTheme.colorScheme.surface)
                        } else {
                            Modifier
                        },
                    )
                    .clickable {
                        haptics(HapticKind.TICK)
                        onSelect(date)
                    }
                    .semantics {
                        contentDescription = buildString {
                            append(Dates.full(date, appLocale, calendarType))
                            if (isToday) append(", " + todayLabel)
                            if (hasItems && !isFuture) {
                                append(", " + Dates.formatPercent((ratio * 100).roundToInt(), appLocale))
                            }
                        }
                        this.selected = isSelected
                    }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = Dates.shortDayName(date, appLocale),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = when {
                        isToday -> MaterialTheme.colorScheme.primary
                        isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier.size(36.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val trackColor = if (hasItems || isToday) {
                        brand.ringTrack
                    } else {
                        brand.ringTrack.copy(alpha = 0.55f)
                    }
                    Canvas(modifier = Modifier.size(36.dp)) {
                        val stroke = 2.6.dp.toPx()
                        val inset = stroke / 2f
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        val topLeft = Offset(inset, inset)
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                        if (animatedRatio > 0.001f) {
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedRatio,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                            )
                        }
                    }
                    Text(
                        text = Dates.formatDigits(Dates.dayOfMonth(date, calendarType).toString(), appLocale),
                        style = MaterialTheme.typography.titleMedium.tabularNumbers(),
                        fontSize = 15.sp,
                        color = when {
                            isToday -> MaterialTheme.colorScheme.primary
                            isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}
