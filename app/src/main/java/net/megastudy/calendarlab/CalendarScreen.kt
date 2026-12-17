package net.megastudy.calendarlab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import net.megastudy.calendarlab.component.CalendarDatePickerDialog
import net.megastudy.calendarlab.component.CalendarHeader
import net.megastudy.calendarlab.component.CalendarLegend
import net.megastudy.calendarlab.component.DayCell
import net.megastudy.calendarlab.component.DaysOfWeekRow
import net.megastudy.calendarlab.component.SchedulePanel
import net.megastudy.calendarlab.component.ScheduleRegisterDialog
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

private val CardShape = RoundedCornerShape(24.dp)

/**
 * @param isSplitLayout true면 캘린더와 일정 패널을 카드 두 장으로 좌우에 나란히 두고, false면 위아래로 둔다.
 * 좌우 배치에서는 캘린더를 접고 펼 수 없으므로 [calendarState]가 [CalendarMode.Full]에서 시작해야 한다
 * @param onLayoutToggle 좌우 배치와 위아래 배치를 바꾸는 버튼을 눌렀을 때. null이면 버튼을 보이지 않는다(폰, 태블릿 세로)
 */
@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    state: CalendarState,
    calendarState: CollapsibleCalendarState,
    isSplitLayout: Boolean,
    onAction: (CalendarAction) -> Unit,
    onLayoutToggle: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    // 날짜를 고르면 그 날짜가 보이는 곳으로 캘린더도 함께 넘긴다.
    // 날짜 칸, 오늘 버튼, 월 제목의 날짜 선택, 일정 등록이 모두 같은 길을 탄다.
    val showDate: (LocalDate) -> Unit = { date ->
        onAction(CalendarAction.SelectDate(date))
        scope.launch { calendarState.animateScrollToDate(date) }
    }

    if (isSplitLayout) {
        // 태블릿 가로의 좌우 배치. 기획서 화면 예시대로 월간 캘린더 카드와 일정 카드를 1:1로 둔다. 접고 펴는 제스처는 없다.
        Row(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = CardShape,
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    CalendarPane(
                        modifier = Modifier.weight(1f),
                        state = state,
                        calendarState = calendarState,
                        isSplitLayout = true,
                        onDateSelect = showDate,
                        onLayoutToggle = onLayoutToggle,
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp))
                    CalendarLegend()
                }
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = CardShape,
            ) {
                SelectedDatePanel(state = state, onAction = onAction)
            }
        }
    } else {
        // 폰, 태블릿 세로, 태블릿 가로의 위아래 배치. 화면 어디서든 위아래로 끌어 주간, 월간(아래 일정), 전체 화면 월간을 오간다.
        Column(
            modifier = modifier
                .fillMaxSize()
                .calendarCollapseGestures(calendarState),
        ) {
            CalendarPane(
                state = state,
                calendarState = calendarState,
                isSplitLayout = false,
                onDateSelect = showDate,
                onLayoutToggle = onLayoutToggle,
            )
            HorizontalDivider()
            SelectedDatePanel(
                modifier = Modifier.weight(1f),
                state = state,
                onAction = onAction,
            )
        }
    }

    if (state.isRegisterDialogVisible) {
        ScheduleRegisterDialog(
            initialDate = state.selectedDate,
            onDismiss = { onAction(CalendarAction.DismissRegister) },
            onRegister = { title, date, alarm ->
                onAction(CalendarAction.RegisterSchedule(title = title, date = date, alarm = alarm))
                scope.launch { calendarState.animateScrollToDate(date) }
            },
        )
    }
}

/** 월 제목, 요일 줄, 캘린더. 폰과 태블릿이 같이 쓴다 */
@Composable
private fun CalendarPane(
    modifier: Modifier = Modifier,
    state: CalendarState,
    calendarState: CollapsibleCalendarState,
    isSplitLayout: Boolean,
    onDateSelect: (LocalDate) -> Unit,
    onLayoutToggle: (() -> Unit)?,
) {
    val scope = rememberCoroutineScope()
    var isDatePickerVisible by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier) {
        CalendarHeader(
            month = calendarState.visibleMonth,
            layoutToggleLabel = onLayoutToggle?.let {
                stringResource(
                    if (isSplitLayout) R.string.calendar_layout_stacked else R.string.calendar_layout_split,
                )
            },
            onLayoutToggleClick = { onLayoutToggle?.invoke() },
            onTitleClick = { isDatePickerVisible = true },
            onPreviousClick = { scope.launch { calendarState.animateScrollByPage(-1) } },
            onNextClick = { scope.launch { calendarState.animateScrollByPage(1) } },
            onTodayClick = { onDateSelect(state.today) },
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
                onClick = { onDateSelect(date) },
            )
        }
    }

    if (isDatePickerVisible) {
        CalendarDatePickerDialog(
            initialDate = state.selectedDate,
            onDateSelected = onDateSelect,
            onDismiss = { isDatePickerVisible = false },
        )
    }
}

/** 고른 날짜의 일정 패널을 화면 상태와 잇는다 */
@Composable
private fun SelectedDatePanel(
    modifier: Modifier = Modifier,
    state: CalendarState,
    onAction: (CalendarAction) -> Unit,
) {
    SchedulePanel(
        modifier = modifier,
        date = state.selectedDate,
        schedules = state.schedules[state.selectedDate].orEmpty(),
        filter = state.filter,
        onFilterSelect = { onAction(CalendarAction.SelectFilter(it)) },
        onRegisterClick = { onAction(CalendarAction.ClickRegister) },
        onDeleteClick = { onAction(CalendarAction.DeleteSchedule(it.id)) },
    )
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

@Preview(widthDp = 1194, heightDp = 834)
@Composable
private fun CalendarScreenTabletLandscapePreview() {
    CalendarScreenPreview(mode = CalendarMode.Full, isSplitLayout = true, hasLayoutToggle = true)
}

@Preview(widthDp = 1194, heightDp = 834)
@Composable
private fun CalendarScreenTabletLandscapeStackedPreview() {
    CalendarScreenPreview(mode = CalendarMode.Month, hasLayoutToggle = true)
}

@Preview(widthDp = 834, heightDp = 1194)
@Composable
private fun CalendarScreenTabletPortraitPreview() {
    CalendarScreenPreview(mode = CalendarMode.Month)
}

@Composable
private fun CalendarScreenPreview(
    mode: CalendarMode,
    isSplitLayout: Boolean = false,
    hasLayoutToggle: Boolean = false,
) {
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
                isSplitLayout = isSplitLayout,
                onAction = {},
                onLayoutToggle = if (hasLayoutToggle) ({}) else null,
            )
        }
    }
}
