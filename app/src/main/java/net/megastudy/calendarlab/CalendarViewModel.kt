package net.megastudy.calendarlab

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import net.megastudy.calendarlab.model.FakeScheduleSource
import net.megastudy.calendarlab.model.Schedule
import net.megastudy.calendarlab.mvi.CalendarContract.CalendarAction
import net.megastudy.calendarlab.mvi.CalendarContract.CalendarState
import java.time.LocalDate
import java.time.YearMonth

// 스마트러닝으로 옮길 때는 common의 MVI 베이스 ViewModel을 상속하고 일정은 UseCase로 조회한다.
class CalendarViewModel : ViewModel() {

    private val _state = MutableStateFlow(
        LocalDate.now().let { today -> CalendarState(today = today, selectedDate = today) }
    )
    val state: StateFlow<CalendarState> = _state.asStateFlow()

    /** 이미 불러온 달. 같은 달을 다시 조회하지 않는다 */
    private val loadedMonths = mutableSetOf<YearMonth>()

    fun intent(action: CalendarAction) {
        when (action) {
            is CalendarAction.SelectDate -> _state.update { it.copy(selectedDate = action.date) }
            is CalendarAction.ShowMonth -> loadAround(action.month)
        }
    }

    private fun loadAround(month: YearMonth) {
        val loaded = (-1L..1L)
            .map(month::plusMonths)
            .filter(loadedMonths::add)
            .flatMap(FakeScheduleSource::schedulesIn)
        if (loaded.isEmpty()) return

        val byDate: Map<LocalDate, List<Schedule>> = loaded.groupBy(Schedule::date)
        _state.update { state ->
            state.copy(
                schedules = state.schedules + byDate,
                dayMarkers = state.dayMarkers + byDate.mapValues { (_, schedules) ->
                    schedules.map(Schedule::type).distinct().sorted()
                },
            )
        }
    }
}
