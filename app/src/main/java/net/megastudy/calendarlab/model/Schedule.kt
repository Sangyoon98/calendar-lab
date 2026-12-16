package net.megastudy.calendarlab.model

import java.time.LocalDate

/** 일정 종류. 선언 순서가 날짜 칸의 점 순서이자 목록의 묶음 순서다 */
enum class ScheduleType { ACADEMIC, PERSONAL }

/** 학사 일정의 출처. 입시 일정은 모든 회원에게 같고, 학교 일정은 회원이 설정한 학교의 것이다 */
enum class AcademicKind { ADMISSION, SCHOOL }

/** 개인 일정의 알림 시점 */
enum class ScheduleAlarm { SAME_DAY_9AM, ONE_DAY_BEFORE, THREE_DAYS_BEFORE }

/**
 * @param academicKind 학사 일정일 때만 있다
 * @param alarm 개인 일정에 알림을 켰을 때만 있다
 */
data class Schedule(
    val id: Long,
    val date: LocalDate,
    val type: ScheduleType,
    val title: String,
    val academicKind: AcademicKind? = null,
    val alarm: ScheduleAlarm? = null,
)

/** 일정 목록 탭. [type]이 null이면 전체다 */
enum class ScheduleFilter(val type: ScheduleType?) {
    ALL(null),
    ACADEMIC(ScheduleType.ACADEMIC),
    PERSONAL(ScheduleType.PERSONAL),
}
