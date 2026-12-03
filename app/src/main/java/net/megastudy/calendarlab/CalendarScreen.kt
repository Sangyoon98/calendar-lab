package net.megastudy.calendarlab

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import net.megastudy.calendarlab.component.CalendarHeader
import net.megastudy.calendarlab.component.DayCell
import net.megastudy.calendarlab.component.DaysOfWeekRow
import net.megastudy.calendarlab.component.ScheduleList
import net.megastudy.calendarlab.model.FakeScheduleSource
import net.megastudy.calendarlab.model.Schedule
import net.megastudy.calendarlab.mvi.CalendarContract.CalendarAction
import net.megastudy.calendarlab.mvi.CalendarContract.CalendarState
import net.megastudy.feature.calendar.ui.CalendarMode
import net.megastudy.feature.calendar.ui.CollapsibleCalendar
import net.megastudy.feature.calendar.ui.CollapsibleCalendarState
import net.megastudy.feature.calendar.ui.calendarCollapseGestures
import net.megastudy.feature.calendar.ui.rememberCollapsibleCalendarState
import java.time.LocalDate
import java.time.YearMonth

/** 주간에서 한 주의 높이. 날짜 숫자와 점 한 줄이 들어간다 */
private val WeekRowHeight = 56.dp

/**
 * @param isTabletLandscape true면 캘린더와 일정 목록을 좌우로 나란히 두고, false(폰, 태블릿 세로)면 위아래로 둔다.
 * 좌우 배치에서는 캘린더를 접고 펼 수 없으므로 [calendarState]가 [CalendarMode.Full]에서 시작해야 한다
 */
@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    state: CalendarState,
    calendarState: CollapsibleCalendarState,
    isTabletLandscape: Boolean,
    onAction: (CalendarAction) -> Unit,
) {
    val selectedSchedules = state.schedules[state.selectedDate].orEmpty()

    if (isTabletLandscape) {
        // 태블릿 가로는 월간 캘린더가 왼쪽 절반을 다 채우고, 고른 날짜의 일정이 오른쪽에 온다. 접고 펴는 제스처는 없다.
        Row(modifier = modifier.fillMaxSize()) {
            CalendarPane(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                state = state,
                calendarState = calendarState,
                onAction = onAction,
            )
            VerticalDivider()
            ScheduleList(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                date = state.selectedDate,
                schedules = selectedSchedules,
            )
        }
    } else {
        // 폰과 태블릿 세로. 삼성 캘린더처럼 손잡이 없이 화면 어디서든 위아래로 끌어 주간, 월간(아래 목록), 전체 화면 월간을 오간다.
        Column(
            modifier = modifier
                .fillMaxSize()
                .calendarCollapseGestures(calendarState),
        ) {
            CalendarPane(
                state = state,
                calendarState = calendarState,
                onAction = onAction,
            )
            HorizontalDivider()
            ScheduleList(
                modifier = Modifier.weight(1f),
                date = state.selectedDate,
                schedules = selectedSchedules,
            )
        }
    }
}

/** 월 제목, 요일 줄, 캘린더. 폰과 태블릿이 같이 쓴다 */
@Composable
private fun CalendarPane(
    modifier: Modifier = Modifier,
    state: CalendarState,
    calendarState: CollapsibleCalendarState,
    onAction: (CalendarAction) -> Unit,
) {
    val scope = rememberCoroutineScope()
    // 날짜를 고르면 그 날짜가 보이는 곳으로 캘린더도 함께 넘긴다. 앞뒤 달 날짜를 눌렀을 때와 오늘 버튼이 같은 길을 탄다.
    val showDate: (LocalDate) -> Unit = { date ->
        onAction(CalendarAction.SelectDate(date))
        scope.launch { calendarState.animateScrollToDate(date) }
    }

    Column(modifier = modifier) {
        CalendarHeader(
            month = calendarState.visibleMonth,
            onPreviousClick = { scope.launch { calendarState.animateScrollByPage(-1) } },
            onNextClick = { scope.launch { calendarState.animateScrollByPage(1) } },
            onTodayClick = { showDate(state.today) },
        )
        DaysOfWeekRow(firstDayOfWeek = calendarState.firstDayOfWeek)
        CollapsibleCalendar(
            state = calendarState,
            selectedDate = state.selectedDate,
            rowHeight = WeekRowHeight,
        ) { date ->
            DayCell(
                date = date,
                isSelected = date == state.selectedDate,
                isToday = date == state.today,
                markers = state.dayMarkers[date].orEmpty(),
                onClick = { showDate(date) },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CalendarScreenWeekPreview() {
    CalendarScreenPreview(mode = CalendarMode.Week)
}

@PreviewLightDark
@Composable
private fun CalendarScreenMonthPreview() {
    CalendarScreenPreview(mode = CalendarMode.Month)
}

@PreviewLightDark
@Composable
private fun CalendarScreenFullPreview() {
    CalendarScreenPreview(mode = CalendarMode.Full)
}

@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun CalendarScreenTabletLandscapePreview() {
    CalendarScreenPreview(mode = CalendarMode.Full, isTabletLandscape = true)
}

@Preview(widthDp = 800, heightDp = 1280)
@Composable
private fun CalendarScreenTabletPortraitPreview() {
    CalendarScreenPreview(mode = CalendarMode.Month)
}

@Composable
private fun CalendarScreenPreview(mode: CalendarMode, isTabletLandscape: Boolean = false) {
    val today = LocalDate.of(2026, 11, 23)
    val schedules = FakeScheduleSource.schedulesIn(YearMonth.from(today)).groupBy(Schedule::date)

    CalendarLabTheme {
        Surface {
            CalendarScreen(
                state = CalendarState(
                    today = today,
                    selectedDate = today,
                    schedules = schedules,
                    dayMarkers = schedules.mapValues { (_, list) -> list.map(Schedule::type).distinct() },
                ),
                calendarState = rememberCollapsibleCalendarState(initialDate = today, initialMode = mode),
                isTabletLandscape = isTabletLandscape,
                onAction = {},
            )
        }
    }
}
