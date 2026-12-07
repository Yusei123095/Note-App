package com.yu.my_note_app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AlarmOff
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yu.my_note_app.data.alarm.Alarm
import com.yu.my_note_app.data.alarm.turnOnTriggerAt
import com.yu.my_note_app.util.formatAlarmDate
import com.yu.my_note_app.util.formatAlarmTime
import kotlinx.coroutines.launch

/**
 * アラームを長押ししたときに下から出るメニュー。
 * オン・オフの切り替えと削除をまとめて選べるようにする。
 *
 * - オンのアラーム → 「オフにする」
 * - オフで、オンにできるアラーム → 「オンにする」と、実際に鳴る日時
 *   （時刻がまだ先なら、その時刻。過ぎていても繰り返すなら、次の曜日の同じ時刻）
 * - オフで、時刻が過ぎた 1 回だけのアラーム → 「時刻を設定してオンにする」（編集画面で選び直す）
 * - いつでも → 「削除」（取り消せないので赤。確認は呼び出し側のダイアログで行う）
 *
 * 項目を選ぶと、メニューを閉じるアニメーションが終わってから、その操作を呼ぶ。
 *
 * @param now 今の時刻（ミリ秒）。「時刻が過ぎたかどうか」の判定に使う
 * @param onTurnOn       「オンにする」が選ばれたとき
 * @param onTurnOff      「オフにする」が選ばれたとき
 * @param onEditToTurnOn 「時刻を設定してオンにする」が選ばれたとき（編集画面を開く）
 * @param onDelete       「削除」が選ばれたとき
 * @param onDismiss      何も選ばずに閉じられたとき（外側のタップ・下へのスワイプ・戻るボタン）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmActionSheet(
    alarm: Alarm,
    onTurnOn: () -> Unit,
    onTurnOff: () -> Unit,
    onEditToTurnOn: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
    now: Long = System.currentTimeMillis(),
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    // メニューを閉じてから操作を呼ぶ（閉じるアニメーションの途中で画面が変わらないように）
    fun closeThen(action: () -> Unit) {
        scope.launch { sheetState.hide() }.invokeOnCompletion { action() }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.padding(bottom = 16.dp)) {
            // どのアラームのメニューかわかるように、時刻・日付・メモを上に出す
            Row(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = formatAlarmTime(alarm.triggerAt),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatAlarmDate(alarm.triggerAt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (alarm.memo.isNotBlank()) {
                Text(
                    text = alarm.memo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider()

            // オンにしたときに鳴る時刻。保存するときも同じ関数で決めるので、表示と必ずそろう
            val nextAt = alarm.turnOnTriggerAt(now)
            when {
                alarm.enable ->
                    SheetItem(Icons.Outlined.AlarmOff, "オフにする") { closeThen(onTurnOff) }
                nextAt != null ->
                    SheetItem(
                        icon = Icons.Outlined.Alarm,
                        text = "オンにする",
                        supporting = "${formatAlarmDate(nextAt)} ${formatAlarmTime(nextAt)} に鳴ります"
                    ) { closeThen(onTurnOn) }
                else ->
                    SheetItem(Icons.Outlined.EditCalendar, "時刻を設定してオンにする") { closeThen(onEditToTurnOn) }
            }
            SheetItem(
                icon = Icons.Outlined.Delete,
                text = "削除",
                color = MaterialTheme.colorScheme.error
            ) { closeThen(onDelete) }
        }
    }
}

/** メニューの 1 行（アイコン ＋ 文字、必要なら下に補足）。行全体がタップできる */
@Composable
private fun SheetItem(
    icon: ImageVector,
    text: String,
    color: Color = MaterialTheme.colorScheme.onSurface,
    supporting: String? = null,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(text) },
        supportingContent = supporting?.let { { Text(it) } },
        leadingContent = { Icon(icon, contentDescription = null) },
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            headlineColor = color,
            leadingIconColor = color
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    )
}
