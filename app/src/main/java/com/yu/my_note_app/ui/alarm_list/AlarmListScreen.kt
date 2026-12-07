package com.yu.my_note_app.ui.alarm_list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yu.my_note_app.data.alarm.Alarm
import com.yu.my_note_app.ui.components.AlarmActionSheet
import com.yu.my_note_app.ui.components.DeleteConfirmDialog
import com.yu.my_note_app.ui.components.Header
import com.yu.my_note_app.ui.editor.EditorType
import com.yu.my_note_app.ui.home.components.AlarmCard
import com.yu.my_note_app.ui.theme.MyNoteAppTheme

/**
 * アラーム一覧画面。全アラームを「予定」と「オフ・終了」に分けて縦に並べる。
 *
 * - カードをタップ → 編集画面へ
 * - カードを長押し → メニュー（オン・オフの切り替え、削除）
 * - 右上の × → 前の画面に戻る
 *
 * @param onBack   前の画面に戻る
 * @param onEditor 編集画面へ移動する
 */
@Composable
fun AlarmListScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onEditor: (id: String?, type: EditorType) -> Unit,
    viewModel: AlarmListViewModel = viewModel(factory = AlarmListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // 長押しされたアラームの id。null でないときだけメニューを出す
    var menuAlarmId by rememberSaveable { mutableStateOf<String?>(null) }
    // 削除しようとしているアラームの id。null でないときだけ確認ダイアログを出す
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            Header(
                title = "タイマーメモ一覧",
                suffixIcon = Icons.Default.Clear,
                suffixIconOnPush = onBack
            )
            AlarmListContent(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                upcoming = uiState.upcoming,
                ended = uiState.ended,
                onClick = onEditor,
                onLongClick = { id, _ -> menuAlarmId = id }
            )
        }
    }

    // 長押しのメニュー。表示中の一覧から探すので、DB が変わればメニューの中身も最新になる
    menuAlarmId
        ?.let { id -> (uiState.upcoming + uiState.ended).find { it.id == id } }
        ?.let { alarm ->
            AlarmActionSheet(
                alarm = alarm,
                onTurnOff = {
                    viewModel.turnOff(alarm.id)
                    menuAlarmId = null
                },
                onTurnOn = {
                    viewModel.turnOn(alarm.id)
                    menuAlarmId = null
                },
                // 時刻が過ぎているので、編集画面で新しい時刻を選んでもらう（保存するとオンに戻る）
                onEditToTurnOn = {
                    menuAlarmId = null
                    onEditor(alarm.id, EditorType.ALARM)
                },
                // 削除は取り消せないので、もう一度確認する
                onDelete = {
                    menuAlarmId = null
                    pendingDeleteId = alarm.id
                },
                onDismiss = { menuAlarmId = null }
            )
        }

    pendingDeleteId?.let { id ->
        DeleteConfirmDialog(
            title = "アラームを削除",
            onConfirm = {
                viewModel.delete(id)
                pendingDeleteId = null
            },
            onDismiss = { pendingDeleteId = null }
        )
    }
}

/**
 * 一覧の中身。データと操作を引数で受け取るだけなので、プレビューでも表示できる。
 */
@Composable
fun AlarmListContent(
    upcoming: List<Alarm>,
    ended: List<Alarm>,
    onClick: (String, EditorType) -> Unit,
    onLongClick: (String, EditorType) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (upcoming.isEmpty() && ended.isEmpty()) {
        EmptyAlarmList(modifier)
        return
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // ── 予定 ──
        item(key = "header_upcoming") {
            SectionHeader(
                title = "予定",
                count = upcoming.size,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.animateItem()
            )
        }
        if (upcoming.isEmpty()) {
            item(key = "empty_upcoming") {
                Text(
                    text = "予定しているアラームはありません",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .animateItem()
                        .padding(vertical = 12.dp)
                )
            }
        }
        // key に id を使うと、削除や「予定 ⇄ オフ・終了」の移動がアニメーションで表示される
        items(upcoming, key = { it.id }) { alarm ->
            AlarmCard(
                alarm = alarm,
                modifier = Modifier
                    .animateItem()
                    .padding(vertical = 8.dp),
                onClick = onClick,
                onLongClick = onLongClick
            )
        }

        // ── オフ・終了（オフにしたアラームと、鳴り終わったアラーム）──
        // どちらかはカード右上のチップ（「オフ」／「終了」）で区別できる
        if (ended.isNotEmpty()) {
            item(key = "header_ended") {
                SectionHeader(
                    title = "オフ・終了",
                    count = ended.size,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .animateItem()
                        .padding(top = 16.dp)
                )
            }
            items(ended, key = { it.id }) { alarm ->
                AlarmCard(
                    alarm = alarm,
                    modifier = Modifier
                        .animateItem()
                        .padding(vertical = 8.dp)
                        .alpha(0.5f), // 鳴らないものは薄く表示して、予定と区別する
                    onClick = onClick,
                    onLongClick = onLongClick
                )
            }
        }
    }
}

/**
 * セクションの見出し。「予定 (3)」のように、タイトルと件数のバッジを並べる。
 */
@Composable
private fun SectionHeader(
    title: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = color
        )
        Spacer(Modifier.width(8.dp))
        // 件数のバッジ（見出しと同じ色を薄く敷く）
        Box(
            modifier = Modifier
                .background(color.copy(alpha = 0.15f), RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = color
            )
        }
    }
}

/**
 * アラームが 1 件もないときの案内。ホームの EmptyNoteList と同じ形にそろえている。
 */
@Composable
private fun EmptyAlarmList(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(
                    MaterialTheme.colorScheme.secondaryContainer,
                    RoundedCornerShape(percent = 30)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.Timer,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text("アラームはありません", style = MaterialTheme.typography.bodyLarge)
        Text("ホームの + から作成できます", style = MaterialTheme.typography.bodySmall)
    }
}

@Preview(showBackground = true)
@Composable
private fun AlarmListContentPreview() {
    val now = System.currentTimeMillis()
    val hour = 60 * 60 * 1000L
    MyNoteAppTheme {
        AlarmListContent(
            upcoming = listOf(
                Alarm(id = "1", memo = "会議の準備", triggerAt = now + hour),
                Alarm(id = "2", memo = "薬を飲む", triggerAt = now + 5 * hour, repeatDays = 0b10101), // 月・水・金
            ),
            ended = listOf(
                Alarm(id = "3", memo = "洗濯物を取り込む", triggerAt = now - hour, enable = false),
            ),
            onClick = { _, _ -> },
            onLongClick = { _, _ -> },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyAlarmListPreview() {
    MyNoteAppTheme {
        AlarmListContent(
            upcoming = emptyList(),
            ended = emptyList(),
            onClick = { _, _ -> },
            onLongClick = { _, _ -> },
            modifier = Modifier.fillMaxSize()
        )
    }
}
