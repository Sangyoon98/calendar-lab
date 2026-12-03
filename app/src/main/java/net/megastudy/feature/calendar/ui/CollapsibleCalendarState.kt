package net.megastudy.feature.calendar.ui

import androidx.compose.animation.core.animate
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import net.megastudy.feature.calendar.core.MAX_WEEKS_IN_MONTH
import net.megastudy.feature.calendar.core.MonthPages
import net.megastudy.feature.calendar.core.WeekPages
import net.megastudy.feature.calendar.core.startOfWeek
import net.megastudy.feature.calendar.core.weekCount
import net.megastudy.feature.calendar.core.weekIndexOf
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 캘린더를 펼친 단계.
 *
 * - [Week]: 한 주만 보인다
 * - [Month]: 한 달이 주어진 높이의 일부(기본 절반)를 차지하고, 남는 자리에 다른 내용(일정 목록)이 온다
 * - [Full]: 한 달이 주어진 높이를 다 채운다
 */
enum class CalendarMode { Week, Month, Full }

/**
 * [CollapsibleCalendar]의 상태. 펼친 단계와 그 사이를 오가는 정도, 좌우 스크롤 위치를 가진다.
 *
 * 월간 캘린더를 한 주 높이까지 접은 모습이 주간 캘린더와 같으므로, 접고 펴는 동안에는 월간 캘린더만 보여 주고
 * 다 접히면 같은 주를 가리키는 주간 캘린더로 바꾼다.
 */
