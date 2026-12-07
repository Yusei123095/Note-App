package com.yu.my_note_app.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AlarmOff
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yu.my_note_app.ui.components.DeleteConfirmDialog
import com.yu.my_note_app.ui.components.Header
import com.yu.my_note_app.ui.editor.EditorType
import com.yu.my_note_app.ui.home.components.EmptyNoteList
import com.yu.my_note_app.ui.home.components.NoteList
import kotlin.collections.filter

/**
 * ホーム画面。アラームとメモの一覧を表示する。
 *
 * - カードをタップ → 編集画面へ
 * - カードを長押し → 削除の確認ダイアログ
 * - 右下の + ボタン → 新規作成画面へ
 *
 * @param onEditor    編集画面へ移動する。新規作成のときは id = null
 * @param onAlarmList アラーム一覧画面へ移動する
 */
@Composable
fun HomeScreen(modifier: Modifier = Modifier,
               onEditor: (id: String?, type: EditorType) -> Unit,
               onAlarmList: () -> Unit,
              viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
){
    // ViewModel の状態を Compose の State として受け取る。
    // WithLifecycle：アプリがバックグラウンドにある間は受け取りを止める
    val homeUiState by viewModel.homeUiState.collectAsStateWithLifecycle()

    // 削除しようとしている対象（id と種類）。null でないときだけ確認ダイアログを出す
    // rememberSaveable なので、画面を回転してもダイアログが残る
    var pendingDelete by rememberSaveable { mutableStateOf<Pair<String, EditorType>?>(null) }

    Scaffold(modifier = modifier.fillMaxSize(),
        // 右下の + ボタン：新規作成（最初はメモの入力画面を開く）
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onEditor(null, EditorType.NOTE)
                }
            )
            {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { innerPadding ->
        // innerPadding：Scaffold が確保した余白（ステータスバーなど）。中身が隠れないように付ける
        Column(Modifier.padding(innerPadding),) {
            Header()
            // データが 1 件でもあれば一覧、なければ「No notes」の案内を表示する
            // 鳴り終わったアラームだけが残っている場合も一覧を出す（「すべて見る」から一覧画面へ行けるように）
            if (homeUiState.hasAnyAlarm || homeUiState.notes.isNotEmpty())
                NoteList(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    alarms = homeUiState.alarms,
                    notes = homeUiState.notes,
                    onClick = onEditor,
                    // 長押しではすぐ削除せず、対象を覚えて確認ダイアログを出す
                    onLongClick = { id, type -> pendingDelete = id to type },
                    // 「すべて見る」：アラーム一覧ページへ移動する
                    onShowAllAlarms = onAlarmList
                )
            else
                EmptyNoteList(
                    modifier = Modifier.weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
        }

    }

    // 確認ダイアログ。pendingDelete に値があるときだけ表示する
    // メモは削除、アラームはオフにする（ホームのアラームは全部オンなので、いつもオフにする操作になる）
    pendingDelete?.let { (id, type) ->
        val isNote = type == EditorType.NOTE
        DeleteConfirmDialog(
            title = if (isNote) "メモを削除" else "アラームをオフにする",
            message = if (isNote) "削除すると元に戻せません。よろしいですか？"
                else "このアラームは鳴らなくなります。アラーム一覧の「オフ・終了」に移動します。",
            confirmText = if (isNote) "削除" else "オフにする",
            icon = if (isNote) Icons.Outlined.Delete else Icons.Outlined.AlarmOff,
            // オフは取り消せる操作なので、赤くしない
            destructive = isNote,
            // 確定：ViewModel に依頼して、ダイアログを閉じる
            onConfirm = {
                if (isNote) viewModel.homeEvent(HomeEvent.DeleteNote(id))
                else viewModel.homeEvent(HomeEvent.TurnOffAlarm(id))
                pendingDelete = null
            },
            // 「キャンセル」・外側のタップ・戻るボタン：閉じるだけ
            onDismiss = { pendingDelete = null }
        )
    }

}

