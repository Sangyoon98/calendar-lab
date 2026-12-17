package net.megastudy.calendarlab

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.megastudy.calendarlab.mvi.CalendarContract.CalendarAction
import net.megastudy.feature.calendar.ui.CalendarMode
import net.megastudy.feature.calendar.ui.rememberCollapsibleCalendarState

/** 캘린더 화면 진입점. 상태를 수집해 [CalendarScreen]에 넘기고, 캘린더가 멈춘 달을 ViewModel에 알린다 */
@Composable
fun CalendarRoute(
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel,
    isTablet: Boolean = isTabletDevice(),
    isLandscape: Boolean = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isTabletLandscape = isTablet && isLandscape
    // 태블릿 가로에서 좌우 배치와 폰과 같은 위아래 배치를 버튼으로 오간다. 두 배치를 비교해 보려는 실험용이다.
    var isSplitPreferred by rememberSaveable { mutableStateOf(true) }
    val isSplitLayout = isTabletLandscape && isSplitPreferred
    // 좌우 배치는 월간이 높이를 다 채운 채로 고정이고, 태블릿의 위아래 배치는 월간과 아래 목록, 폰은 주간에서 시작한다.
    val initialMode = when {
        isSplitLayout -> CalendarMode.Full
        isTablet -> CalendarMode.Month
        else -> CalendarMode.Week
    }
    // 태블릿을 돌리거나 폴더블을 펴고 접거나 배치 버튼을 눌러 배치가 바뀌면 캘린더 단계를 그 배치의 시작 단계로 되돌린다.
    val calendarState = key(initialMode) {
        rememberCollapsibleCalendarState(
            initialDate = state.selectedDate,
            initialMode = initialMode,
        )
    }

    // 넘기는 도중이 아니라 멈춘 달만 알려서, 빠르게 여러 번 넘겨도 조회가 한 번만 나간다.
    LaunchedEffect(calendarState, viewModel) {
        snapshotFlow { calendarState.settledMonth }
            .collect { viewModel.intent(CalendarAction.ShowMonth(it)) }
    }

    CalendarScreen(
        modifier = modifier,
        state = state,
        calendarState = calendarState,
        isSplitLayout = isSplitLayout,
        onAction = viewModel::intent,
        onLayoutToggle = if (isTabletLandscape) {
            { isSplitPreferred = !isSplitPreferred }
        } else {
            null
        },
    )
}

// 스마트러닝으로 옮길 때는 compose 모듈의 isTabletDevice()를 쓴다. 판정 기준은 같다.
@Composable
fun isTabletDevice(): Boolean = LocalConfiguration.current.smallestScreenWidthDp >= 600