@Stable
class CollapsibleCalendarState internal constructor(
    internal val monthPagerState: PagerState,
    internal val weekPagerState: PagerState,
    internal val monthPages: MonthPages,
    internal val weekPages: WeekPages,
    val firstDayOfWeek: DayOfWeek,
    modeState: MutableState<CalendarMode>,
) {
    /**
     * 마지막으로 멈춘 단계. 접고 펴는 도중에는 직전 단계가 남아 있다.
     * 다만 [CalendarMode.Week]에서 펴기 시작하면 바로 [CalendarMode.Month]가 된다.
     */
    var mode: CalendarMode by modeState
        private set

    /** 펼친 정도. 단계의 순번과 같아서 0이면 한 주, 1이면 한 달, 2면 전체 높이다 */
    internal var expandProgress: Float by mutableFloatStateOf(mode.ordinal.toFloat())
        private set

    /** 한 달 이상 펼친 단계에 멈춰 있다. 이때만 월을 좌우로 넘길 수 있다 */
    internal val isSettledOnMonth: Boolean by derivedStateOf { expandProgress == 1f || expandProgress == 2f }

    /** 단계 사이 어딘가에 걸쳐 있다 */
    internal val isBetweenModes: Boolean get() = expandProgress != floor(expandProgress)

    /** 화면이 고른 날짜. [CollapsibleCalendar]가 넣어 준다 */
    internal var selectedDate: LocalDate by mutableStateOf(LocalDate.ofEpochDay(0))

    /** 주간 단계에서 한 주의 높이(px). [CollapsibleCalendar]가 넣어 준다 */
    internal var rowHeightPx: Float = 0f

    /** 월간 단계의 캘린더가 [fullHeightPx]에서 차지하는 비율. [CollapsibleCalendar]가 넣어 준다 */
    internal var monthHeightFraction: Float = 0.5f

    /** 캘린더가 쓸 수 있는 가장 큰 높이(px). [CollapsibleCalendar]가 배치할 때 넣어 준다 */
    internal var fullHeightPx: Int by mutableIntStateOf(0)

    /** 손으로 끌고 있다. 한 번 끄는 동안에는 한 단계만 넘어간다 */
    internal var isDragging: Boolean = false
        private set

    /** 접을 때 남길 주를 정하는 날짜. 이 날짜가 있는 주가 접힌 뒤에도 보인다 */
    private var focusDate: LocalDate by mutableStateOf(currentWeekStart)

    private var dragMin = 0f
    private var dragMax = MAX_PROGRESS
    private var settleJob: Job? = null

    private val currentMonth: YearMonth get() = monthPages.monthAt(monthPagerState.currentPage)

    private val currentWeekStart: LocalDate get() = weekPages.weekStartAt(weekPagerState.currentPage)

    /** 제목에 쓸 월. 주간에서는 그 주의 가운데 날이 속한 월이다 */
    val visibleMonth: YearMonth
        get() = if (mode == CalendarMode.Week) YearMonth.from(currentWeekStart.plusDays(3)) else currentMonth

    /** 스크롤이 멈춘 뒤 확정된 월. 데이터 조회처럼 스크롤 중에 반복하면 안 되는 일에 쓴다 */
    val settledMonth: YearMonth
        get() = if (mode == CalendarMode.Week) {
            YearMonth.from(weekPages.weekStartAt(weekPagerState.settledPage))
        } else {
            monthPages.monthAt(monthPagerState.settledPage)
        }

    /** [date]가 보이도록 좌우로 넘긴다. 주간이면 그 주로, 아니면 그 달로 간다 */
    suspend fun animateScrollToDate(date: LocalDate) {
        if (mode == CalendarMode.Week) {
            weekPagerState.animateScrollToPage(weekPages.pageOf(date))
        } else {
            monthPagerState.animateScrollToPage(monthPages.pageOf(YearMonth.from(date)))
        }
    }

    /** 보고 있는 단위(주 또는 월)로 [pages]만큼 넘긴다. 음수면 이전으로 간다 */
    suspend fun animateScrollByPage(pages: Int) {
        val pagerState = if (mode == CalendarMode.Week) weekPagerState else monthPagerState
        pagerState.animateScrollToPage((pagerState.currentPage + pages).coerceIn(0, pagerState.pageCount - 1))
    }

    /** 드래그 없이 단계를 바꾼다. 버튼이나 접근성 동작에서 쓴다 */
    suspend fun animateToMode(target: CalendarMode) {
        settleJob?.cancel()
        beginTransition()
        animateProgressTo(target.ordinal.toFloat())
    }

    /** 끌기 시작할 때 부른다. 끄는 동안 여러 번 불러도 처음 한 번만 적용된다 */
    internal fun beginDrag() {
        if (isDragging) return
        isDragging = true
        settleJob?.cancel()
        beginTransition()
        // 멈춰 있던 단계에서는 위아래 한 단계씩, 걸쳐 있었으면 그 구간 안에서만 움직인다.
        val progress = expandProgress
        dragMin = if (isBetweenModes) floor(progress) else max(progress - 1f, 0f)
        dragMax = if (isBetweenModes) ceil(progress) else min(progress + 1f, MAX_PROGRESS)
    }

    /** [deltaPx]만큼 접거나 편다. 실제로 움직인 거리(px)를 돌려준다. 더 움직일 수 없으면 0이다 */
    internal fun dragBy(deltaPx: Float): Float {
        var progress = expandProgress
        var remaining = deltaPx
        // 주간~월간과 월간~전체는 같은 거리에 변하는 정도가 달라, 구간을 넘어가면 남은 거리를 다음 구간에서 이어 쓴다.
        // 한 번 끄는 동안 걸칠 수 있는 구간은 둘뿐이라 두 번이면 충분하다.
        for (pass in 0 until 2) {
            if (remaining == 0f) break
            val expanding = remaining > 0f
            val segment = if (expanding) min(floor(progress), MAX_PROGRESS - 1f) else max(ceil(progress) - 1f, 0f)
            val range = segmentRangePx(segment)
            if (range <= 0f) break
            val bound = if (expanding) min(segment + 1f, dragMax) else max(segment, dragMin)
            val wanted = progress + remaining / range
            val next = if (expanding) min(wanted, bound) else max(wanted, bound)
            val reachedBound = next == bound
            remaining = if (reachedBound) remaining - (next - progress) * range else 0f
            progress = next
            if (bound == dragMin || bound == dragMax) break
        }
        expandProgress = progress
        return deltaPx - remaining
    }

    /** 손을 뗐을 때. 빠르게 밀었으면 민 방향의 단계로, 아니면 가까운 단계로 붙인다 */
    internal fun endDrag(scope: CoroutineScope, velocityPx: Float) {
        isDragging = false
        val progress = expandProgress
        val threshold = rowHeightPx * SETTLE_VELOCITY_ROWS_PER_SECOND
        val target = when {
            velocityPx > threshold -> ceil(progress)
            velocityPx < -threshold -> floor(progress)
            else -> progress.roundToInt().toFloat()
        }
        val range = segmentRangePx(min(floor(progress), MAX_PROGRESS - 1f))
        settleJob = scope.launch {
            animateProgressTo(target, initialVelocity = if (range > 0f) velocityPx / range else 0f)
        }
    }

    /** 캘린더 영역 높이(px) */
    internal fun heightPx(): Int = betweenModes(
        week = rowHeightPx,
        month = monthHeightPx,
        full = fullHeightPx.toFloat(),
    ).roundToInt()

    /** 월간 캘린더에 내어 줄 높이(px). 접힌 높이와 상관없이 가장 큰 경우에 맞춰 고정한다 */
    internal fun monthPagerHeightPx(): Int =
        max((rowHeightPx * MAX_WEEKS_IN_MONTH).roundToInt(), fullHeightPx)

    /**
     * [month]의 한 주 높이(px).
     * 월간과 전체 단계에서는 캘린더 높이를 그 달의 주 수로 나누므로, 주 수가 달라도 캘린더 높이는 같다.
     */
    internal fun monthRowHeightPx(month: YearMonth): Float {
        val weekCount = month.weekCount(firstDayOfWeek)
        return betweenModes(
            week = rowHeightPx,
            month = monthHeightPx / weekCount,
            full = fullHeightPx.toFloat() / weekCount,
        )
    }

    /** 한 달보다 접힌 만큼 월 그리드를 위로 올리는 거리(px). 다 접히면 남길 주가 맨 위에 온다 */
    internal fun monthOffsetY(): Float {
        val collapsed = 1f - expandProgress
        if (collapsed <= 0f) return 0f
        val focusRow = currentMonth.weekIndexOf(focusDate, firstDayOfWeek) ?: 0
        return -focusRow * monthRowHeightPx(currentMonth) * collapsed
    }

    /**
     * 월간 단계의 캘린더 높이(px).
     * 화면이 낮아 비율대로 하면 날짜 칸이 주간보다 납작해질 때는 여섯 주가 주간 높이로 들어갈 만큼은 잡는다.
     */
    private val monthHeightPx: Float
        get() = max(fullHeightPx * monthHeightFraction, rowHeightPx * MAX_WEEKS_IN_MONTH)
            .coerceAtMost(fullHeightPx.toFloat())

    /** 세 단계의 값 사이에서 지금 펼친 정도에 해당하는 값 */
    private fun betweenModes(week: Float, month: Float, full: Float): Float {
        val progress = expandProgress
        return if (progress <= 1f) week + (month - week) * progress else month + (full - month) * (progress - 1f)
    }

    /**
     * 주간으로 보는 동안 뒤에 가려진 월간 캘린더를 같은 주가 있는 달에 맞춰 둔다.
     * 그래야 펼치기 시작하는 순간 바로 월간 캘린더로 바꿔 보여 줄 수 있다.
     */
    internal suspend fun keepMonthAlignedWithWeek() {
        snapshotFlow {
            if (mode == CalendarMode.Week) monthPages.pageOf(monthOfWeek(currentWeekStart)) else null
        }.filterNotNull().collect { monthPagerState.scrollToPage(it) }
    }

    /** 주간일 때 그 주를 펼치면 보여 줄 월 */
    private fun monthOfWeek(weekStart: LocalDate): YearMonth =
        if (selectedDate.startOfWeek(firstDayOfWeek) == weekStart) {
            YearMonth.from(selectedDate)
        } else {
            YearMonth.from(weekStart)
        }

    /** 접거나 펴기 직전에 남길 주를 정한다. 주간이면 월간 캘린더로 바꾸고, 한 달보다 접힌 도중이면 그대로 이어 간다 */
    private fun beginTransition() {
        when {
            mode == CalendarMode.Week -> {
                focusDate = selectedDate.takeIf { it.startOfWeek(firstDayOfWeek) == currentWeekStart }
                    ?: currentWeekStart
                mode = CalendarMode.Month
            }

            expandProgress >= 1f -> {
                focusDate = selectedDate.takeIf { currentMonth.weekIndexOf(it, firstDayOfWeek) != null }
                    ?: currentMonth.atDay(1)
            }
        }
    }

    private suspend fun animateProgressTo(target: Float, initialVelocity: Float = 0f) {
        animate(
            initialValue = expandProgress,
            targetValue = target,
            initialVelocity = initialVelocity,
        ) { value, _ -> expandProgress = value.coerceIn(0f, MAX_PROGRESS) }

        if (target == 0f) {
            // 주간 캘린더를 같은 주에 맞춘 다음에 바꿔야 다른 주가 잠깐 비치지 않는다.
            weekPagerState.scrollToPage(weekPages.pageOf(focusDate))
        }
        mode = CalendarMode.entries[target.roundToInt()]
    }

    /** [segment]번째 구간을 끝에서 끝까지 움직이는 거리(px). 0은 주간~월간, 1은 월간~전체다 */
    private fun segmentRangePx(segment: Float): Float =
        if (segment < 1f) monthHeightPx - rowHeightPx else fullHeightPx - monthHeightPx

    private companion object {
        /** [CalendarMode.Full]의 펼친 정도 */
        const val MAX_PROGRESS = 2f

        /** 이보다 빠르게 밀고 손을 떼면 위치와 상관없이 민 방향의 단계로 간다 */
        const val SETTLE_VELOCITY_ROWS_PER_SECOND = 2f
    }
}

