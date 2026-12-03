package com.yu.my_note_app.ui.editor.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.yu.my_note_app.ui.components.CustomizedPager
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerInput(timerState: TimerState){
    val timerInputTips: List<@Composable () -> Unit> = listOf(
        { DatePicker(timerState.dateState) },
        {
            TimePicker(
                modifier = Modifier.fillMaxWidth(),
                state =  timerState.timeState

            )
        }
    )

    val interactionSource = remember { MutableInteractionSource() }

    // DatePicker と TimePicker は作るのが重いので、表示を遅らせる。
    // Alarm タブを押した瞬間にメモ欄・日時の欄が表示され、トグルの切り替えアニメーションも最後まで動く。
    // （アニメーションとピッカーの作成は同じメインスレッドで動くので、
    //   アニメーション中にピッカーを作ると、そのフレームでトグルの動きが止まってしまう）
    // ピッカーは一番下にあるので、後から表示されても上の欄の位置は動かない
    var showPickers by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(TypeToggleAnimationMillis.toLong())  // トグルのアニメーションが終わるまで待つ
        showPickers = true   // ピッカーを作る（2 ページ同時なので高さはそろう）
    }


    val timerText = timerState.dateTime?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) ?: ""

    Column(Modifier.fillMaxSize()) {

        OutlinedTextField(
            value = timerText,
            onValueChange = {},
            readOnly = true,
            interactionSource = interactionSource,
            textStyle = MaterialTheme.typography.bodyMedium,
            singleLine = true,
            trailingIcon = {IconButton(
                onClick = {timerState.reset()}
            ) {
                Icon(Icons.Default.ClearAll, contentDescription = "reset")
            }},
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                focusedBorderColor = MaterialTheme.colorScheme.outline,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (timerState.isPast) Text(modifier = Modifier.padding(horizontal = 3.dp),
            text = "このタイマーは有効ではありません", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error
        )
        // ピッカーは重いので、メモ欄・日時の欄を先に表示してから、次のフレームで作る。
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