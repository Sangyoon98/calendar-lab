package net.megastudy.calendarlab.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import net.megastudy.calendarlab.model.ScheduleType
import java.time.LocalDate

private val CellInset = 2.dp
private val CellCorner = 12.dp
private val NumberTop = 8.dp
private val NumberSize = 28.dp
private val DotTop = 4.dp
private val DotSize = 5.dp
private val DotGap = 3.dp

/**
 * 날짜 칸 하나. 날짜 숫자 아래에 일정 종류별 점을 찍는다.
 *
 * 한 화면에 100칸 넘게 그려지고 달을 넘길 때마다 한 달 치가 새로 만들어지므로,
 * 선택 배경·오늘 표시·점은 하위 컴포저블로 쌓지 않고 한 번에 직접 그린다.
 *
 * @param markers 찍을 점의 일정 종류
 */
@Composable
fun DayCell(
    modifier: Modifier = Modifier,
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    markers: List<ScheduleType>,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val selectedColor = colors.secondaryContainer
    val todayColor = colors.inverseSurface

    Box(
        modifier = modifier
            .selectable(
                selected = isSelected,
                interactionSource = null,
                indication = null,
                onClick = onClick,
            )
            .drawBehind {
                if (isSelected) {
                    val inset = CellInset.toPx()
                    drawRoundRect(
                        color = selectedColor,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        cornerRadius = CornerRadius(CellCorner.toPx()),
                    )
                }
                val numberRadius = NumberSize.toPx() / 2
                if (isToday) {
                    drawCircle(
                        color = todayColor,
                        radius = numberRadius,
                        center = Offset(size.width / 2, NumberTop.toPx() + numberRadius),
                    )
                }
                val dot = DotSize.toPx()
                val step = dot + DotGap.toPx()
                val firstCenterX = (size.width - (markers.size - 1) * step) / 2
                val centerY = NumberTop.toPx() + NumberSize.toPx() + DotTop.toPx() + dot / 2
                markers.forEachIndexed { index, type ->
                    drawCircle(
                        color = type.color,
                        radius = dot / 2,
                        center = Offset(firstCenterX + index * step, centerY),
                    )
                }
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        Text(
            modifier = Modifier
                .padding(top = NumberTop)
                .height(NumberSize)
                .wrapContentHeight(),
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isToday) colors.inverseOnSurface else dayOfWeekColor(date.dayOfWeek),
        )
    }
}
