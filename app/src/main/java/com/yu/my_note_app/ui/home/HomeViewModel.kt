package com.yu.my_note_app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import com.yu.my_note_app.NoteApplication
import com.yu.my_note_app.data.alarm.Alarm
import com.yu.my_note_app.data.alarm.AlarmRepository
import com.yu.my_note_app.data.note.Note
import com.yu.my_note_app.data.note.NoteRepository
import com.yu.my_note_app.ui.editor.EditorType
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn


class HomeViewModel(
    private val noteRepo: NoteRepository,
    private val alarmRepo: AlarmRepository
): ViewModel(){

    companion object{
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as NoteApplication
                HomeViewModel(
                    noteRepo = app.noteRepository,
                    alarmRepo = app.alarmRepository
                    )
            }
        }
    }

    val homeUiState: StateFlow<HomeUiState> = combine(
        noteRepo.observeAll(), alarmRepo.observeUpcoming()
    ){notes, alarms ->
        HomeUiState(
            alarms = alarms,
            notes = notes,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )


    fun homeEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.Delete -> delete(event.id, event.type)
        }
    }

    // 表示中のリストから対象を探して削除する。
    // 削除後は Room の Flow が更新されるので、リストからも自動で消える
    private fun delete(id: String, type: EditorType) {
        viewModelScope.launch {
            val state = homeUiState.value
            when (type) {
                EditorType.NOTE ->
                    state.notes.find { it.id == id }?.let { noteRepo.deleteNote(it) }
                EditorType.ALARM ->
                    // deleteAlarm は AlarmManager の予約もキャンセルする
                    state.alarms.find { it.id == id }?.let { alarmRepo.deleteAlarm(it) }
            }
        }
    }



}