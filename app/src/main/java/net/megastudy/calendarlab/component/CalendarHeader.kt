package net.megastudy.calendarlab.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import net.megastudy.calendarlab.R
import net.megastudy.calendarlab.model.ScheduleType
import net.megastudy.feature.calendar.core.daysOfWeek
import java.time.DayOfWeek
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * 보고 있는 월과 이전·다음·오늘 이동 버튼. 이전·다음은 주간이면 한 주, 월간이면 한 달을 넘긴다.
 * 월 제목을 누르면 날짜를 골라 바로 이동한다.
 *
 * @param layoutToggleLabel 배치 전환 버튼에 쓸 글자. null이면 버튼을 보이지 않는다
 */
@Composable
fun CalendarHeader(
    modifier: Modifier = Modifier,
    month: YearMonth,
    layoutToggleLabel: String? = null,
    onLayoutToggleClick: () -> Unit = {},
    onTitleClick: () -> Unit,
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
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 화살표와 펼침 표시는 아이콘 리소스 대신 글자로 그린다. 스마트러닝으로 옮길 때 디자인 아이콘으로 바꾼다.
        TextButton(
            modifier = Modifier.semantics { contentDescription = previousDescription },
            onClick = onPreviousClick,
        ) { Text(text = "‹", style = MaterialTheme.typography.titleLarge) }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(
                    onClickLabel = stringResource(R.string.calendar_pick_month),
                    role = Role.Button,
                    onClick = onTitleClick,
                )
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = month.format(titleFormatter),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(text = "▾", style = MaterialTheme.typography.labelLarge)
        }
        TextButton(
            modifier = Modifier.semantics { contentDescription = nextDescription },
            onClick = onNextClick,
        ) { Text(text = "›", style = MaterialTheme.typography.titleLarge) }
        Spacer(modifier = Modifier.weight(1f))
        if (layoutToggleLabel != null) {
            TextButton(onClick = onLayoutToggleClick) { Text(layoutToggleLabel) }
        }
        OutlinedButton(
            modifier = Modifier.padding(end = 8.dp),
            shape = CircleShape,
            onClick = onTodayClick,
        ) {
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

/** 날짜 칸의 점 색이 어떤 일정 종류인지 알려 주는 범례 */
@Composable
fun CalendarLegend(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ScheduleType.entries.forEach { type ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(type.color, CircleShape),
                )
                Text(
                    text = stringResource(type.labelRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
