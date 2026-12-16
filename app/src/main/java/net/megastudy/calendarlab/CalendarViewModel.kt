package net.megastudy.calendarlab

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import net.megastudy.calendarlab.model.FakeScheduleSource
import net.megastudy.calendarlab.model.Schedule
import net.megastudy.calendarlab.model.ScheduleType
import net.megastudy.calendarlab.mvi.CalendarContract.CalendarAction
import net.megastudy.calendarlab.mvi.CalendarContract.CalendarState
import java.time.LocalDate
import java.time.YearMonth

// 스마트러닝으로 옮길 때는 common의 MVI 베이스 ViewModel을 상속하고 일정은 UseCase로 조회·등록·삭제한다.
class CalendarViewModel : ViewModel() {

    private val _state = MutableStateFlow(
        LocalDate.now().let { today -> CalendarState(today = today, selectedDate = today) }
    )
    val state: StateFlow<CalendarState> = _state.asStateFlow()

    /** 이미 불러온 달. 같은 달을 다시 조회하지 않는다 */
    private val loadedMonths = mutableSetOf<YearMonth>()

    /** 앱에서 등록한 일정의 임시 번호. 가짜 일정의 번호와 겹치지 않게 음수로 내려간다 */
    private var nextLocalId = -1L

    fun intent(action: CalendarAction) {
        when (action) {
            is CalendarAction.SelectDate -> _state.update { it.copy(selectedDate = action.date) }
            is CalendarAction.ShowMonth -> loadAround(action.month)
            is CalendarAction.SelectFilter -> _state.update { it.copy(filter = action.filter) }
            CalendarAction.ClickRegister -> _state.update { it.copy(isRegisterDialogVisible = true) }
            CalendarAction.DismissRegister -> _state.update { it.copy(isRegisterDialogVisible = false) }
            is CalendarAction.RegisterSchedule -> register(action)
            is CalendarAction.DeleteSchedule -> _state.update { state ->
                state.withSchedules(
                    state.schedules.mapValues { (_, schedules) -> schedules.filterNot { it.id == action.id } }
                )
            }
        }
    }

    private fun loadAround(month: YearMonth) {
        val loaded = (-1L..1L)
            .map(month::plusMonths)
            .filter(loadedMonths::add)
            .flatMap(FakeScheduleSource::schedulesIn)
        if (loaded.isEmpty()) return

        _state.update { state ->
            // 불러오기 전에 그 달에 등록해 둔 일정이 있으면 지우지 않고 뒤에 잇는다.
            val merged = loaded.groupBy(Schedule::date).mapValues { (date, schedules) ->
                schedules + state.schedules[date].orEmpty()
            }
            state.withSchedules(state.schedules + merged)
        }
    }

    private fun register(action: CalendarAction.RegisterSchedule) {
        val schedule = Schedule(
            id = nextLocalId--,
            date = action.date,
            type = ScheduleType.PERSONAL,
            title = action.title.trim(),
            alarm = action.alarm,
        )
        _state.update { state ->
            state
                .withSchedules(state.schedules + (action.date to state.schedules[action.date].orEmpty() + schedule))
                .copy(selectedDate = action.date, isRegisterDialogVisible = false)
        }
    }

    /** 일정이 바뀌면 날짜 칸의 점도 같이 다시 만든다 */
    private fun CalendarState.withSchedules(schedules: Map<LocalDate, List<Schedule>>): CalendarState = copy(
        schedules = schedules,
        dayMarkers = schedules
            .mapValues { (_, list) -> list.map(Schedule::type).distinct().sorted() }
            .filterValues { it.isNotEmpty() },
    )
}
