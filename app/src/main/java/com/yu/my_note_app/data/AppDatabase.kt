package com.yu.my_note_app.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yu.my_note_app.data.alarm.AlarmDao
import com.yu.my_note_app.data.alarm.Alarm
import com.yu.my_note_app.data.note.NoteDao
import com.yu.my_note_app.data.note.Note

/**
 * アプリの Room データベース。notes と alarms の 2 テーブルを持つ。
 * テーブルの列を変えたら version を上げる必要がある
 * （NoteApplication で fallbackToDestructiveMigration を指定しているので、上げるとデータは消える）。
 */
@Database(entities = [Note::class, Alarm::class], version= 1)
abstract class AppDatabase: RoomDatabase(){
    // 各テーブルの DAO。実装は Room が自動生成する
    abstract fun noteDao(): NoteDao
    abstract fun alarmDao() : AlarmDao
}
