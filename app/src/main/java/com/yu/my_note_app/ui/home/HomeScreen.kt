package com.yu.my_note_app.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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

@Composable
fun HomeScreen(modifier: Modifier = Modifier,
               onEditor: (id: String?, type: EditorType) -> Unit,
              viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
){
    val homeUiState by viewModel.homeUiState.collectAsStateWithLifecycle()

    // 削除しようとしている対象（id と種類）。null でないときだけ確認ダイアログを出す
    // rememberSaveable なので、画面を回転してもダイアログが残る
    var pendingDelete by rememberSaveable { mutableStateOf<Pair<String, EditorType>?>(null) }

    Scaffold(modifier = modifier.fillMaxSize(),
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
        Column(Modifier.padding(innerPadding),
            ) {
            Header()
            if (homeUiState.alarms.isNotEmpty() || homeUiState.notes.isNotEmpty())
                NoteList(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    alarms = homeUiState.alarms,
                    notes = homeUiState.notes,
                    onClick = onEditor,
                    // 長押しではすぐ削除せず、対象を覚えて確認ダイアログを出す
                    onLongClick = { id, type -> pendingDelete = id to type }
                )
            else
                EmptyNoteList(
                    modifier = Modifier.weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
        }

    }

    pendingDelete?.let { (id, type) ->
        DeleteConfirmDialog(
            title = if (type == EditorType.NOTE) "メモを削除" else "アラームを削除",
            onConfirm = {
                viewModel.homeEvent(HomeEvent.Delete(id, type))
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }

}

