package com.yu.my_note_app.ui.editor.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.yu.my_note_app.ui.components.CustomizedPager
import com.yu.my_note_app.ui.components.SingleLineTextField
import com.yu.my_note_app.ui.editor.forms.AlarmForm
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmFormPanel(modifier: Modifier= Modifier,
                   alarmForm: AlarmForm,
                   onAlarmChange: (LocalDate?, LocalTime?, Set<DayOfWeek>?) -> Unit,
                   onMemoChange: (String) -> Unit,
                   onReset: () -> Unit
){

    // TimePicker の状態。initialHour / initialMinute は最初の 1 回しか使われないので、
    // その後の変更は下の 2 つの LaunchedEffect で AlarmForm とそろえる
    val timeState = rememberTimePickerState(
        initialHour = alarmForm.time.hour,
        initialMinute = alarmForm.time.minute,
        is24Hour = true
    )

    val dateDigits = alarmForm.date.format(DateDigitsFormat) ?: ""
    val timeDigits = alarmForm.time.format(TimeDigitsFormat)
    val focusManager = LocalFocusManager.current

    // DatePicker と TimePicker は作るのが重いので、表示を遅らせる。
    // Alarm タブを押した瞬間にメモ欄・日時の欄が表示され、トグルの切り替えアニメーションも最後まで動く。
    // （アニメーションとピッカーの作成は同じメインスレッドで動くので、
    //   アニメーション中にピッカーを作ると、そのフレームでトグルの動きが止まってしまう）
    // ピッカーは一番下にあるので、後から表示されても上の欄の位置は動かない
    var showPickers by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(TypeToggleAnimationMillis.toLong())  // トグルのアニメーションが終わるまで待つ
        showPickers = true
    }

    // ピッカー → AlarmForm：ピッカーで時刻を動かしたら、ViewModel に送る
    LaunchedEffect(timeState.hour, timeState.minute) {
        onAlarmChange(null, LocalTime.of(timeState.hour, timeState.minute), null)
    }

    // AlarmForm → ピッカー：入力欄やリセットで時刻が変わったら、ピッカーにも反映する
    LaunchedEffect(alarmForm.time) {
        // すでに同じ時刻なら何もしない。これがないと、上の LaunchedEffect と
        // お互いに呼び合って、同じ値を何度も送ることになる
        if (timeState.hour != alarmForm.time.hour || timeState.minute != alarmForm.time.minute) {
            timeState.hour = alarmForm.time.hour
            timeState.minute = alarmForm.time.minute
        }
    }

    val timerInputTips: List<@Composable () -> Unit> = listOf(
        {
            RepeatDaysCalendar(
                triggerDate = alarmForm.date,
                onChangeTriggerDate = {onAlarmChange(it, null, null)},
                selectedDays = alarmForm.repeatDays,
                onSelectedDaysChange = {onAlarmChange(null, null, it)}
            )
        },
        {
            TimePicker(
                modifier = Modifier.fillMaxWidth(),
                state = timeState

            )
        },

        )
    // 入力された 8 桁（ddMMyyyy）を日付にする。存在しない日付なら false（欄が赤くなる）
    // 年の範囲や過去かどうかは、保存するときに AlarmForm.validate() が確認する
    fun inputDate(digits: String): Boolean {
        val newDate = parseDateDigits(digits) ?: return false
        onAlarmChange(newDate, null, null)
        return true
    }

    // 入力された 4 桁（HHmm）を時刻にする。存在しない時刻なら false
    fun inputTime(digits: String): Boolean {
        val newTime = parseTimeDigits(digits) ?: return false
        onAlarmChange(null, newTime, null)
        return true
    }

    Column(modifier
        .verticalScroll(rememberScrollState())){
        SingleLineTextField(
            text = alarmForm.memo,
            onChangeText = onMemoChange,
            label = "Memo"
        )


        Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 日付の方が文字数が多いので、少し広くする
                DateTimeField(
                    value = dateDigits,
                    maxDigits = 8,
                    separator = DateSeparator,
                    onComplete = {d -> inputDate(d)},
                    icon = Icons.Default.CalendarToday,
                    contentDescription = "date",
                    modifier = Modifier.weight(1.6f)
                )
                DateTimeField(
                    value = timeDigits,
                    maxDigits = 4,
                    separator = TimeSeparator,
                    onComplete = {d ->  inputTime(d)},
                    icon = Icons.Default.Schedule,
                    contentDescription = "time",
                    modifier = Modifier.weight(1f)
                )
                // 日付・時刻・繰り返す曜日をまとめてリセットする
                IconButton(onClick = {
                    focusManager.clearFocus()
                    onReset()
                }) {
                    Icon(Icons.Default.RestartAlt, contentDescription = "reset")
                }
            }

            if (alarmForm.validate().isNotEmpty()) Text(modifier = Modifier.padding(horizontal = 3.dp),
                text = "このタイマーは有効ではありません", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error
            )
            // ピッカーは重いので、メモ欄・日時の欄を先に表示してから、トグルのアニメーションの後に作る。
            // 急に現れないように、短いフェードインで表示する
            AnimatedVisibility(
                visible = showPickers,
                enter = fadeIn(animationSpec = tween(durationMillis = 150))
            ) {
                CustomizedPager(
                    pages = timerInputTips,
                    usePreload = true
                )
            }
        }

}