package net.megastudy.feature.calendar.core

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

const val DAYS_IN_WEEK = 7

/** 월 그리드가 가질 수 있는 가장 많은 주 수 */
const val MAX_WEEKS_IN_MONTH = 6

/** [firstDayOfWeek]부터 시작하는 요일 7개 */
fun daysOfWeek(firstDayOfWeek: DayOfWeek): List<DayOfWeek> =
    List(DAYS_IN_WEEK) { firstDayOfWeek.plus(it.toLong()) }

/** 이 날짜가 속한 주의 첫날 */
fun LocalDate.startOfWeek(firstDayOfWeek: DayOfWeek): LocalDate =
    with(TemporalAdjusters.previousOrSame(firstDayOfWeek))

/** [weekStart]부터 7일 */
fun weekDays(weekStart: LocalDate): List<LocalDate> =
    List(DAYS_IN_WEEK) { weekStart.plusDays(it.toLong()) }

/** 월 그리드의 주 수. 달에 따라 4~6이다 */
fun YearMonth.weekCount(firstDayOfWeek: DayOfWeek): Int =
    weeksFromFirstWeek(atEndOfMonth(), firstDayOfWeek) + 1

/**
 * 월 그리드에서 [date]가 놓이는 주의 순번(0부터).
 * 그리드에 없는 날짜면 null이다. 앞뒤 달 날짜라도 첫 주나 마지막 주에 채워져 보이면 순번이 나온다.
 */
fun YearMonth.weekIndexOf(date: LocalDate, firstDayOfWeek: DayOfWeek): Int? =
    weeksFromFirstWeek(date, firstDayOfWeek).takeIf { it in 0 until weekCount(firstDayOfWeek) }

/**
 * 월 그리드에 그릴 주 목록.
 *
 * 각 주는 항상 7일이고, 첫 주와 마지막 주의 빈 칸은 앞뒤 달 날짜로 채운다.
 */
fun YearMonth.weeks(firstDayOfWeek: DayOfWeek): List<List<LocalDate>> {
    val firstWeekStart = atDay(1).startOfWeek(firstDayOfWeek)
    return List(weekCount(firstDayOfWeek)) { week -> weekDays(firstWeekStart.plusWeeks(week.toLong())) }
}

private fun YearMonth.weeksFromFirstWeek(date: LocalDate, firstDayOfWeek: DayOfWeek): Int =
    ChronoUnit.WEEKS.between(
        atDay(1).startOfWeek(firstDayOfWeek),
        date.startOfWeek(firstDayOfWeek),
    ).toInt()

/**
 * Pager 페이지 번호와 월을 서로 바꾼다.
 *
 * [baseMonth]를 가운데 페이지에 두고 앞뒤로 [monthsEachSide]개월을 연다.
 * 범위를 벗어난 월은 양 끝 페이지로 맞춘다.
 */
class MonthPages(
    private val baseMonth: YearMonth,
    private val monthsEachSide: Int = DEFAULT_MONTHS_EACH_SIDE,
) {
    val pageCount: Int = monthsEachSide * 2 + 1

    fun monthAt(page: Int): YearMonth = baseMonth.plusMonths((page - monthsEachSide).toLong())

    fun pageOf(month: YearMonth): Int =
        (monthsEachSide + ChronoUnit.MONTHS.between(baseMonth, month))
            .coerceIn(0L, (pageCount - 1).toLong())
            .toInt()

    private companion object {
        /** 앞뒤 50년 */
        const val DEFAULT_MONTHS_EACH_SIDE = 600
    }
}

/**
 * Pager 페이지 번호와 주를 서로 바꾼다.
 *
 * [baseWeekStart]가 첫날인 주를 가운데 페이지에 두고 앞뒤로 [weeksEachSide]주를 연다.
 * 범위를 벗어난 날짜는 양 끝 페이지로 맞춘다.
 */
class WeekPages(
    private val baseWeekStart: LocalDate,
    private val weeksEachSide: Int = DEFAULT_WEEKS_EACH_SIDE,
) {
    val pageCount: Int = weeksEachSide * 2 + 1

    fun weekStartAt(page: Int): LocalDate = baseWeekStart.plusWeeks((page - weeksEachSide).toLong())

    /** [date]가 속한 주의 페이지. 주의 어느 요일이든 같은 페이지가 나온다 */
    fun pageOf(date: LocalDate): Int {
        val weeks = Math.floorDiv(ChronoUnit.DAYS.between(baseWeekStart, date), DAYS_IN_WEEK.toLong())
        return (weeksEachSide + weeks).coerceIn(0L, (pageCount - 1).toLong()).toInt()
    }

    private companion object {
        /** 앞뒤 50년 */
        const val DEFAULT_WEEKS_EACH_SIDE = 2600
    }
}
