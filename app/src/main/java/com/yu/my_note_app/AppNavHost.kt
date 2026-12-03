package com.yu.my_note_app

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavBackStackEntry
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
    fun NavBackStackEntry.runIfResumed(action:() -> Unit) {
        if (lifecycle.currentState == Lifecycle.State.RESUMED){
            action()
            }
    }
    NavHost(navController, startDestination=Home){
        composable<Home>{ entry ->
            HomeScreen(
                onEditor = {id, type -> entry.runIfResumed{ navController.navigate(Editor(id, type)) } },
                onAlarmList = dropUnlessResumed {navController.navigate(AlarmList)
                    }
            )
        }
        composable<Editor> {
            EditorScreen(onBack = {navController.popBackStack()})
        }
        composable<AlarmList> { entry ->
            AlarmListScreen(
                onBack = { navController.popBackStack() },
                onEditor = { id, type ->
                    entry.runIfResumed{
                        navController.navigate(Editor(id, type))
                    }}
            )
        }

    }

}
