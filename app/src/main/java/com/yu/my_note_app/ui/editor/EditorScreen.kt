package com.yu.my_note_app.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yu.my_note_app.ui.components.Header
import com.yu.my_note_app.ui.editor.components.AlarmFormPanel
import com.yu.my_note_app.ui.editor.components.NoteFormPanel
import com.yu.my_note_app.ui.editor.components.TypeToggle

@Composable
fun EditorScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    editorViewModel: EditorViewModel = viewModel(factory = EditorViewModel.Factory)
) {
    val state by editorViewModel.uiState.collectAsState()
    val headerText = when (val s = state) {
        is EditorUiState.Ready -> when (s.mode) {
            EditorMode.Create -> "新規作成"
            is EditorMode.EditNote ->  "メモを編集"
            is EditorMode.EditAlarm -> "アラームを編集"

        }
        else -> "読み込み中"
    }

    LaunchedEffect(state) {
        when (val s = state) {
            is EditorUiState.Ready ->
                if (s.isSaved)
                    onBack()
                else return@LaunchedEffect
            else -> return@LaunchedEffect
        }

    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editorViewModel.save()
                }
            ) {
                Icon(Icons.Default.Done, contentDescription = null)
            }
        },
        floatingActionButtonPosition = FabPosition.End

    ) { innerPadding ->
        Column(modifier = Modifier
            .padding(innerPadding)) {
            Header(title = headerText, suffixIcon = Icons.Default.Clear, suffixIconOnPush = onBack)

            when(val s = state){

                // Tab bar
                is EditorUiState.Ready -> {
                    // 新規作成のときだけ、Note / Alarm を切り替えられる（編集中は種類を固定）
                    if (s.mode is EditorMode.Create)
                        TypeToggle(
                            selected = s.selected,
                            onSelect = { type ->
                                editorViewModel.manageForm(
                                    EditorEvent.ChangeType(type = type)
                                )
                            },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )

                    // error statement
                    s.visibleErrors.forEach { err ->
                        Text(err.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    }

                    // Forms
                    when (s.selected){
                        EditorType.NOTE -> {
                            NoteFormPanel(
                                modifier = Modifier.padding(vertical = 8.dp).padding(horizontal = 16.dp),
                                note = s.note,
                                onTitleChange = { title ->
                                    editorViewModel.manageForm(
                                        EditorEvent.EditNoteTitle(title)
                                    )
                                },

                                onTextChanged = { text ->
                                    editorViewModel.manageForm(
                                        EditorEvent.EditNoteText(text)
                                    )
                                })
                        }

                        EditorType.ALARM -> {
                            AlarmFormPanel(
                                modifier = Modifier.padding(vertical = 8.dp).padding(horizontal = 16.dp),
                                alarmForm = s.alarm,
                                onMemoChange = { memo ->
                                    editorViewModel.manageForm(
                                        EditorEvent.EditAlarmText(memo)
                                    )

                                },
                                onAlarmChange = { date, time, repeatDays ->
                                    editorViewModel.manageForm(
                                        EditorEvent.EditAlarmTrigger(date, time, repeatDays)
                                    )

                                },
                                onReset = editorViewModel::resetAlarm
                            )

                        }
                    }

                }
                else -> {}
            }






        }
    }


}