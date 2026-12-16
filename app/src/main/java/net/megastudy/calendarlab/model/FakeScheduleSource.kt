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
            if (seed % 9 == 0L) add(academic(seed * 10, date, AcademicKind.ADMISSION, "수능 문제·정답 이의신청 기간"))
            if (seed % 4 == 0L) add(academic(seed * 10 + 1, date, AcademicKind.SCHOOL, "2학기 기말고사 기간"))
            if (seed % 3 == 0L) add(personal(seed * 10 + 2, date, "영어 모의고사 문제 풀기"))
            if (seed % 6 == 0L) add(personal(seed * 10 + 3, date, "수학 오답노트 정리"))
            if (seed % 12 == 0L) add(personal(seed * 10 + 4, date, "국어 비문학 지문 3개 풀기"))
        }
    }

    private fun academic(id: Long, date: LocalDate, kind: AcademicKind, title: String) =
        Schedule(id = id, date = date, type = ScheduleType.ACADEMIC, title = title, academicKind = kind)

    private fun personal(id: Long, date: LocalDate, title: String) =
        Schedule(id = id, date = date, type = ScheduleType.PERSONAL, title = title)
}
