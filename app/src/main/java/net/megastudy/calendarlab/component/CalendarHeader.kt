package net.megastudy.calendarlab.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import net.megastudy.calendarlab.R
import net.megastudy.feature.calendar.core.daysOfWeek
import java.time.DayOfWeek
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/** 보고 있는 월과 이전·다음·오늘 이동 버튼. 이전·다음은 주간이면 한 주, 월간이면 한 달을 넘긴다 */
@Composable
fun CalendarHeader(
    modifier: Modifier = Modifier,
    month: YearMonth,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onTodayClick: () -> Unit,
) {
    val titlePattern = stringResource(R.string.calendar_month_title_pattern)
    val titleFormatter = remember(titlePattern) { DateTimeFormatter.ofPattern(titlePattern) }
    val previousDescription = stringResource(R.string.calendar_previous)
    val nextDescription = stringResource(R.string.calendar_next)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 화살표는 아이콘 리소스 대신 글자로 그린다. 스마트러닝으로 옮길 때 디자인 아이콘으로 바꾼다.
        TextButton(
            modifier = Modifier.semantics { contentDescription = previousDescription },
            onClick = onPreviousClick,
        ) { Text("‹") }
        Text(
            text = month.format(titleFormatter),
            style = MaterialTheme.typography.titleMedium,
        )
        TextButton(
            modifier = Modifier.semantics { contentDescription = nextDescription },
            onClick = onNextClick,
        ) { Text("›") }
        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(onClick = onTodayClick) {
            Text(stringResource(R.string.calendar_today))
        }
    }
}

/** 요일 이름 한 줄. 날짜 칸과 같은 7등분 너비로 맞춘다 */
@Composable
fun DaysOfWeekRow(
    modifier: Modifier = Modifier,
    firstDayOfWeek: DayOfWeek,
) {
    Row(modifier = modifier.fillMaxWidth()) {
        daysOfWeek(firstDayOfWeek).forEach { dayOfWeek ->
            Text(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 6.dp),
                text = dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.KOREAN),
                style = MaterialTheme.typography.labelMedium,
                color = dayOfWeekColor(dayOfWeek),
                textAlign = TextAlign.Center,
            )
        }
    }
}
