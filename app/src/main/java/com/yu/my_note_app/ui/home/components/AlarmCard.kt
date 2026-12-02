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
import com.yu.my_note_app.util.formatTimer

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
                    .padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 20.dp)
            ) {
                // 「● TIMER」のラベル
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                }

                Spacer(Modifier.height(6.dp))

                // 鳴る時刻。"tnum" で数字の幅をそろえ、時刻が変わっても文字がずれないようにする
                Text(
                    text =  formatTimer(alarm.triggerAt),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Light,
                        fontFeatureSettings = "tnum",
                        letterSpacing = (-0.5).sp
                    ),
                    color =  onCard
                )

                Spacer(Modifier.height(12.dp))

                // メモ（最大 2 行。右側は背景アイコンと重ならないように空ける）
                Text(
                    text = alarm.memo,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = onCard.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 48.dp)
                )
            }
        }
    }
}