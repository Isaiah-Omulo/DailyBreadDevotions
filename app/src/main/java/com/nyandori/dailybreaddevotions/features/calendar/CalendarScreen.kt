package com.nyandori.dailybreaddevotions.features.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import com.nyandori.dailybreaddevotions.core.data.entities.CalendarEntity
import com.nyandori.dailybreaddevotions.core.data.model.JsonCelebration
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    uiState: CalendarUiState,
    onDateClick: (LocalDate) -> Unit,
    onMonthScroll: (YearMonth) -> Unit
) {
    val currentMonth = remember { YearMonth.now() }
    val startMonth = remember { currentMonth.minusMonths(120) } // Approx 10 years back
    val endMonth = remember { currentMonth.plusMonths(120) } // Approx 10 years forward
    val daysOfWeek = remember { daysOfWeek() }

    val state = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = currentMonth,
        firstDayOfWeek = firstDayOfWeekFromLocale()
    )

    // A side-effect to load data when the visible month changes
    LaunchedEffect(state.firstVisibleMonth) {
        onMonthScroll(state.firstVisibleMonth.yearMonth)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "${state.firstVisibleMonth.yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${state.firstVisibleMonth.yearMonth.year}"
                    )
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            HorizontalCalendar(
                state = state,
                dayContent = { day ->
                    Day(
                        day = day,
                        isSelected = uiState.selectedDate == day.date,
                        dayData = uiState.visibleDates[day.date],
                        onClick = { onDateClick(it) }
                    )
                },
                monthHeader = { DaysOfWeekTitle(daysOfWeek = daysOfWeek) }
            )
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            DayDetailPane(
                dayData = uiState.visibleDates[uiState.selectedDate],
                isLoading = uiState.isLoading
            )
        }
    }
}

@Composable
private fun Day(
    day: CalendarDay,
    isSelected: Boolean,
    dayData: CalendarEntity?,
    onClick: (LocalDate) -> Unit
) {
    val backgroundColor = if (isSelected) {
        dayData?.celebrations?.firstOrNull()?.let { getLiturgicalColor(it.colour) } ?: MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }

    val textColor = when {
        isSelected -> contentColorFor(backgroundColor)
        day.position == DayPosition.MonthDate -> MaterialTheme.colorScheme.onSurface
        else -> Color.Gray
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(color = backgroundColor)
            .clickable(
                enabled = day.position == DayPosition.MonthDate,
                onClick = { onClick(day.date) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.date.dayOfMonth.toString(),
            color = textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DaysOfWeekTitle(daysOfWeek: List<DayOfWeek>) {
    Row(modifier = Modifier.fillMaxWidth()) {
        for (dayOfWeek in daysOfWeek) {
            Text(
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DayDetailPane(dayData: CalendarEntity?, isLoading: Boolean) {
    if (isLoading && dayData == null) { // Show loading only if there's no data to display yet
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (dayData == null) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Select a date to see its liturgical details and readings.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        return
    }

    LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp)) {
        item {
            Text(
                text = dayData.pageTitle?.takeIf { it.isNotBlank() } ?: dayData.celebrations.firstOrNull()?.title ?: "Liturgical Day",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${dayData.season?.replaceFirstChar { it.uppercase() }} - Week ${dayData.seasonWeek}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        items(dayData.celebrations) { celebration ->
            CelebrationItem(celebration = celebration)
        }
        item {
            Divider(modifier = Modifier.padding(vertical = 16.dp))
        }

        dayData.saintName?.takeIf { it.isNotBlank() }?.let { saintName ->
            item {
                SaintOfTheDayItem(
                    name = saintName,
                    facts = dayData.saintFacts ?: "",
                    bio = dayData.saintBio ?: ""
                )
            }
            item { Divider(modifier = Modifier.padding(vertical = 16.dp)) }
        }

        item {
            dayData.readingsChapters?.let {
                Text(
                    text = it.replace("\n", " • "),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }
        }

        dayData.firstReadings?.takeIf { it.isNotBlank() && it != "no" }?.let { text ->
            item { ReadingItem("First Reading", dayData.firstBibleChapter ?: "", text) }
        }
        dayData.responsorialPsalmReading?.takeIf { it.isNotBlank() && it != "no" }?.let { text ->
            item { ReadingItem("Responsorial Psalm", dayData.bibleChapterResponse ?: "", text) }
        }
        dayData.secondReadings?.takeIf { it.isNotBlank() && it != "no" }?.let { text ->
            item { ReadingItem("Second Reading", dayData.secondBibleChapter ?: "", text) }
        }
        dayData.gospelAcclamation?.takeIf { it.isNotBlank() && it != "no" }?.let { text ->
            item { ReadingItem("Gospel Acclamation", dayData.gospelAcclamationChapter ?: "", text) }
        }
        dayData.gospelReadings?.takeIf { it.isNotBlank() && it != "no" }?.let { text ->
            item { ReadingItem("Gospel", dayData.bibleGospelCh