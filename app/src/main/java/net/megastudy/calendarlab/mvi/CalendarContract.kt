package net.megastudy.calendarlab.mvi

import net.megastudy.calendarlab.model.Schedule
import net.megastudy.calendarlab.model.ScheduleType
import java.time.LocalDate
import java.time.YearMonth

object CalendarContract {

    /**
     * @param schedules 불러온 달들의 일정. 날짜별로 묶여 있다
     * @param dayMarkers 날짜 칸에 찍을 점. 그 날 일정의 종류를 겹치지 않게 모았다
     */
    data class CalendarState(
        val today: LocalDate,
        val selectedDate: LocalDate,
        val schedules: Map<LocalDate, List<Schedule>> = emptyMap(),
        val dayMarkers: Map<LocalDate, List<ScheduleType>> = emptyMap(),
    )

    sealed interface CalendarAction {

        data class SelectDate(val date: LocalDate) : CalendarAction

        /** 캘린더가 이 달에 멈췄다. 앞뒤 달까지 일정을 불러 둔다 */
        data class ShowMonth(val month: YearMonth) : CalendarAction
    }
}
