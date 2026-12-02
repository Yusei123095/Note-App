package com.yu.my_note_app

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.yu.my_note_app.ui.alarm_list.AlarmListScreen
import com.yu.my_note_app.ui.editor.EditorScreen
import com.yu.my_note_app.ui.editor.EditorType
import com.yu.my_note_app.ui.home.HomeScreen
import kotlinx.serialization.Serializable

@Serializable data object Home
@Serializable data class Editor(val id: String? = null, val type: EditorType = EditorType.NOTE)
@Serializable data object AlarmList

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController, startDestination=Home){
        composable<Home>{
            HomeScreen(
                onEditor = {id, type -> navController.navigate(Editor(id, type))},
                onAlarmList = { navController.navigate(AlarmList) }
            )
        }
        composable<Editor> {
            EditorScreen(onBack = {navController.popBackStack()})
        }
        composable<AlarmList> {
            AlarmListScreen(
                onBack = { navController.popBackStack() },
                onEditor = { id, type -> navController.navigate(Editor(id, type)) }
            )
        }

    }

}
