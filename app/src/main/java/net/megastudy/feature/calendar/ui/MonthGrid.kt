package net.megastudy.feature.calendar.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import net.megastudy.feature.calendar.core.weeks
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

/**
 * 한 달을 주 단위 행으로 그린다.
 *
 * 날짜 칸의 크기와 위치만 정하고, 칸 안에 무엇을 그릴지는 [dayContent]에 맡긴다.
 *
 * @param rowHeightPx 한 주의 높이(px). null이면 주어진 높이를 주 수(4~6)대로 똑같이 나누므로 높이가 정해진 곳에 둬야 한다.
 * 배치 단계에서 읽으므로 값이 계속 바뀌어도 다시 컴포지션하지 않는다
 * @param outDateAlpha 앞뒤 달에서 채운 날짜의 투명도. 그리는 단계에서 읽으므로 값이 계속 바뀌어도 다시 컴포지션하지 않는다
 */
@Composable
fun MonthGrid(
    modifier: Modifier = Modifier,
    month: YearMonth,
    firstDayOfWeek: DayOfWeek,
    rowHeightPx: (() -> Float)? = null,
    outDateAlpha: () -> Float = { 1f },
    dayContent: @Composable (date: LocalDate) -> Unit,
) {
    val weeks = remember(month, firstDayOfWeek) { month.weeks(firstDayOfWeek) }

    Layout(
        modifier = modifier,
        content = {
            weeks.forEach { week ->
                WeekRow(days = week) { date ->
                    if (YearMonth.from(date) == month) {
                        dayContent(date)
                    } else {
                        Box(
                            modifier = Modifier.graphicsLayer { alpha = outDateAlpha() },
                            propagateMinConstraints = true,
                        ) {
                            dayContent(date)
                        }
                    }
                }
            }
        },
    ) { measurables, constraints ->
        val rowHeight = rowHeightPx?.invoke() ?: (constraints.maxHeight.toFloat() / measurables.size)
        // 행 경계를 누적 높이에서 반올림해, 소수 높이여도 행 사이가 벌어지거나 겹치지 않게 한다.
        val tops = IntArray(measurables.size + 1) { (it * rowHeight).roundToInt() }
        val placeables = measurables.mapIndexed { index, measurable ->
            measurable.measure(Constraints.fixed(constraints.maxWidth, tops[index + 1] - tops[index]))
        }
        layout(constraints.maxWidth, tops.last()) {
            placeables.forEachIndexed { index, placeable -> placeable.place(0, tops[index]) }
        }
    }
}

/** 한 주를 7등분한 칸으로 그린다. 월 그리드의 행과 주간 캘린더가 함께 쓴다 */
@Composable
fun WeekRow(
    modifier: Modifier = Modifier,
    days: List<LocalDate>,
    dayContent: @Composable (date: LocalDate) -> Unit,
) {
    Row(modifier = modifier.fillMaxWidth()) {
        days.forEach { date ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                propagateMinConstraints = true,
            ) {
                dayContent(date)
            }
        }
    }
}
