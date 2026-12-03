package net.megastudy.calendarlab.model

import java.time.LocalDate

/** 일정 종류. 선언 순서가 날짜 칸의 점 순서다 */
enum class ScheduleType { ACADEMIC, COURSE, PERSONAL }

data class Schedule(
    val id: Long,
    val date: LocalDate,
    val type: ScheduleType,
    val title: String,
)
