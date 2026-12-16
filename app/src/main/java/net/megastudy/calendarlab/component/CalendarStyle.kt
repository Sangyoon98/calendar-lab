package net.megastudy.calendarlab.component

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import net.megastudy.calendarlab.R
import net.megastudy.calendarlab.model.AcademicKind
import net.megastudy.calendarlab.model.ScheduleAlarm
import net.megastudy.calendarlab.model.ScheduleFilter
import net.megastudy.calendarlab.model.ScheduleType
import java.time.DayOfWeek

// 스마트러닝으로 옮길 때는 AppTheme.colors 토큰으로 바꾼다.
private val SaturdayColor = Color(0xFF3B5BDB)

internal val ScheduleType.color: Color
    get() = when (this) {
        ScheduleType.ACADEMIC -> Color(0xFFF0801A)
        ScheduleType.PERSONAL -> Color(0xFF2F6BE6)
    }

@get:StringRes
internal val ScheduleType.labelRes: Int
    get() = when (this) {
        ScheduleType.ACADEMIC -> R.string.schedule_type_academic
        ScheduleType.PERSONAL -> R.string.schedule_type_personal
    }

/** 일정 목록에서 묶음 제목으로 쓰는 이름 */
@get:StringRes
internal val ScheduleType.sectionLabelRes: Int
    get() = when (this) {
        ScheduleType.ACADEMIC -> R.string.schedule_filter_academic
        ScheduleType.PERSONAL -> R.string.schedule_filter_personal
    }

@get:StringRes
internal val ScheduleFilter.labelRes: Int
    get() = when (this) {
        ScheduleFilter.ALL -> R.string.schedule_filter_all
        ScheduleFilter.ACADEMIC -> R.string.schedule_filter_academic
        ScheduleFilter.PERSONAL -> R.string.schedule_filter_personal
    }

@get:StringRes
internal val AcademicKind.labelRes: Int
    get() = when (this) {
        AcademicKind.ADMISSION -> R.string.schedule_academic_admission
        AcademicKind.SCHOOL -> R.string.schedule_academic_school
    }

@get:StringRes
internal val ScheduleAlarm.labelRes: Int
    get() = when (this) {
        ScheduleAlarm.SAME_DAY_9AM -> R.string.schedule_alarm_same_day_9am
        ScheduleAlarm.ONE_DAY_BEFORE -> R.string.schedule_alarm_one_day_before
        ScheduleAlarm.THREE_DAYS_BEFORE -> R.string.schedule_alarm_three_days_before
    }

/** 요일 글자색. 일요일은 빨강, 토요일은 파랑, 나머지는 기본 글자색 */
@Composable
internal fun dayOfWeekColor(dayOfWeek: DayOfWeek): Color = when (dayOfWeek) {
    DayOfWeek.SUNDAY -> MaterialTheme.colorScheme.error
    DayOfWeek.SATURDAY -> SaturdayColor
    else -> MaterialTheme.colorScheme.onSurface
}
