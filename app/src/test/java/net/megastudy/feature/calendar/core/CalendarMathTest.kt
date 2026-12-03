package net.megastudy.feature.calendar.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class CalendarMathTest {

    @Test
    fun `일요일 시작이면 2026년 11월은 5주이고 1일에서 시작한다`() {
        val weeks = YearMonth.of(2026, 11).weeks(DayOfWeek.SUNDAY)

        assertEquals(5, weeks.size)
        assertEquals(LocalDate.of(2026, 11, 1), weeks.first().first())
        assertEquals(LocalDate.of(2026, 12, 5), weeks.last().last())
    }

    @Test
    fun `월요일 시작이면 2026년 11월은 6주이고 앞을 10월 날짜로 채운다`() {
        val weeks = YearMonth.of(2026, 11).weeks(DayOfWeek.MONDAY)

        assertEquals(6, weeks.size)
        assertEquals(LocalDate.of(2026, 10, 26), weeks.first().first())
    }

    @Test
    fun `일요일에 시작하는 28일짜리 2월은 4주다`() {
        assertEquals(4, YearMonth.of(2026, 2).weeks(DayOfWeek.SUNDAY).size)
    }

    @Test
    fun `어느 달이든 모든 주는 시작 요일부터 7일이고 그 달 날짜를 빠짐없이 담는다`() {
        DayOfWeek.entries.forEach { firstDayOfWeek ->
            (0L until 48L).map { YearMonth.of(2024, 1).plusMonths(it) }.forEach { month ->
                val weeks = month.weeks(firstDayOfWeek)

                assertTrue(weeks.size in 4..MAX_WEEKS_IN_MONTH)
                assertEquals(weeks.size, month.weekCount(firstDayOfWeek))
                weeks.forEach { week ->
                    assertEquals(DAYS_IN_WEEK, week.size)
                    assertEquals(firstDayOfWeek, week.first().dayOfWeek)
                }
                assertEquals(
                    month.lengthOfMonth(),
                    weeks.flatten().count { YearMonth.from(it) == month },
                )
            }
        }
    }

    @Test
    fun `주 순번은 그리드에 보이는 앞뒤 달 날짜까지 세고 그리드 밖은 null이다`() {
        val november = YearMonth.of(2026, 11)

        assertEquals(0, november.weekIndexOf(LocalDate.of(2026, 11, 1), DayOfWeek.SUNDAY))
        assertEquals(3, november.weekIndexOf(LocalDate.of(2026, 11, 23), DayOfWeek.SUNDAY))
        assertEquals(4, november.weekIndexOf(LocalDate.of(2026, 12, 5), DayOfWeek.SUNDAY))
        assertNull(november.weekIndexOf(LocalDate.of(2026, 12, 6), DayOfWeek.SUNDAY))
        assertNull(november.weekIndexOf(LocalDate.of(2026, 10, 31), DayOfWeek.SUNDAY))
        assertEquals(0, november.weekIndexOf(LocalDate.of(2026, 10, 31), DayOfWeek.MONDAY))
    }

    @Test
    fun `주 페이지는 같은 주의 모든 요일이 같고 기준보다 앞선 주도 되돌릴 수 있다`() {
        val base = LocalDate.of(2026, 11, 29)
        val pages = WeekPages(baseWeekStart = base, weeksEachSide = 10)

        assertEquals(21, pages.pageCount)
        assertEquals(base, pages.weekStartAt(10))
        weekDays(base).forEach { assertEquals(10, pages.pageOf(it)) }
        assertEquals(9, pages.pageOf(LocalDate.of(2026, 11, 28)))
        assertEquals(LocalDate.of(2026, 11, 22), pages.weekStartAt(pages.pageOf(LocalDate.of(2026, 11, 23))))
        assertEquals(0, pages.pageOf(LocalDate.of(2000, 1, 1)))
        assertEquals(20, pages.pageOf(LocalDate.of(2100, 1, 1)))
    }

    @Test
    fun `페이지와 월은 서로 되돌릴 수 있고 범위 밖은 끝 페이지로 맞춘다`() {
        val base = YearMonth.of(2026, 12)
        val pages = MonthPages(baseMonth = base, monthsEachSide = 12)

        assertEquals(25, pages.pageCount)
        assertEquals(base, pages.monthAt(12))
        assertEquals(YearMonth.of(2027, 3), pages.monthAt(pages.pageOf(YearMonth.of(2027, 3))))
        assertEquals(0, pages.pageOf(YearMonth.of(2000, 1)))
        assertEquals(24, pages.pageOf(YearMonth.of(2100, 1)))
    }
}
