package net.megastudy.calendarlab.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.megastudy.calendarlab.R
import net.megastudy.calendarlab.model.AcademicKind
import net.megastudy.calendarlab.model.Schedule
import net.megastudy.calendarlab.model.ScheduleFilter
import net.megastudy.calendarlab.model.ScheduleType
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 고른 날짜의 일정 패널. 날짜와 일정 등록 버튼, 종류 탭, 종류별로 묶은 목록을 보여 준다.
 *
 * @param schedules 그 날짜의 일정 전부. 탭에 맞춰 거르는 일은 여기서 한다
 */
@Composable
fun SchedulePanel(
    modifier: Modifier = Modifier,
    date: LocalDate,
    schedules: List<Schedule>,
    filter: ScheduleFilter,
    onFilterSelect: (ScheduleFilter) -> Unit,
    onRegisterClick: () -> Unit,
    onDeleteClick: (Schedule) -> Unit,
) {
    val byType = remember(schedules) { schedules.groupBy(Schedule::type) }
    val visibleTypes = ScheduleType.entries.filter { type ->
        (filter.type == null || filter.type == type) && !byType[type].isNullOrEmpty()
    }

    Column(modifier = modifier) {
        PanelHeader(date = date, onRegisterClick = onRegisterClick)
        FilterTabs(
            modifier = Modifier.padding(horizontal = 20.dp),
            selected = filter,
            countOf = { tab -> tab.type?.let { byType[it].orEmpty().size } ?: schedules.size },
            onSelect = onFilterSelect,
        )
        HorizontalDivider(modifier = Modifier.padding(top = 16.dp))
        if (visibleTypes.isEmpty()) {
            Text(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 32.dp),
                text = stringResource(R.string.calendar_schedule_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) {
                visibleTypes.forEach { type ->
                    val typeSchedules = byType[type].orEmpty()
                    item(key = type) {
                        SectionTitle(type = type, count = typeSchedules.size)
                    }
                    items(items = typeSchedules, key = { it.id }) { schedule ->
                        ScheduleRow(schedule = schedule, onDeleteClick = { onDeleteClick(schedule) })
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelHeader(
    modifier: Modifier = Modifier,
    date: LocalDate,
    onRegisterClick: () -> Unit,
) {
    val datePattern = stringResource(R.string.calendar_panel_date_pattern)
    val weekdayPattern = stringResource(R.string.calendar_panel_weekday_pattern)
    val dateFormatter = remember(datePattern) { DateTimeFormatter.ofPattern(datePattern) }
    val weekdayFormatter = remember(weekdayPattern) { DateTimeFormatter.ofPattern(weekdayPattern, Locale.KOREAN) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = date.format(dateFormatter),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Text(
            modifier = Modifier.padding(start = 6.dp),
            text = date.format(weekdayFormatter),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(
            shape = RoundedCornerShape(12.dp),
            onClick = onRegisterClick,
        ) {
            // 더하기 표시는 아이콘 리소스 대신 글자로 그린다.
            Text(text = "＋ " + stringResource(R.string.schedule_register), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FilterTabs(
    modifier: Modifier = Modifier,
    selected: ScheduleFilter,
    countOf: (ScheduleFilter) -> Int,
    onSelect: (ScheduleFilter) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            .padding(4.dp),
    ) {
        ScheduleFilter.entries.forEach { tab ->
            val isSelected = tab == selected
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(tab) })
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(tab.labelRes),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    modifier = Modifier.padding(start = 4.dp),
                    text = countOf(tab).toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(
    modifier: Modifier = Modifier,
    type: ScheduleType,
    count: Int,
) {
    Row(
        modifier = modifier.padding(top = 16.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(type.sectionLabelRes),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = type.color,
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ScheduleRow(
    modifier: Modifier = Modifier,
    schedule: Schedule,
    onDeleteClick: () -> Unit,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            schedule.academicKind?.let { kind ->
                AcademicBadge(modifier = Modifier.padding(end = 8.dp), kind = kind)
            }
            Text(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp),
                text = schedule.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            // 기획서 예시는 학교 일정에도 더보기가 있지만 무엇을 하는지 정해지지 않아, 지울 수 있는 개인 일정에만 둔다.
            if (schedule.type == ScheduleType.PERSONAL) {
                MoreMenu(onDeleteClick = onDeleteClick)
            }
        }
        HorizontalDivider()
    }
}

@Composable
private fun AcademicBadge(
    modifier: Modifier = Modifier,
    kind: AcademicKind,
) {
    val academicColor = ScheduleType.ACADEMIC.color
    val (background, content) = when (kind) {
        AcademicKind.ADMISSION -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        AcademicKind.SCHOOL -> academicColor.copy(alpha = 0.15f) to academicColor
    }
    Text(
        modifier = modifier
            .background(background, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        text = stringResource(kind.labelRes),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = content,
    )
}

@Composable
private fun MoreMenu(
    modifier: Modifier = Modifier,
    onDeleteClick: () -> Unit,
) {
    var isExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(
                    onClickLabel = stringResource(R.string.schedule_more),
                    role = Role.Button,
                    onClick = { isExpanded = true },
                ),
            contentAlignment = Alignment.Center,
        ) {
            // 더보기 표시는 아이콘 리소스 대신 글자로 그린다.
            Text(
                text = "⋮",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DropdownMenu(expanded = isExpanded, onDismissRequest = { isExpanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.schedule_delete)) },
                onClick = {
                    isExpanded = false
                    onDeleteClick()
                },
            )
        }
    }
}