/**
 * @param initialDate 처음 보여줄 날짜. 이 날짜가 있는 달과 주에서 시작한다
 * @param initialMode 처음 단계. 화면이 복원될 때는 저장해 둔 값을 쓴다
 */
@Composable
fun rememberCollapsibleCalendarState(
    initialDate: LocalDate = LocalDate.now(),
    initialMode: CalendarMode = CalendarMode.Week,
    firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY,
): CollapsibleCalendarState {
    // 기준 날짜가 바뀌면 저장된 페이지 번호가 다른 달과 주를 가리키므로 함께 저장한다.
    val baseDate = rememberSaveable { initialDate }
    val monthPages = remember(baseDate) { MonthPages(YearMonth.from(baseDate)) }
    val weekPages = remember(baseDate, firstDayOfWeek) { WeekPages(baseDate.startOfWeek(firstDayOfWeek)) }
    val monthPagerState = rememberPagerState(
        initialPage = monthPages.pageOf(YearMonth.from(baseDate)),
    ) { monthPages.pageCount }
    val weekPagerState = rememberPagerState(
        initialPage = weekPages.pageOf(baseDate),
    ) { weekPages.pageCount }
    val modeState = rememberSaveable { mutableStateOf(initialMode) }

    return remember(monthPagerState, weekPagerState, monthPages, weekPages, firstDayOfWeek, modeState) {
        CollapsibleCalendarState(
            monthPagerState = monthPagerState,
            weekPagerState = weekPagerState,
            monthPages = monthPages,
            weekPages = weekPages,
            firstDayOfWeek = firstDayOfWeek,
            modeState = modeState,
        )
    }
}
