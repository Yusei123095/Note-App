package com.yu.my_note_app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yu.my_note_app.data.alarm.Alarm
import com.yu.my_note_app.ui.editor.EditorType
import com.yu.my_note_app.util.formatAlarmDate
import com.yu.my_note_app.util.formatAlarmTime
import com.yu.my_note_app.util.formatRemaining
import kotlinx.coroutines.delay

/**
 * ホーム画面のアラーム 1 件分のカード。鳴る時刻とメモを表示する。
 *
 * @param onClick     タップされたとき（アラームの id と EditorType.ALARM を渡す）
 * @param onLongClick 長押しされたとき（同上）
 */
@Composable
fun AlarmCard(
    alarm: Alarm,
    modifier: Modifier = Modifier,
    onClick: (String, EditorType) -> Unit,
    onLongClick: (String, EditorType) -> Unit
) {

    // カードの上に置く文字・アイコンの色（背景色 secondary に合う色）
    val onCard = MaterialTheme.colorScheme.onSecondary

    val shape = RoundedCornerShape(24.dp)

    // 今の時刻。残り時間の表示のため、分が変わるたびに更新する
    // （produceState のコルーチンはカードが画面から消えると自動で止まる）
    val now by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            delay(60_000 - value % 60_000) // 次の「00 秒」まで待つ
            value = System.currentTimeMillis()
        }
    }
    // 終わったアラームは「終了」、それ以外は「あと ○ 分」など
    val remainingText = if (alarm.enable) formatRemaining(alarm.triggerAt, now) ?: "終了" else "終了"

    // ElevatedCard の onClick 引数は長押しを受け取れないので、
    // combinedClickable でタップ（編集）と長押し（削除など）の両方を受け取る
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 140.dp)
            .clip(shape) // 押したときの波紋をカードの角丸に合わせる
            .combinedClickable(
                onClick = { onClick(alarm.id, EditorType.ALARM) },
                onLongClick = { onLongClick(alarm.id, EditorType.ALARM) }
            ),
        shape = shape,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = onCard
        ),
        // pressedElevation はクリック可能版の ElevatedCard でしか効かないので指定しない
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Box(Modifier.fillMaxWidth()) {

            // 背景の飾り：右下にはみ出した、傾いた薄いタイマーアイコン
            Icon(
                imageVector = Icons.Outlined.Timer,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 22.dp, y = 22.dp)
                    .size(120.dp)
                    .rotate(-12f)
                    .alpha(0.08f)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 16.dp)
            ) {
                // 「● TIMER」のラベル
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .background(
                                color = onCard,
                                shape = CircleShape
                            )
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "TIMER" ,
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = onCard.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.weight(1f))

                    // 右上の残り時間のチップ（白の半透明のピル）
                    Text(
                        text = remainingText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = onCard,
                        modifier = Modifier
                            .background(onCard.copy(alpha = 0.18f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(Modifier.height(6.dp))

                // 鳴る時刻（大きく）と日付・曜日（小さく）を 1 行に並べる。
                // alignByBaseline で、大きさの違う 2 つの文字の下端（ベースライン）をそろえる。
                // "tnum" で数字の幅をそろえ、時刻が変わっても文字がずれないようにする
                Row {
                    Text(
                        text = formatAlarmTime(alarm.triggerAt),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Light,
                            fontFeatureSettings = "tnum",
                            letterSpacing = (-0.5).sp
                        ),
                        color = onCard,
                        modifier = Modifier.alignByBaseline()
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = formatAlarmDate(alarm.triggerAt),
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = onCard.copy(alpha = 0.75f),
                        modifier = Modifier.alignByBaseline()
                    )
                }

                Spacer(Modifier.height(4.dp))

                // メモ（最大 2 行。右側は背景アイコンと重ならないように空ける）
                // 空のときは「メモなし」を薄く表示して、空白に見えないようにする
                val hasMemo = alarm.memo.isNotBlank()
                Text(
                    text = if (hasMemo) alarm.memo else "メモなし",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = onCard.copy(alpha = if (hasMemo) 0.85f else 0.5f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 48.dp)
                )
            }
        }
    }
}