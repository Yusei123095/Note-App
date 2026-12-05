package com.yu.my_note_app.ui.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yu.my_note_app.ui.theme.MyNoteAppTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// DatePicker と同じ日曜始まり
private val WeekDays = List(7) { DayOfWeek.SUNDAY.plus(it.toLong()) }
private const val WeeksShown = 6   // 月を切り替えても高さが変わらないように、いつも 6 週分表示する
private val MonthFormat = DateTimeFormatter.ofPattern("yyyy年M月", Locale.JAPANESE)

/** 繰り返す曜日を選ぶカレンダー。選んだ曜日の、今日以降の日付に色が付く */
@Composable
fun RepeatDaysCalendar(
    triggerDate: LocalDate,
    onChangeTriggerDate: (LocalDate) -> Unit,
    selectedDays: Set<DayOfWeek>,
    onSelectedDaysChange: (Set<DayOfWeek>) -> Unit,
    modifier: Modifier = Modifier
) {

    val currentMonth = YearMonth.from(triggerDate)
    var month by rememberSaveable { mutableStateOf(currentMonth) }

    Column(modifier.fillMaxWidth()) {
        MonthHeader(
            month = month,
            canGoBack = month > currentMonth,
            onMonthChange = { month = it }
        )

        Row {
            WeekDays.forEach { day ->
                val selected = day in selectedDays
                WeekDayToggle(
                    day = day,
                    selected = selected,
                    onToggle = {
                        onSelectedDaysChange(if (selected) selectedDays - day else selectedDays + day)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 1 日が正しい曜日の列に来るように、前に空白を入れる
        val blanks = WeekDays.indexOf(month.atDay(1).dayOfWeek)
        repeat(WeeksShown) { week ->
            Row {
                repeat(7) { column ->
                    val dayOfMonth = week * 7 + column - blanks + 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (month.isValidDay(dayOfMonth)) {
                            val date = month.atDay(dayOfMonth)
                            DateCell(
                                date = date,
                                triggerDate = triggerDate,
                                onChangeTriggerDate = onChangeTriggerDate,
                                repeats = date >= triggerDate && date.dayOfWeek in selectedDays
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthHeader(month: YearMonth, canGoBack: Boolean, onMonthChange: (YearMonth) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onMonthChange(month.minusMonths(1)) }, enabled = canGoBack) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "前の月")
        }
        Text(
            text = month.format(MonthFormat),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { onMonthChange(month.plusMonths(1)) }) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "次の月")
        }
    }
}

@Composable
private fun WeekDayToggle(
    day: DayOfWeek,
    selected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val fullName = day.getDisplayName(TextStyle.FULL, Locale.JAPANESE)
    Box(modifier.height(48.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (selected) colors.primary else colors.primaryContainer)
                .toggleable(value = selected, role = Role.Checkbox, onValueChange = { onToggle() })
                .semantics { contentDescription = fullName },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = day.getDisplayName(TextStyle.SHORT, Locale.JAPANESE),
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) colors.onPrimary else colors.onBackground
            )
        }
    }
}

@Composable
private fun DateCell(date: LocalDate, triggerDate: LocalDate, onChangeTriggerDate: (LocalDate) -> Unit, repeats: Boolean) {
    val colors = MaterialTheme.colorScheme
    val isPast = date < LocalDate.now()
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(
                if (repeats && !isPast) colors.primary.copy(alpha = 0.25f) else Color.Transparent,
                CircleShape
            )
            .border(
                1.dp,
                if (date == triggerDate) colors.primary else Color.Transparent,
                CircleShape
            )
            .clickable(enabled = !isPast, onClick = { onChangeTriggerDate(date) }, indication = null, interactionSource = null),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onBackground.copy(alpha = if (isPast) 0.38f else 1f)
        )
    }
}


