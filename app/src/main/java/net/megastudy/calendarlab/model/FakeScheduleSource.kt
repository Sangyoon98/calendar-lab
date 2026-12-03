package net.megastudy.calendarlab.model

import java.time.LocalDate
import java.time.YearMonth

/** 서버 대신 쓰는 가짜 일정. 같은 달은 언제 불러도 같은 결과가 나온다 */
object FakeScheduleSource {

    fun schedulesIn(month: YearMonth): List<Schedule> =
        (1..month.lengthOfMonth()).flatMap { day -> schedulesOn(month.atDay(day)) }

    private fun schedulesOn(date: LocalDate): List<Schedule> {
        val seed = date.toEpochDay()
        return buildList {
            if (seed % 11 == 0L) add(Schedule(seed * 10, date, ScheduleType.ACADEMIC, "모의고사"))
            if (seed % 3 == 0L) add(Schedule(seed * 10 + 1, date, ScheduleType.COURSE, "다상다독 모의고사"))
            if (seed % 4 == 0L) add(Schedule(seed * 10 + 2, date, ScheduleType.PERSONAL, "영어 모의고사 문제 풀기"))
            if (seed % 8 == 0L) add(Schedule(seed * 10 + 3, date, ScheduleType.PERSONAL, "수학 모의고사 문제 풀기"))
        }
    }
}
