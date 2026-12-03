package net.megastudy.calendarlab.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.megastudy.calendarlab.R
import net.megastudy.calendarlab.model.Schedule
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 선택한 날짜의 일정 목록 */
@Composable
fun ScheduleList(
    modifier: Modifier = Modifier,
    date: LocalDate,
    schedules: List<Schedule>,
) {
    val datePattern = stringResource(R.string.calendar_selected_date_pattern)
    val dateFormatter = remember(datePattern) { DateTimeFormatter.ofPattern(datePattern, Locale.KOREAN) }

    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        Text(
            modifier = Modifier.padding(top = 16.dp),
            text = stringResource(R.string.calendar_schedule_count, schedules.size),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = date.format(dateFormatter),
            style = MaterialTheme.typography.titleMedium,
        )
        if (schedules.isEmpty()) {
            Text(
                modifier = Modifier.padding(top = 24.dp),
                text = stringResource(R.string.calendar_schedule_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = schedules, key = { it.id }) { schedule ->
                    ScheduleRow(schedule = schedule)
                }
            }
        }
    }
}

@Composable
private fun ScheduleRow(
    modifier: Modifier = Modifier,
    schedule: Schedule,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(schedule.type.color, RoundedCornerShape(2.dp)),
        )
        Column {
            Text(
                text = schedule.title,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = stringResource(schedule.type.labelRes),
                style = MaterialTheme.typography.labelMedium,
                color = schedule.type.color,
            )
        }
    }
}
