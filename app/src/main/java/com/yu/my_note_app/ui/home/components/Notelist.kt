package com.yu.my_note_app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Create
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yu.my_note_app.data.alarm.Alarm
import com.yu.my_note_app.ui.components.CustomizedPager
import com.yu.my_note_app.data.note.Note
import com.yu.my_note_app.ui.editor.EditorType

/**
 * ホーム画面の一覧。上にアラーム（横スクロールのページャー）、下にメモ（縦スクロールのリスト）を並べる。
 * onClick / onLongClick は各カードにそのまま渡す。
 *
 * @param onShowAllAlarms 「すべて見る」が押されたとき（アラーム一覧ページへ移動する）
 */
@Composable
fun NoteList(modifier: Modifier = Modifier,
             alarms: List<Alarm>,
             notes: List<Note>,
             onClick: (String, EditorType) -> Unit,
             onLongClick: (String, EditorType) -> Unit,
             onShowAllAlarms: (() -> Unit) ? = null
){

    Column(modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
        ){
        // アラーム：1 件ずつ横にスワイプして切り替える
        // 見出しと「すべて見る」は、有効なアラームが 0 件でも表示する
        // （鳴り終わったアラームだけが残っているときも、一覧画面に行けるようにするため）
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("タイマーメモ", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.weight(1f))
            if (onShowAllAlarms != null)
                TextButton(onClick = onShowAllAlarms) {
                    Text("すべて見る", style = MaterialTheme.typography.labelLarge)
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
        }
        if (alarms.isNotEmpty()) {
            CustomizedPager(
                // 各アラームを「カードを表示する Composable」に変換して渡す
                pages = alarms.map { alarm ->
                    {
                        AlarmCard(
                            alarm,
                            Modifier.padding(vertical = 10.dp),
                            onClick = onClick,
                            onLongClick = onLongClick
                            )
                    }
                }
            )
        } else {
            // 有効なアラームがないときは、ページャーの代わりに短い案内を出す
            Text(
                text = "予定しているアラームはありません",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }

        // メモ：縦スクロールのリスト。LazyColumn は画面に見えている分だけ描画する
        if (notes.isNotEmpty()) Text("メモ", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        LazyColumn(
        ) {
            items( notes.size){
                index ->
                NoteCard(
                    note = notes[index],
                    Modifier.padding(vertical = 10.dp),
                    onClick = onClick,
                    onLongClick = onLongClick
                )
            }
        }
    }
}

/**
 * メモもアラームも 1 件もないときに表示する案内。
 */
@Composable
fun EmptyNoteList(modifier: Modifier = Modifier){
    Column(
        modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)                                              // 背景の器のサイズ
                .background(
                    MaterialTheme.colorScheme.primaryContainer,
                    RoundedCornerShape(percent = 30)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Create,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(30.dp)

            )
        }
        Text("No notes", style = MaterialTheme.typography.bodyLarge)
        Text("Let's write new notes", style = MaterialTheme.typography.bodySmall)
    }
}

/**
 * 見た目を試すためのデモ用の一覧（現在は中身がコメントアウトされていて、どこからも使われていない）。
 */
@Composable
fun DemoNoteList(modifier: Modifier = Modifier){
    Column(
        modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text("タイマーメモ", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
        //TimerNoteCard(Modifier.padding(vertical = 10.dp))

        Text("メモ", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        //NoteCard(Modifier.padding(vertical = 10.dp), note)


    }
}