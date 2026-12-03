package com.yu.my_note_app.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yu.my_note_app.data.note.Note
import com.yu.my_note_app.ui.editor.EditorType
import com.yu.my_note_app.util.formatCreatedAt

/**
 * ホーム画面のメモ 1 件分のカード。タイトルと作成日時を表示する。
 *
 * @param onClick     タップされたとき（メモの id と EditorType.NOTE を渡す）
 * @param onLongClick 長押しされたとき（同上）
 */
@Composable
fun NoteCard(
    note: Note,
    modifier: Modifier = Modifier,
    onClick: (String, EditorType) -> Unit,
    onLongClick: (String, EditorType) -> Unit
) {
    val shape = RoundedCornerShape(24.dp)

    // Card の onClick 引数は長押しを受け取れないので、
    // combinedClickable でタップ（編集）と長押し（削除など）の両方を受け取る
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape) // 押したときの波紋をカードの角丸に合わせる
            .combinedClickable(
                onClick = { onClick(note.id, EditorType.NOTE) },
                onLongClick = { onLongClick(note.id, EditorType.NOTE) }
            ),
        shape = shape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        // IntrinsicSize.Min：Row の高さを中身に合わせる（左の縦線を fillMaxHeight で伸ばすため）
        Row(Modifier.height(IntrinsicSize.Min)) {

            // 左端のアクセントの縦線
            Box(
                Modifier
                    .padding(start = 16.dp, top = 20.dp, bottom = 20.dp)
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(50)
                    )
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp, end = 22.dp, top = 18.dp, bottom = 16.dp)
            ) {
                // 「NOTE」のラベル
                Text(
                    text = "NOTE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = LocalContentColor.current.copy(alpha = 0.55f)
                )

                Spacer(Modifier.height(8.dp))

                // タイトル（最大 2 行、はみ出したら「…」）
                Text(
                    text = note.title.trim().ifEmpty { note.content.trim() },
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.weight(1f, fill = false))
                Spacer(Modifier.height(14.dp))

                // 時計アイコン＋作成日時
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = LocalContentColor.current.copy(alpha = 0.5f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = formatCreatedAt(note.createdAt),
                        style = MaterialTheme.typography.labelMedium,
                        color = LocalContentColor.current.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}