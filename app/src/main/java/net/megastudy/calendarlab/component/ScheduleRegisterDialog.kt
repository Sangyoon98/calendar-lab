package net.megastudy.calendarlab.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import net.megastudy.calendarlab.CalendarLabTheme
import net.megastudy.calendarlab.R
import net.megastudy.calendarlab.model.ScheduleAlarm
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 개인 일정 등록 다이얼로그. 일정명, 날짜, 알림 여부와 시점을 받는다.
 *
 * @param initialDate 처음 채워 둘 날짜. 보통 캘린더에서 고른 날짜다
 * @param onRegister 일정명이 비어 있지 않을 때만 불린다. 알림을 껐으면 `alarm`이 null이다
 */
@Composable
fun ScheduleRegisterDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onRegister: (title: String, date: LocalDate, alarm: ScheduleAlarm?) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(initialDate) }
    var isAlarmOn by rememberSaveable { mutableStateOf(true) }
    var alarm by rememberSaveable { mutableStateOf(ScheduleAlarm.ONE_DAY_BEFORE) }
    var isDatePickerVisible by rememberSaveable { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        ScheduleRegisterForm(
            title = title,
            date = date,
            isAlarmOn = isAlarmOn,
            alarm = alarm,
            onTitleChange = { title = it },
            onDateClick = { isDatePickerVisible = true },
            onAlarmToggle = { isAlarmOn = it },
            onAlarmSelect = { alarm = it },
            onDismiss = onDismiss,
            onRegisterClick = { onRegister(title, date, alarm.takeIf { isAlarmOn }) },
        )
    }

    if (isDatePickerVisible) {
        CalendarDatePickerDialog(
            initialDate = date,
            onDateSelected = { date = it },
            onDismiss = { isDatePickerVisible = false },
        )
    }
}

@Composable
private fun ScheduleRegisterForm(
    modifier: Modifier = Modifier,
    title: String,
    date: LocalDate,
    isAlarmOn: Boolean,
    alarm: ScheduleAlarm,
    onTitleChange: (String) -> Unit,
    onDateClick: () -> Unit,
    onAlarmToggle: (Boolean) -> Unit,
    onAlarmSelect: (ScheduleAlarm) -> Unit,
    onDismiss: () -> Unit,
    onRegisterClick: () -> Unit,
) {
    val datePattern = stringResource(R.string.calendar_form_date_pattern)
    val dateFormatter = remember(datePattern) { DateTimeFormatter.ofPattern(datePattern, Locale.KOREAN) }
    val closeDescription = stringResource(R.string.common_close)
    val fieldShape = RoundedCornerShape(12.dp)

    Surface(
        modifier = modifier.widthIn(max = 480.dp),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.schedule_register),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.weight(1f))
                // 닫기 표시는 아이콘 리소스 대신 글자로 그린다.
                TextButton(
                    modifier = Modifier.semantics { contentDescription = closeDescription },
                    onClick = onDismiss,
                ) { Text(text = "✕", color = MaterialTheme.colorScheme.onSurface) }
            }

            FieldLabel(text = stringResource(R.string.schedule_register_title_label))
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = title,
                onValueChange = onTitleChange,
                placeholder = { Text(stringResource(R.string.schedule_register_title_hint)) },
                singleLine = true,
                shape = fieldShape,
            )

            FieldLabel(text = stringResource(R.string.schedule_register_date_label))
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(fieldShape)
                    .border(1.dp, MaterialTheme.colorScheme.outline, fieldShape)
                    .clickable(role = Role.Button, onClick = onDateClick)
                    .padding(16.dp),
                text = date.format(dateFormatter),
                style = MaterialTheme.typography.bodyLarge,
            )

            AlarmSection(
                modifier = Modifier.padding(top = 8.dp),
                isAlarmOn = isAlarmOn,
                alarm = alarm,
                onAlarmToggle = onAlarmToggle,
                onAlarmSelect = onAlarmSelect,
            )

            Row(
                modifier = Modifier.padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    modifier = Modifier.weight(1f),
                    shape = fieldShape,
                    onClick = onDismiss,
                ) { Text(stringResource(R.string.common_cancel)) }
                Button(
                    modifier = Modifier.weight(2f),
                    shape = fieldShape,
                    enabled = title.isNotBlank(),
                    onClick = onRegisterClick,
                ) { Text(text = stringResource(R.string.schedule_register), fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun FieldLabel(
    modifier: Modifier = Modifier,
    text: String,
) {
    Text(
        modifier = modifier.padding(top = 8.dp),
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
    )
}

/** 알림 켜고 끄기와 시점 선택. 꺼져 있으면 시점을 고를 수 없다 */
@Composable
private fun AlarmSection(
    modifier: Modifier = Modifier,
    isAlarmOn: Boolean,
    alarm: ScheduleAlarm,
    onAlarmToggle: (Boolean) -> Unit,
    onAlarmSelect: (ScheduleAlarm) -> Unit,
) {
    val optionShape = RoundedCornerShape(10.dp)

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.schedule_register_alarm_label),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.weight(1f))
            Switch(checked = isAlarmOn, onCheckedChange = onAlarmToggle)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ScheduleAlarm.entries.forEach { option ->
                val isSelected = isAlarmOn && option == alarm
                Text(
                    modifier = Modifier
                        .weight(1f)
                        .clip(optionShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                            shape = optionShape,
                        )
                        .selectable(
                            selected = isSelected,
                            enabled = isAlarmOn,
                            role = Role.RadioButton,
                            onClick = { onAlarmSelect(option) },
                        )
                        .padding(vertical = 12.dp),
                    text = stringResource(option.labelRes),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isAlarmOn) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

/** 날짜 하나를 고르는 다이얼로그. 확인을 눌렀을 때만 [onDateSelected]가 불린다 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarDatePickerDialog(
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    // Material3 DatePicker는 날짜를 UTC 자정의 밀리초로 주고받는다.
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        onDateSelected(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    onDismiss()
                },
            ) { Text(stringResource(R.string.common_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
        },
    ) {
        DatePicker(state = pickerState)
    }
}

@PreviewLightDark
@Composable
private fun ScheduleRegisterFormPreview() {
    CalendarLabTheme {
        ScheduleRegisterForm(
            title = "",
            date = LocalDate.of(2026, 11, 23),
            isAlarmOn = true,
            alarm = ScheduleAlarm.ONE_DAY_BEFORE,
            onTitleChange = {},
            onDateClick = {},
            onAlarmToggle = {},
            onAlarmSelect = {},
            onDismiss = {},
            onRegisterClick = {},
        )
    }
}
