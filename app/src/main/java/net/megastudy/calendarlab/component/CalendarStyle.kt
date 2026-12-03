package net.megastudy.calendarlab.component

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import net.megastudy.calendarlab.R
import net.megastudy.calendarlab.model.ScheduleType
import java.time.DayOfWeek

// 스마트러닝으로 옮길 때는 AppTheme.colors 토큰으로 바꾼다.
private val SaturdayColor = Color(0xFF2F6BFF)

internal val ScheduleType.color: Color
    get() = when (this) {
        ScheduleType.ACADEMIC -> Color(0xFFF08A24)
        ScheduleType.COURSE -> Color(0xFF18A957)
        ScheduleType.PERSONAL -> Color(0xFF2F6BFF)
    }

@get:StringRes
internal val ScheduleType.labelRes: Int
    get() = when (this) {
        ScheduleType.ACADEMIC -> R.string.schedule_type_academic
        ScheduleType.COURSE -> R.string.schedule_type_course
        ScheduleType.PERSONAL -> R.string.schedule_type_personal
    }

/** 요일 글자색. 일요일은 빨강, 토요일은 파랑, 나머지는 기본 글자색 */
@Composable
internal fun dayOfWeekColor(dayOfWeek: DayOfWeek): Color = when (dayOfWeek) {
    DayOfWeek.SUNDAY -> MaterialTheme.colorScheme.error
    DayOfWeek.SATURDAY -> SaturdayColor
    else -> MaterialTheme.colorScheme.onSurface
}
