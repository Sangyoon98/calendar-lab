package net.megastudy.feature.calendar.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.zIndex
import kotlinx.coroutines.CoroutineScope
import net.megastudy.feature.calendar.core.weekDays
import java.time.LocalDate

/**
 * 주간, 월간, 전체 높이 월간의 세 단계([CalendarMode])를 오가는 캘린더.
 *
 * 좌우로 넘기면 주간에서는 한 주, 그 밖에는 한 달을 이동한다.
 * 전체 높이 단계는 이 캘린더가 받을 수 있는 가장 큰 높이를 채우므로, Column 안에서 목록보다 먼저 두면
 * 화면에 남은 높이를 다 차지하고 목록은 가려진다.
 * 접고 펴는 제스처는 여기에 걸려 있지 않다. 끌 수 있게 할 영역(보통 화면 전체)에 [calendarCollapseGestures]를 붙인다.
 *
 * @param selectedDate 고른 날짜. 접을 때 남길 주와 펼칠 때 보여 줄 달을 정하는 데 쓴다
 * @param rowHeight 주간 단계에서 한 주의 높이. 월간과 전체 높이 단계에서는 캘린더 높이를 주 수로 나눈 만큼이 된다
 * @param monthHeightFraction 월간 단계의 캘린더가 받을 수 있는 가장 큰 높이에서 차지하는 비율
 * @param outDateAlpha 월간에서 앞뒤 달 날짜의 투명도. 접힐수록 1에 가까워져 주간에서는 흐리지 않다
 */
@Composable
fun CollapsibleCalendar(
    modifier: Modifier = Modifier,
    state: CollapsibleCalendarState,
    selectedDate: LocalDate,
    rowHeight: Dp,
    monthHeightFraction: Float = 0.5f,
    outDateAlpha: Float = 0.35f,
    dayContent: @Composable (date: LocalDate) -> Unit,
) {
    val rowHeightPx = with(LocalDensity.current) { rowHeight.toPx() }
    SideEffect {
        state.selectedDate = selectedDate
        state.rowHeightPx = rowHeightPx
        state.monthHeightFraction = monthHeightFraction
    }
    LaunchedEffect(state) { state.keepMonthAlignedWithWeek() }

    val isMonth = state.mode != CalendarMode.Week

    Box(
        modifier = modifier
            .fillMaxWidth()
            // 접힘 정도를 배치 단계에서 읽어, 끄는 동안 다시 컴포지션하지 않고 높이만 바꾼다.
            .layout { measurable, constraints ->
                // 높이 제한이 없는 곳(세로 스크롤 안)에서는 여섯 주가 주간 높이로 들어가는 만큼을 가장 큰 높이로 본다.
                state.fullHeightPx = if (constraints.hasBoundedHeight) {
                    constraints.maxHeight
                } else {
                    state.monthPagerHeightPx()
                }
                val height = state.heightPx()
                val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = height))
                layout(placeable.width, height) { placeable.place(0, 0) }
            }
            .clipToBounds(),
    ) {
        // 두 캘린더를 모두 그려 두고 보이는 쪽만 위로 올린다. 바꾸는 순간 새로 그리느라 끊기지 않는다.
        HorizontalPager(
            state = state.monthPagerState,
            modifier = Modifier
                .visibleIf(isMonth)
                .wrapContentHeight(align = Alignment.Top, unbounded = true)
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(Constraints.fixed(constraints.maxWidth, state.monthPagerHeightPx()))
                    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                }
                .graphicsLayer { translationY = state.monthOffsetY() },
            verticalAlignment = Alignment.Top,
            userScrollEnabled = isMonth && state.isSettledOnMonth,
            key = { it },
        ) { page ->
            val month = state.monthPages.monthAt(page)
            MonthGrid(
                month = month,
                firstDayOfWeek = state.firstDayOfWeek,
                rowHeightPx = { state.monthRowHeightPx(month) },
                outDateAlpha = { 1f + (outDateAlpha - 1f) * state.expandProgress.coerceAtMost(1f) },
                dayContent = dayContent,
            )
        }
        HorizontalPager(
            state = state.weekPagerState,
            modifier = Modifier
                .visibleIf(!isMonth)
                .height(rowHeight),
            // 한 주는 가벼우므로 양옆 주를 미리 그려 두어 넘기기 시작할 때 끊기지 않게 한다.
            beyondViewportPageCount = 1,
            userScrollEnabled = !isMonth,
            key = { it },
        ) { page ->
            val days = remember(page) { weekDays(state.weekPages.weekStartAt(page)) }
            WeekRow(
                modifier = Modifier.fillMaxSize(),
                days = days,
                dayContent = dayContent,
            )
        }
    }
}

/**
 * 이 영역 어디서든 위아래로 끌어 [state]의 캘린더를 접고 편다. 보통 캘린더와 목록을 함께 담은 화면 전체에 붙인다.
 * 한 번 끌 때 한 단계씩만 넘어간다.
 *
 * 안에 세로로 스크롤되는 목록이 있으면 위로 밀 때는 캘린더가 먼저 접힌 뒤 목록이 스크롤되고,
 * 아래로 당길 때는 목록이 맨 위에 닿은 뒤 캘린더가 펴진다.
 */
@Composable
fun Modifier.calendarCollapseGestures(state: CollapsibleCalendarState): Modifier {
    val scope = rememberCoroutineScope()
    val draggableState = rememberDraggableState { delta ->
        state.beginDrag()
        state.dragBy(delta)
    }
    val nestedScrollConnection = remember(state, scope) { CollapseNestedScrollConnection(state, scope) }
    return nestedScroll(nestedScrollConnection)
        .draggable(
            state = draggableState,
            orientation = Orientation.Vertical,
            onDragStopped = { velocity -> state.endDrag(scope, velocity) },
        )
}

/** 안쪽 목록의 스크롤을 캘린더 접힘과 나눠 쓴다 */
private class CollapseNestedScrollConnection(
    private val state: CollapsibleCalendarState,
    private val scope: CoroutineScope,
) : NestedScrollConnection {

    /** 위로 밀면 목록보다 캘린더가 먼저 접힌다 */
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput || available.y >= 0f) return Offset.Zero
        if (state.mode == CalendarMode.Week) return Offset.Zero
        state.beginDrag()
        return Offset(0f, state.dragBy(available.y))
    }

    /** 목록이 맨 위에 닿은 뒤에도 아래로 당기면 캘린더가 펴진다 */
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput || available.y <= 0f) return Offset.Zero
        state.beginDrag()
        return Offset(0f, state.dragBy(available.y))
    }

    /** 접고 펴다 손을 떼면 가까운 단계로 붙이고, 그 힘이 목록을 굴리지 않게 한다 */
    override suspend fun onPreFling(available: Velocity): Velocity {
        if (!state.isDragging) return Velocity.Zero
        // 이미 단계에 딱 맞게 멈췄으면 마무리만 하고 목록은 그대로 굴러가게 둔다.
        val isBetweenModes = state.isBetweenModes
        state.endDrag(scope, available.y)
        return if (isBetweenModes) available else Velocity.Zero
    }
}

/** 가려진 쪽은 그리지 않고 아래에 깔아 터치와 화면 읽기에서 뺀다 */
private fun Modifier.visibleIf(visible: Boolean): Modifier =
    zIndex(if (visible) 1f else 0f)
        .graphicsLayer { alpha = if (visible) 1f else 0f }
        .then(if (visible) Modifier else Modifier.clearAndSetSemantics { })
